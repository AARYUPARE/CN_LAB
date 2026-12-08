
import socket

total_packets = 0
window_size = 0
fail_packet = 0
failure_used = False

acked = []

server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

server.bind(('0.0.0.0', 5000))

print("Selective Repeat Server Started...")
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

acked = [False] * (total_packets + 1)

# Send configuration to client
config = "CONFIG|" + str(total_packets) + "|" + str(window_size)

server.sendto(config.encode(), client_address)


def send_packet(packet):

    global failure_used

    print("Sender   -> Sending Packet", packet)

    # Simulate packet loss only once
    if packet == fail_packet and not failure_used:

        failure_used = True

        print("Receiver <- Packet", packet, "FAILED / LOST")
        print("Receiver <- ACK", packet, "NOT RECEIVED")

        return

    message = "DATA|" + str(packet)

    server.sendto(message.encode(), client_address)


def selective_repeat():

    print("\n===== SELECTIVE REPEAT PROTOCOL =====")

    base = 1

    while base <= total_packets:

        end = min(base + window_size - 1, total_packets)

        print("\nWindow:", base, "to", end)

        # Send packets that are not acknowledged
        for i in range(base, end + 1):

            if not acked[i]:
                send_packet(i)

        # Receive individual ACKs
        while True:

            all_acked = True

            for i in range(base, end + 1):

                if not acked[i]:
                    all_acked = False
                    break

            if all_acked:
                break

            try:

                server.settimeout(3)

                ack_data, addr = server.recvfrom(1024)

                ack = ack_data.decode()

                if not ack.startswith("ACK|"):
                    continue

                ack_number = int(ack.split('|')[1])

                if (base <= ack_number <= end
                        and not acked[ack_number]):

                    acked[ack_number] = True

                    print("Sender   <-", ack, "RECEIVED")

            except socket.timeout:

                print("\n*** TIMEOUT ***")

                # Retransmit only unacknowledged packets
                for i in range(base, end + 1):

                    if not acked[i]:

                        print(
                            "Selective Repeat: Resending Packet", i
                        )

                        send_packet(i)

        # Move window forward
        while base <= total_packets and acked[base]:
            base += 1

    print("\nAll packets processed using Selective Repeat.")

    # Notify client
    server.sendto(b"END", client_address)

    # Receive completion message
    try:

        server.settimeout(3)

        done, addr = server.recvfrom(1024)

        print("Client:", done.decode())

    except socket.timeout:

        print("Client completion ACK not received.")


selective_repeat()

server.close()


# --------------------------------
# SAMPLE INPUT FOR TESTING
# --------------------------------
# Enter total packets: 6
# Enter window size: 3
# Enter packet number to simulate loss: 2
