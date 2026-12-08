
import socket
import threading

HOST = "127.0.0.1"
PORT = 5000


def receive_messages(sock):

    reader = sock.makefile("r", encoding="utf-8", newline="\n")

    try:
        while True:

            message = reader.readline()

            if not message:
                print("\nServer disconnected.")
                break

            print("\n" + message.rstrip("\r\n"))
            print("You: ", end="", flush=True)

    except (ConnectionError, OSError):
        print("\nConnection closed.")


def main():

    client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

    try:
        client.connect((HOST, PORT))

        print("Connected to Chat Server!")

        reader = client.makefile("r", encoding="utf-8", newline="\n")

        # Receive username prompt
        print("Server:", reader.readline().strip())

        username = input("Enter username: ")
        client.sendall((username + "\n").encode("utf-8"))

        # Start separate receiving thread
        receiver = threading.Thread(
            target=receive_messages,
            args=(client,),
            daemon=True
        )

        receiver.start()

        print("\n===== CHAT STARTED =====")
        print("Type your messages below.")
        print("Type /exit to leave the chat.\n")

        # Main thread sends messages
        while True:

            message = input("You: ")

            client.sendall((message + "\n").encode("utf-8"))

            if message.lower() == "/exit":
                print("Leaving chat...")
                break

    except (ConnectionError, OSError) as e:
        print("Connection error:", e)

    finally:
        client.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
#
# Client 1:
# Enter username: Aary
# Hello everyone!
# How are you?
# /exit
#
# Client 2:
# Enter username: Rahul
# Hi Aary!
# I am fine.
# /exit
#
# Client 3:
# Enter username: Sam
# Hello everyone!
# /exit
