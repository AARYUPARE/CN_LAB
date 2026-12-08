
import socket


def is_power_of_two(n):
    return n > 0 and (n & (n - 1)) == 0


def encode(data):

    m = len(data)
    r = 4
    n = m + r

    code = ['0'] * n

    # Place data bits
    j = 0

    for i in range(1, n + 1):

        if not is_power_of_two(i):
            code[i - 1] = data[j]
            j += 1

    # Calculate parity bits
    p = 1

    while p <= n:

        parity = 0

        for i in range(1, n + 1):

            if (i & p) != 0 and i != p:
                if code[i - 1] == '1':
                    parity ^= 1

        code[p - 1] = str(parity)

        p *= 2

    return ''.join(code)


# Client
ch = input("Enter a character: ")

if len(ch) != 1:
    print("Enter exactly one character!")

else:

    print("\n1. 7-bit ASCII")
    print("2. 8-bit ASCII")

    choice = int(input("Enter choice: "))

    ascii_value = ord(ch)

    if choice not in (1, 2):
        print("Invalid choice!")

    elif choice == 1 and ascii_value > 127:
        print("Character is outside 7-bit ASCII!")

    elif ascii_value > 255:
        print("Character is outside 8-bit range!")

    else:

        bits = 7 if choice == 1 else 8

        # ASCII to binary
        binary = format(ascii_value, '0' + str(bits) + 'b')

        print("\nASCII Value:", ascii_value)
        print("Binary Data:", binary)

        # Generate Hamming Code
        encoded = encode(binary)

        print("Hamming Code:", encoded)

        # Introduce error
        position = int(input(
            "\nEnter error position (0 for no error, "
            "1 to " + str(len(encoded)) + " to introduce error): "
        ))

        if position < 0 or position > len(encoded):
            print("Invalid error position!")

        else:

            transmitted = list(encoded)

            if position != 0:

                index = position - 1

                if transmitted[index] == '1':
                    transmitted[index] = '0'
                else:
                    transmitted[index] = '1'

                print("Error introduced!")

            send_data = ''.join(transmitted)

            print("Transmitted Data:", send_data)

            # Connect to server
            try:

                client = socket.socket(
                    socket.AF_INET,
                    socket.SOCK_STREAM
                )

                client.connect(('127.0.0.1', 5000))

                # Send encoded data
                client.sendall((send_data + '\n').encode())

                print("\nData sent to server!")

                # Receive response
                response = client.recv(1024).decode()

                print("Server Response:", response)

                client.close()

            except Exception as e:

                print("Error:", e)

