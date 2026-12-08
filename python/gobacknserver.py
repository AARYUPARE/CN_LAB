
import socket

total_packets = 0
window_size = 0
fail_packet = 0
failure_used = False

server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

server.bind(('0.0.0.0', 5000))

print("Go-Back-N Server Started...")
print("Waiting for client on port 5000...")

# Receive READY message
data, client_address = server.recvfrom(1024)

print("\nClient Connected!")

total_packets = int(input("Enter total packets: "))
window_size = int(input("Enter window size: "))
fail_packet = int(input(
    "Enter packet number to simulate loss (0 for none): "
))

if (total_packets <= 0 or window_size <= 0
        or fail_packet < 0 or fail_packet > total_packets):

    print("Invalid input!")
    server.close()
    exit()


def send_packet(packet):

    global failure_used

    print("Sender   -> Sending Packet", packet)

    # Simulate packet loss once
    if packet == fail_packet and not failure_used:

        failure_used = True

        print("Receiver <- Packet", packet, "FAILED / LOST")
        print("Receiver <- ACK NOT RECEIVED")

        return False

    message = "DATA|" + str(packet)

    server.sendto(message.encode(), client_address)

    return True


def go_back_n():

    print("\n===== GO-BACK-N PROTOCOL =====")

    base = 1

    while base <= total_packets:

        end = min(base + window_size - 1, total_packets)

        print("\nWindow:", base, "to", end)

        # Send all packets in current window
        for i in range(base, end + 1):
            send_packet(i)

        acknowledged = False

        while not acknowledged:

            try:

                server.settimeout(3)

                ack_data, addr = server.recvfrom(1024)

                ack = ack_data.decode()

                if not ack.startswith("ACK|"):
                    continue

                ack_number = int(ack.split('|')[1])

                print("Sender   <-", ack, "RECEIVED")

                if ack_number >= end:

                    base = end + 1
                    acknowledged = True

                elif ack_number >= base - 1:

                    print("Cumulative ACK received:", ack_number)
                    print("Waiting for remaining acknowledgements...")

            except socket.timeout:

                print("\n*** TIMEOUT ***")

                print(
                    "Go-Back-N: Resending from Packet",
                    base, "to", end
                )

                # Resend all unacknowledged packets
                for i in range(base, end + 1):
                    send_packet(i)

    print("\nAll packets processed using Go-Back-N.")

    server.sendto(b"END", client_address)


go_back_n()

server.close()


# --------------------------------
# SAMPLE INPUT FOR TESTING
# --------------------------------
# Enter total packets: 6
# Enter window size: 3
# Enter packet number to simulate loss: 2
