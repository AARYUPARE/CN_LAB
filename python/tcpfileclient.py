
import socket
import os
import struct

HOST = "127.0.0.1"
PORT = 5000


def receive_line(sock):
    data = bytearray()

    while True:
        ch = sock.recv(1)

        if not ch:
            raise ConnectionError("Server disconnected")

        if ch == b"\n":
            return data.decode("utf-8")

        data.extend(ch)


def main():
    client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

    try:
        client.connect((HOST, PORT))
        print("Connected to TCP Server!")

        while True:
            print("\n----- TCP MENU -----")
            print("1. Say Hello")
            print("2. File Transfer")
            print("3. Exit")

            choice = input("Enter your choice: ")

            if choice == "1":
                client.sendall(b"HELLO\n")
                client.sendall(b"Hello Server!\n")

                response = receive_line(client)
                print("Server says:", response)

            elif choice == "2":
                filepath = input("Enter file path: ")

                if not os.path.isfile(filepath):
                    print("File does not exist!")
                    continue

                filename = os.path.basename(filepath)
                file_size = os.path.getsize(filepath)

                # Send command and filename
                client.sendall(b"FILE\n")
                client.sendall(filename.encode("utf-8") + b"\n")

                # Send 8-byte file size
                client.sendall(struct.pack("!Q", file_size))

                # Send file contents
                with open(filepath, "rb") as file:
                    while True:
                        chunk = file.read(4096)

                        if not chunk:
                            break

                        client.sendall(chunk)

                response = receive_line(client)
                print("Server says:", response)

            elif choice == "3":
                client.sendall(b"EXIT\n")

                response = receive_line(client)
                print("Server says:", response)
                break

            else:
                print("Invalid choice! Try again.")

    except (ConnectionError, OSError) as e:
        print("Error:", e)

    finally:
        client.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# Enter your choice: 1
# Enter your choice: 2
# Enter file path: C:\Users\YourName\Desktop\test.txt
# Enter your choice: 3
