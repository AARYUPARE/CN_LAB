
def unipolar_nrz(data):
    print("\nUnipolar NRZ Encoding:")

    for bit in data:
        if bit == '1':
            print("V", end=" ")
        else:
            print("0V", end=" ")

    print()


def polar_nrz(data):
    print("\nPolar NRZ Encoding:")

    for bit in data:
        if bit == '1':
            print("+V", end=" ")
        else:
            print("-V", end=" ")

    print()


data = input("Enter binary data: ")

if not data or any(bit not in '01' for bit in data):
    print("Invalid binary input!")

else:
    while True:
        print("\n--- NRZ Encoding Menu ---")
        print("1. Unipolar NRZ")
        print("2. Polar NRZ")
        print("3. Exit")

        choice = int(input("Enter choice: "))

        if choice == 1:
            unipolar_nrz(data)

        elif choice == 2:
            polar_nrz(data)

        elif choice == 3:
            print("Exiting...")
            break

        else:
            print("Invalid choice!")
