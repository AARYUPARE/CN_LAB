
import socket
import threading

SERVER_IP = "127.0.0.1"
SERVER_PORT = 5000

client = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)

server_address = (SERVER_IP, SERVER_PORT)

username = input("Enter your username: ")

# Register with server
client.sendto(
    f"JOIN|{username}".encode("utf-8"),
    server_address
)

print("Connected to UDP Chat!")
print("Type /exit to leave the chat.")


# Thread to receive messages
def receive_messages():

    while True:
        try:
            data, address = client.recvfrom(2048)
            message = data.decode("utf-8")

            print(f"\n{message}")
            print("You: ", end="", flush=True)

        except OSError:
            break


# Start receiving thread
receiver = threading.Thread(
    target=receive_messages,
    daemon=True
)

receiver.start()


# Main thread sends messages
try:
    while True:

        message = input("You: ")

        if message.lower() == "/exit":

            client.sendto(
                f"EXIT|{username}".encode("utf-8"),
                server_address
            )

            break

        client.sendto(
            f"MSG|{username}|{message}".encode("utf-8"),
            server_address
        )

except KeyboardInterrupt:
    client.sendto(
        f"EXIT|{username}".encode("utf-8"),
        server_address
    )

finally:
    client.close()
    print("Disconnected from chat.")


# SAMPLE INPUT:
# Enter your username: Aary
# You: Hello everyone!
# You: How are you?
# You: /exit
