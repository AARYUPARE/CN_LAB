
import socket


def divide(data, divisor):

    bits = list(data)

    n = len(bits)
    m = len(divisor)

    for i in range(n - m + 1):

        if bits[i] == '1':

            for j in range(m):

                if bits[i + j] == divisor[j]:
                    bits[i + j] = '0'
                else:
                    bits[i + j] = '1'

    return ''.join(bits[n - m + 1:])


# Create server socket
server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

server.bind(('0.0.0.0', 5000))

server.listen(5)

print("CRC Server Started...")
print("Waiting for client on port 5000...")

while True:

    conn, addr = server.accept()

    print("\nClient Connected:", addr)

    with conn:

        received = conn.recv(1024).decode().strip()

        parts = received.split('|')

        if len(parts) != 2:

            print("Invalid message format!")
            conn.sendall(b"Invalid message format!")
            continue

        frame = parts[0]
        divisor = parts[1]

        print("Received Frame:", frame)
        print("Divisor:", divisor)

        if (not frame or not divisor
                or any(bit not in '01' for bit in frame)
                or any(bit not in '01' for bit in divisor)
                or len(divisor) < 2
                or divisor[0] != '1'
                or len(frame) < len(divisor)):

            print("Invalid CRC Data!")
            conn.sendall(b"Invalid CRC Data!")
            continue

        # Perform CRC checking
        remainder = divide(frame, divisor)

        print("Remainder:", remainder)

        if all(bit == '0' for bit in remainder):

            print("No Error Detected!")
            print("Data Received Successfully!")

            original = frame[:len(frame) - len(divisor) + 1]

            print("Original Data:", original)

            response = "No Error Detected! Data is Valid."

        else:

            print("Error Detected!")

            response = "Error Detected! CRC Check Failed."

        conn.sendall(response.encode())

