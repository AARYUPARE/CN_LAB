
import socket
import os
import struct

HOST = "127.0.0.1"
PORT = 5000

AUDIO_FORMATS = (".mp3", ".wav", ".aac", ".flac", ".ogg")
VIDEO_FORMATS = (".mp4", ".mkv", ".avi", ".mov", ".wmv")


def receive_line(sock):
    data = bytearray()

    while True:
        ch = sock.recv(1)

        if not ch:
            raise ConnectionError("Server disconnected")

        if ch == b"\n":
            return data.decode("utf-8")

        data.extend(ch)


def send_file(sock, file_path, file_type):
    if not os.path.isfile(file_path):
        print("File does not exist!")
        return

    filename = os.path.basename(file_path)
    file_size = os.path.getsize(file_path)

    # Send command and filename
    sock.sendall((file_type + "\n").encode("utf-8"))
    sock.sendall(filename.encode("utf-8") + b"\n")

    # Send 8-byte file size
    sock.sendall(struct.pack("!Q", file_size))

    # Send actual binary file contents
    with open(file_path, "rb") as file:
        while True:
            chunk = file.read(4096)

            if not chunk:
                break

            sock.sendall(chunk)

    print("Server:", receive_line(sock))


def audio_menu(sock):
    print("\n--- AUDIO FILE TRANSFER ---")
    print("Supported formats: MP3, WAV, AAC, FLAC, OGG")

    path = input("Enter audio file path: ")

    if not path.lower().endswith(AUDIO_FORMATS):
        print("Please select a valid audio file!")
        return

    send_file(sock, path, "AUDIO")


def video_menu(sock):
    print("\n--- VIDEO FILE TRANSFER ---")
    print("Supported formats: MP4, MKV, AVI, MOV, WMV")

    path = input("Enter video file path: ")

    if not path.lower().endswith(VIDEO_FORMATS):
        print("Please select a valid video file!")
        return

    send_file(sock, path, "VIDEO")


def main():
    client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

    try:
        client.connect((HOST, PORT))
        print("Connected to TCP Server!")

        while True:
            print("\n===== FILE TRANSFER MENU =====")
            print("1. Audio File Transfer")
            print("2. Video File Transfer")
            print("3. Exit")

            choice = input("Enter your choice: ")

            if choice == "1":
                audio_menu(client)

            elif choice == "2":
                video_menu(client)

            elif choice == "3":
                client.sendall(b"EXIT\n")
                print("Server:", receive_line(client))
                break

            else:
                print("Invalid choice!")

    except (ConnectionError, OSError, struct.error) as e:
        print("Connection error:", e)

    finally:
        client.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# Enter your choice: 1
# Enter audio file path: C:\Users\YourName\Music\song.mp3
#
# Enter your choice: 2
# Enter video file path: C:\Users\YourName\Videos\sample.mp4
#
# Enter your choice: 3
# Exit
