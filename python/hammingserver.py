
import socket


def is_power_of_two(n):
    return n > 0 and (n & (n - 1)) == 0


def process_data(received):

    code = list(received)
    n = len(code)

    error_position = 0

    # Calculate syndrome
    p = 1

    while p <= n:

        parity = 0

        for i in range(1, n + 1):

            if (i & p) != 0 and code[i - 1] == '1':
                parity ^= 1

        if parity == 1:
            error_position += p

        p *= 2

    print("\nReceived Data:", received)

    if error_position == 0:

        print("No error detected.")

    elif error_position <= n:

        print("Error detected at position:", error_position)

        # Correct erroneous bit
        index = error_position - 1

        if code[index] == '1':
            code[index] = '0'
        else:
            code[index] = '1'

        print("Error corrected!")

    else:

        return "Invalid syndrome. Cannot correct."

    # Extract original data bits
    original = ""

    for i in range(1, n + 1):

        if not is_power_of_two(i):
            original += code[i - 1]

    binary = original

    ascii_value = int(binary, 2)

    character = chr(ascii_value)

    corrected = ''.join(code)

    print("Corrected Hamming Code:", corrected)
    print("Original ASCII Bits:", binary)
    print("ASCII Value:", ascii_value)
    print("Original Character:", character)

    return "Decoded Character: " + character


# Server
server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

server.bind(('0.0.0.0', 5000))

server.listen(5)

print("Hamming Code Server Started...")
print("Waiting for client on port 5000...")

while True:

    conn, addr = server.accept()

    print("\nClient Connected:", addr)

    with conn:

        received = conn.recv(1024).decode().strip()

        if (len(received) in (11, 12)
                and all(bit in '01' for bit in received)):

            response = process_data(received)

        else:

            print("Invalid Hamming Code!")
            response = "Invalid Hamming Code!"

        conn.sendall(response.encode())

