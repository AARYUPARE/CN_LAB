
import socket
import threading

HOST = "0.0.0.0"
PORT = 5000

clients = {}
lock = threading.Lock()


# Send message to all connected clients
def broadcast(message):

    with lock:
        disconnected = []

        for client, username in clients.items():
            try:
                client.sendall((message + "\n").encode("utf-8"))
            except OSError:
                disconnected.append(client)

        for client in disconnected:
            clients.pop(client, None)


# Handle each client separately
def handle_client(conn, address):

    username = None

    try:
        conn.sendall(b"Enter your username:\n")

        username = conn.makefile("r", encoding="utf-8",
                                 newline="\n").readline().strip()

        if not username:
            return

        with lock:
            clients[conn] = username

        print(f"{username} connected from {address}")

        broadcast(f"SERVER: {username} joined the chat.")

        reader = conn.makefile("r", encoding="utf-8", newline="\n")

        while True:

            message = reader.readline()

            if not message:
                break

            message = message.rstrip("\r\n")

            if message.lower() == "/exit":
                break

            if message.strip():
                broadcast(f"{username}: {message}")
                print(f"{username}: {message}")

    except (ConnectionError, OSError) as e:
        print("Connection error:", e)

    finally:

        with lock:
            clients.pop(conn, None)

        if username:
            broadcast(f"SERVER: {username} left the chat.")
            print(f"{username} disconnected.")

        conn.close()


def main():

    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    server.bind((HOST, PORT))
    server.listen()

    print(f"Chat Server started on port {PORT}")
    print("Waiting for clients...")

    try:
        while True:

            conn, address = server.accept()

            print("New client connected:", address)

            # Create a separate thread for each client
            thread = threading.Thread(
                target=handle_client,
                args=(conn, address),
                daemon=True
            )

            thread.start()

    except KeyboardInterrupt:
        print("\nServer shutting down.")

    finally:
        server.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# No input required.
# Run ChatServer.py first.
# Start multiple ChatClient.py instances in separate terminals.
