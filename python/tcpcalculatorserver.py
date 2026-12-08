
import socket
import math

HOST = "0.0.0.0"
PORT = 5000


def calculate_arithmetic(operation, a, b):
    if operation == "ADD":
        return a + b
    elif operation == "SUB":
        return a - b
    elif operation == "MUL":
        return a * b
    elif operation == "DIV":
        if b == 0:
            raise ValueError("Division by zero is not allowed")
        return a / b
    elif operation == "MOD":
        if b == 0:
            raise ValueError("Modulus by zero is not allowed")
        return a % b
    elif operation == "POW":
        return a ** b
    else:
        raise ValueError("Invalid arithmetic operation")


def calculate_trigonometry(operation, angle):
    radians = math.radians(angle)

    if operation == "SIN":
        return math.sin(radians)
    elif operation == "COS":
        return math.cos(radians)
    elif operation == "TAN":
        if abs(math.cos(radians)) < 1e-10:
            raise ValueError("Tangent is undefined for this angle")
        return math.tan(radians)
    else:
        raise ValueError("Invalid trigonometric operation")


def handle_client(conn, address):
    print(f"\nClient connected: {address}")

    with conn:
        while True:
            data = bytearray()

            # Receive one complete request
            while True:
                chunk = conn.recv(1)

                if not chunk:
                    print("Client disconnected.")
                    return

                if chunk == b"\n":
                    break

                data.extend(chunk)

            try:
                request = data.decode("utf-8").split("|")

                if request[0] == "ARITH":
                    operation = request[1]
                    a = float(request[2])
                    b = float(request[3])

                    result = calculate_arithmetic(operation, a, b)

                elif request[0] == "TRIG":
                    operation = request[1]
                    angle = float(request[2])

                    result = calculate_trigonometry(operation, angle)

                elif request[0] == "EXIT":
                    conn.sendall(b"Goodbye Client!\n")
                    print("Client disconnected.")
                    return

                else:
                    raise ValueError("Invalid calculator type")

                response = f"Result: {result:.6f}"
                print("Request:", request)
                print(response)

            except (ValueError, IndexError, OverflowError) as e:
                response = f"Error: {e}"

            conn.sendall(response.encode("utf-8") + b"\n")


def main():
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)

    server.bind((HOST, PORT))
    server.listen()

    print(f"TCP Calculator Server running on port {PORT}...")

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
