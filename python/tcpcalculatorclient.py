
import socket

HOST = "127.0.0.1"
PORT = 5000


def receive_response(client):
    data = bytearray()

    while True:
        ch = client.recv(1)

        if not ch:
            raise ConnectionError("Server disconnected")

        if ch == b"\n":
            return data.decode("utf-8")

        data.extend(ch)


def send_request(client, request):
    client.sendall(request.encode("utf-8") + b"\n")
    print("\nServer:", receive_response(client))


def arithmetic_menu(client):
    while True:
        print("\n--- ARITHMETIC CALCULATOR ---")
        print("1. Addition")
        print("2. Subtraction")
        print("3. Multiplication")
        print("4. Division")
        print("5. Modulus")
        print("6. Power")
        print("7. Back to Main Menu")

        choice = input("Enter your choice: ")

        operations = {
            "1": "ADD",
            "2": "SUB",
            "3": "MUL",
            "4": "DIV",
            "5": "MOD",
            "6": "POW"
        }

        if choice == "7":
            break

        if choice not in operations:
            print("Invalid choice!")
            continue

        try:
            a = float(input("Enter first number: "))
            b = float(input("Enter second number: "))

            request = f"ARITH|{operations[choice]}|{a}|{b}"
            send_request(client, request)

        except ValueError:
            print("Please enter valid numbers.")


def trigonometry_menu(client):
    while True:
        print("\n--- TRIGONOMETRY CALCULATOR ---")
        print("1. Sine")
        print("2. Cosine")
        print("3. Tangent")
        print("4. Back to Main Menu")

        choice = input("Enter your choice: ")

        operations = {
            "1": "SIN",
            "2": "COS",
            "3": "TAN"
        }

        if choice == "4":
            break

        if choice not in operations:
            print("Invalid choice!")
            continue

        try:
            angle = float(input("Enter angle in degrees: "))

            request = f"TRIG|{operations[choice]}|{angle}"
            send_request(client, request)

        except ValueError:
            print("Please enter a valid angle.")


def main():
    client = socket.socket(socket.AF_INET, socket.SOCK_STREAM)

    try:
        client.connect((HOST, PORT))
        print("Connected to Calculator Server!")

        while True:
            print("\n===== MAIN MENU =====")
            print("1. Arithmetic Calculator")
            print("2. Trigonometry Calculator")
            print("3. Exit")

            choice = input("Enter your choice: ")

            if choice == "1":
                arithmetic_menu(client)

            elif choice == "2":
                trigonometry_menu(client)

            elif choice == "3":
                client.sendall(b"EXIT\n")
                print("Server:", receive_response(client))
                break

            else:
                print("Invalid choice!")

    except (ConnectionError, OSError) as e:
        print("Error:", e)

    finally:
        client.close()


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
# Main Menu: 1
# Arithmetic Menu: 1
# First number: 10
# Second number: 5
# Expected result: 15
#
# Main Menu: 1
# Arithmetic Menu: 4
# First number: 20
# Second number: 4
# Expected result: 5
#
# Main Menu: 2
# Trigonometry Menu: 1
# Angle: 30
# Expected result: 0.500000
#
# Main Menu: 2
# Trigonometry Menu: 3
# Angle: 45
# Expected result: 1.000000
#
# Main Menu: 3
# Exit
