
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


# Take input
data = input("Enter binary data: ")

divisor = input("Enter divisor: ")

if (not data or not divisor
        or any(bit not in '01' for bit in data)
        or any(bit not in '01' for bit in divisor)
        or len(divisor) < 2
        or divisor[0] != '1'):

    print("Invalid binary data or divisor!")

else:

    r = len(divisor) - 1

    # Append zeros
    appended = data + ('0' * r)

    print("\nData:", data)
    print("Divisor:", divisor)
    print("Data after appending zeros:", appended)

    # Calculate CRC remainder
    remainder = divide(appended, divisor)

    print("CRC Remainder:", remainder)

    # Generate transmitted frame
    frame = data + remainder

    print("Transmitted Frame:", frame)

    # Introduce error
    position = int(input(
        "\nEnter error position (0 for no error, "
        "1 to " + str(len(frame)) + " to introduce error): "
    ))

    if position < 0 or position > len(frame):

        print("Invalid error position!")

    else:

        transmitted = list(frame)

        if position != 0:

            index = position - 1

            if transmitted[index] == '1':
                transmitted[index] = '0'
            else:
                transmitted[index] = '1'

            print("Error Introduced!")

        send_data = ''.join(transmitted)

        print("Final Transmitted Frame:", send_data)

        # Connect to server
        try:

            client = socket.socket(
                socket.AF_INET,
                socket.SOCK_STREAM
            )

            client.connect(('127.0.0.1', 5000))

            # Send frame and divisor
            message = send_data + "|" + divisor + "\n"

            client.sendall(message.encode())

            print("\nData sent to server!")

            # Receive response
            response = client.recv(1024).decode()

            print("Server Response:", response)

            client.close()

        except Exception as e:

            print("Connection Error:", e)

