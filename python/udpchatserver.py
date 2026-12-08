
import socket
import threading
from queue import Queue

HOST = "0.0.0.0"
PORT = 5000

clients = {}
clients_lock = threading.Lock()
message_queue = Queue()

server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
server.bind((HOST, PORT))

print(f"UDP Chat Server started on port {PORT}")


# Thread to broadcast messages to all clients
def broadcast_messages():

    while True:
        message = message_queue.get()
        data = message.encode("utf-8")

        with clients_lock:
            for address in list(clients.values()):
                try:
                    server.sendto(data, address)
                except OSError:
                    pass


# Thread to receive messages from clients
def receive_messages():

    while True:
        try:
            data, address = server.recvfrom(2048)
            received = data.decode("utf-8")

            parts = received.split("|", 2)

            if len(parts) < 2:
                continue

            command = parts[0]
            username = parts[1]

            if command == "JOIN":

                with clients_lock:
                    clients[username] = address

                print(f"{username} joined the chat.")
                message_queue.put(f"{username} joined the chat.")

            elif command == "MSG" and len(parts) == 3:

                message = parts[2]

                print(f"{username}: {message}")
                message_queue.put(f"{username}: {message}")

            elif command == "EXIT":

                with clients_lock:
                    if clients.get(username) == address:
                        clients.pop(username, None)

                print(f"{username} left the chat.")
                message_queue.put(f"{username} left the chat.")

        except Exception as e:
            print("Receive error:", e)


# Start separate threads
threading.Thread(
    target=receive_messages, daemon=True
).start()

threading.Thread(
    target=broadcast_messages, daemon=True
).start()

# Keep server running
try:
    while True:
        threading.Event().wait()
except KeyboardInterrupt:
    print("\nServer stopped.")
    server.close()


# SAMPLE OUTPUT:
# UDP Chat Server started on port 5000
# Aary joined the chat.
# Rahul joined the chat.
# Aary: Hello everyone!
# Rahul: Hi Aary!
# Aary left the chat.
