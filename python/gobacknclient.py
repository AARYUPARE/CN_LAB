
import socket

expected_packet = 1

client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

client.bind(('0.0.0.0', 5001))

server_address = ('127.0.0.1', 5000)

print("Go-Back-N Client Started...")

# Send READY message
client.sendto(b"READY", server_address)

print("Connected to Server!")

while True:

    received, addr = client.recvfrom(1024)

    message = received.decode()

    if message == "END":

        print("\nAll packets received successfully!")
        break

    parts = message.split('|')

    if len(parts) != 2 or parts[0] != "DATA":
        continue

    seq = int(parts[1])

    print("\nReceiver <- Packet", seq, "RECEIVED")

    if seq == expected_packet:

        print("Packet", seq, "Accepted!")

        expected_packet += 1

    else:

        print("Packet", seq, "DISCARDED!")

        print("Expected Packet:", expected_packet)

    # Send cumulative ACK
    ack_number = expected_packet - 1

    ack = "ACK|" + str(ack_number)

    client.sendto(ack.encode(), addr)

    print("Receiver ->", ack, "SENT")


client.close()


# --------------------------------
# SAMPLE INPUT FOR TESTING
# --------------------------------
# No input required.
# Client automatically receives packets and sends ACKs.
