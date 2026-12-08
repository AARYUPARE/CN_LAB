
import socket
import os
import struct

HOST = "0.0.0.0"
PORT = 5000


def receive_line(conn):
    data = bytearray()

    while True:
        ch = conn.recv(1)

        if not ch:
            raise ConnectionError("Client disconnected")

        if ch == b"\n":
            return data.decode("utf-8")

        data.extend(ch)


def receive_exact(conn, size):
    data = bytearray()

    while len(data) < size:
        chunk = conn.recv(min(4096, size - len(data)))

        if not chunk:
            raise ConnectionError("File transfer interrupted")

        data.extend(chunk)

    return bytes(data)


def receive_file(conn, folder):
    filename = receive_line(conn)

    # Receive 8-byte file size
    file_size = struct.unpack("!Q", receive_exact(conn, 8))[0]

    if file_size < 0:
        raise ValueError("Invalid file size")

    # Keep only the filename
    filename = os.path.basename(filename.replace("\\", "/"))

    if not filename:
        raise ValueError("Invalid filename")

    os.makedirs(folder, exist_ok=True)

    filepath = os.path.join(folder, filename)
    remaining = file_size

    with open(filepath, "wb") as file:
        while remaining > 0:
            chunk = conn.recv(min(4096, remaining))

            if not chunk:
                raise ConnectionError("File transfer interrupted")

            file.write(chunk)
            remaining -= len(chunk)

    print("File received:", filename)
    print("Saved at:", os.path.abspath(filepath))

    conn.sendall(b"File Received Successfully!\n")


def handle_client(conn, address):
    print("\nClient connected:", address)

    try:
        while True:
            command = receive_line(conn)

            if command == "AUDIO":
                print("Audio transfer requested.")
                receive_file(conn, "received_audio")

            elif command == "VIDEO":
                print("Video transfer requested.")
                receive_file(conn, "received_video")

            elif command == "EXIT":
                conn.sendall(b"Goodbye Client!\n")
                print("Client disconnected.")
                break

            else:
                conn.sendall(b"Invalid Command!\n")

    except (ConnectionError, OSError, ValueError, struct.error) as e:
        print("Transfer error:", e)

    finally:
        conn.close()


def main():
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)

    server.bind((HOST, PORT))
    server.listen()

    print(f"TCP File Transfer Server running on port {PORT}...")

    try:
        while True:
            conn, address = server.accept()
            handle_client(conn, address)

    except KeyboardInterrupt:
        print("\nServer shutting down.")

    finally:
        server.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# No input required.
# Run this file first to start the server.
# Audio files are saved in received_audio.
# Video files are saved in received_video.
