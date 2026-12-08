
import socket

seq = 0
timeout = 3

client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

client.settimeout(timeout)

server_address = ('127.0.0.1', 5000)

print("One Bit ARQ Client Started...")

while True:

    message = input("\nEnter message (EXIT to stop): ")

    frame = "DATA|" + str(seq) + "|" + message

    data = frame.encode()

    acknowledged = False
    attempts = 0

    while not acknowledged:

        attempts += 1

        print("\nSending Frame:", frame)
        print("Sequence Number:", seq)
        print("Attempt:", attempts)

        client.sendto(data, server_address)

        try:

            ack_data, addr = client.recvfrom(1024)

            ack = ack_data.decode()

            print("Received:", ack)

            if ack == "ACK|" + str(seq):

                print("Correct ACK Received!")
                print("Frame Successfully Delivered.")

                acknowledged = True

            else:

                print("Incorrect ACK. Waiting...")

        except socket.timeout:

            print("ACK Timeout!")
            print("Retransmitting Frame...")

    # Alternate sequence number
    seq = 1 - seq

    if message == "EXIT":

        print("Client Closed.")
        break

client.close()


# -------------------------------
# SAMPLE INPUT FOR TESTING
# -------------------------------
# Enter message: Hello
# Enter message: World
# Enter message: Python ARQ
# Enter message: EXIT
