
import socket

expected_packet = 1
received_packets = set()

client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

client.bind(('0.0.0.0', 5001))

server_address = ('127.0.0.1', 5000)

print("Selective Repeat Client Started...")

# Send READY message
client.sendto(b"READY", server_address)

print("Connected to Server!")

# Receive configuration
config_data, addr = client.recvfrom(1024)

config = config_data.decode().split('|')

total_packets = int(config[1])
window_size = int(config[2])

print("Total Packets:", total_packets)
print("Window Size:", window_size)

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

    window_end = min(
        expected_packet + window_size - 1,
        total_packets
    )

    if expected_packet <= seq <= window_end:

        if seq not in received_packets:

            received_packets.add(seq)

            print("Packet", seq, "Accepted and Buffered!")

        else:

            print("Duplicate Packet", seq, "Detected!")

        # Deliver consecutive packets in order
        while expected_packet in received_packets:

            received_packets.remove(expected_packet)

            print(
                "Packet", expected_packet,
                "Delivered to Application."
            )

            expected_packet += 1

    elif seq < expected_packet:

        print("Duplicate Packet", seq, "Received!")

    else:

        print("Packet", seq, "Outside Receiving Window!")

        continue

    # Send individual ACK
    ack = "ACK|" + str(seq)

    client.sendto(ack.encode(), addr)

    print("Receiver ->", ack, "SENT")


# Send completion message
client.sendto(b"DONE", server_address)

client.close()


# --------------------------------
# SAMPLE INPUT FOR TESTING
# --------------------------------
# No input required.
# Client automatically receives packets and sends individual ACKs.
