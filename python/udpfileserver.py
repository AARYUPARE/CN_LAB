
import socket
import os
import struct

HOST = "0.0.0.0"
PORT = 5000

BUFFER_SIZE = 1024
MAX_PACKET_SIZE = BUFFER_SIZE + 4

FOLDERS = {
    "SCRIPT": "received_scripts",
    "TEXT": "received_text",
    "AUDIO": "received_audio",
    "VIDEO": "received_video"
}


def send_message(sock, message, address):
    sock.sendto(message.encode("utf-8"), address)


def handle_client(sock, start_packet, address):
    try:
        request = start_packet.decode("utf-8").split("|", 3)

        if len(request) != 4 or request[0] != "START":
            send_message(sock, "ERROR|Invalid request", address)
            return

        category = request[1]
        filename = os.path.basename(request[2].replace("\\", "/"))

        if category not in FOLDERS or not filename:
            send_message(sock, "ERROR|Invalid file information", address)
            return

        file_size = int(request[3])

        if file_size < 0:
            send_message(sock, "ERROR|Invalid file size", address)
            return

        folder = FOLDERS[category]
        os.makedirs(folder, exist_ok=True)

        filepath = os.path.join(folder, filename)

        total_packets = (file_size + BUFFER_SIZE - 1) // BUFFER_SIZE
        remaining = file_size
        expected_sequence = 0

        print(f"\nReceiving {category} file: {filename}")

        send_message(sock, "READY", address)

        with open(filepath, "wb") as file:

            while remaining > 0:
                packet, sender = sock.recvfrom(MAX_PACKET_SIZE)

                if sender != address:
                    continue

                # Client may retry START if READY was lost
                if packet.startswith(b"START|"):
                    send_message(sock, "READY", address)
                    continue

                if len(packet) < 4:
                    continue

                sequence = struct.unpack("!I", packet[:4])[0]
                data = packet[4:]

                if sequence == expected_sequence:
                    expected_length = min(BUFFER_SIZE, remaining)

                    if len(data) != expected_length:
                        continue

                    file.write(data)
                    remaining -= len(data)

                    send_message(sock, f"ACK|{sequence}", address)

                    print(f"Received packet {sequence + 1}/{total_packets}")

                    expected_sequence += 1

                elif sequence < expected_sequence:
                    # Duplicate packet: send ACK again
                    send_message(sock, f"ACK|{sequence}", address)

        # Wait for final confirmation request
        while True:
            packet, sender = sock.recvfrom(2048)

            if sender != address:
                continue

            if packet == b"FIN":
                send_message(sock, "DONE", address)
                break

        print("File received successfully!")
        print("Saved at:", os.path.abspath(filepath))

    except (ValueError, OSError, struct.error) as e:
        print("Transfer error:", e)
        send_message(sock, "ERROR|Transfer failed", address)


def main():
    server = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    server.bind((HOST, PORT))

    print(f"UDP File Transfer Server running on port {PORT}...")

    try:
        while True:
            packet, address = server.recvfrom(2048)

            if packet.startswith(b"START|"):
                handle_client(server, packet, address)

    except KeyboardInterrupt:
        print("\nServer shutting down.")

    finally:
        server.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# No input required.
# Run this file first to start the UDP server.
#
# Received files are saved in:
# received_scripts/
# received_text/
# received_audio/
# received_video/
