
import socket

expected_seq = 0

drop_first = False
dropped = False

server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

server.bind(('0.0.0.0', 5000))

print("One Bit ARQ Server Started...")
print("Server listening on port 5000")

choice = input("Simulate loss of first DATA packet? (yes/no): ")

if choice.lower() == "yes":
    drop_first = True

while True:

    received, addr = server.recvfrom(1024)

    received = received.decode()

    parts = received.split('|', 2)

    if (len(parts) != 3 or parts[0] != "DATA"
            or parts[1] not in ("0", "1")):

        print("Invalid frame received!")
        continue

    seq = int(parts[1])
    message = parts[2]

    print("\nFrame Received:", received)

    # Simulate packet loss
    if drop_first and not dropped:

        print("Simulating packet loss!")
        print("Frame discarded without ACK.")

        dropped = True
        continue

    if seq == expected_seq:

        print("Expected Sequence Number:", expected_seq)

        print("Frame Accepted!")
        print("Received Message:", message)

        expected_seq = 1 - expected_seq

    else:

        print("Duplicate Frame Detected!")
        print("Frame not delivered again.")

    # Send acknowledgement
    ack = "ACK|" + str(seq)

    server.sendto(ack.encode(), addr)

    print("Acknowledgement Sent:", ack)

    if message == "EXIT":

        print("Client disconnected.")
        break

server.close()


# -------------------------------
# SAMPLE INPUT FOR TESTING
# -------------------------------
# Simulate loss of first DATA packet? (yes/no): yes
