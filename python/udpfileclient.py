
import socket
import os
import struct

SERVER_IP = "127.0.0.1"
SERVER_PORT = 5000

BUFFER_SIZE = 1024
TIMEOUT = 1
MAX_RETRIES = 5

AUDIO_FORMATS = (".mp3", ".wav", ".aac", ".flac", ".ogg")
VIDEO_FORMATS = (".mp4", ".mkv", ".avi", ".mov", ".wmv")
SCRIPT_FORMATS = (".py", ".java", ".js", ".cpp", ".c")


def receive_from_server(sock, server):
    while True:
        data, address = sock.recvfrom(2048)

        if address == server:
            return data.decode("utf-8")


def transfer_file(sock, category, filepath, server):
    if not os.path.isfile(filepath):
        print("File does not exist!")
        return

    filename = os.path.basename(filepath)

    if "|" in filename or "\n" in filename:
        print("Filename cannot contain | or newline characters.")
        return

    file_size = os.path.getsize(filepath)

    start_message = (
        f"START|{category}|{filename}|{file_size}"
    ).encode("utf-8")

    sock.settimeout(TIMEOUT)

    # Send file information and wait for READY
    ready = False

    for attempt in range(MAX_RETRIES):
        sock.sendto(start_message, server)

        try:
            response = receive_from_server(sock, server)

            if response == "READY":
                ready = True
                break

            if response.startswith("ERROR|"):
                print("Server:", response)
                return

        except socket.timeout:
            print(f"Waiting for server... Retry {attempt + 1}")

    if not ready:
        print("Server did not respond. Transfer cancelled.")
        return

    print("Server is ready. Sending file...")

    sequence = 0

    try:
        with open(filepath, "rb") as file:

            while True:
                chunk = file.read(BUFFER_SIZE)

                if not chunk:
                    break

                # Add 4-byte sequence number to each packet
                packet = struct.pack("!I", sequence) + chunk

                acknowledged = False

                for attempt in range(MAX_RETRIES):
                    sock.sendto(packet, server)

                    try:
                        response = receive_from_server(sock, server)

                        if response == f"ACK|{sequence}":
                            acknowledged = True
                            break

                    except socket.timeout:
                        print(f"Packet {sequence} timeout. "
                              f"Retransmitting...")

                if not acknowledged:
                    print(f"Packet {sequence} failed after "
                          "maximum retries.")
                    return

                print(f"Packet {sequence} acknowledged.")
                sequence += 1

        # Final confirmation handshake
        completed = False

        for attempt in range(MAX_RETRIES):
            sock.sendto(b"FIN", server)

            try:
                response = receive_from_server(sock, server)

                if response == "DONE":
                    completed = True
                    break

            except socket.timeout:
                print("Waiting for final confirmation...")

        if completed:
            print("File transferred successfully!")
        else:
            print("All data packets were acknowledged, but final "
                  "confirmation was not received.")

    finally:
        sock.settimeout(None)


def main():
    server = (SERVER_IP, SERVER_PORT)

    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as client:

        print("UDP Client started.")
        print(f"Server: {SERVER_IP}:{SERVER_PORT}")

        while True:
            print("\n===== UDP FILE TRANSFER MENU =====")
            print("1. Script File Transfer")
            print("2. Text File Transfer")
            print("3. Audio File Transfer")
            print("4. Video File Transfer")
            print("5. Exit")

            choice = input("Enter your choice: ")

            if choice == "1":
                category = "SCRIPT"
                formats = SCRIPT_FORMATS

            elif choice == "2":
                category = "TEXT"
                formats = (".txt",)

            elif choice == "3":
                category = "AUDIO"
                formats = AUDIO_FORMATS

            elif choice == "4":
                category = "VIDEO"
                formats = VIDEO_FORMATS

            elif choice == "5":
                print("Client exiting...")
                break

            else:
                print("Invalid choice!")
                continue

            print("Supported formats:", ", ".join(formats))
            filepath = input("Enter file path: ")

            if not filepath.lower().endswith(formats):
                print("Invalid file format!")
                continue

            transfer_file(client, category, filepath, server)


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# Enter your choice: 1
# Enter file path: C:\Users\YourName\Desktop\script.py
#
# Enter your choice: 2
# Enter file path: C:\Users\YourName\Desktop\notes.txt
#
# Enter your choice: 3
# Enter file path: C:\Users\YourName\Music\song.mp3
#
# Enter your choice: 4
# Enter file path: C:\Users\YourName\Videos\sample.mp4
#
# Enter your choice: 5
# Exit
