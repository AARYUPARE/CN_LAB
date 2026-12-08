
def nrz_l(data):
    print("\nNRZ-L Encoding:")

    for bit in data:
        if bit == '1':
            print("+V", end=" ")
        else:
            print("-V", end=" ")

    print()


def nrz_i(data):
    print("\nNRZ-I Encoding:")

    level = -1

    for bit in data:
        if bit == '1':
            level = -level

        if level == 1:
            print("+V", end=" ")
        else:
            print("-V", end=" ")

    print()


def bipolar_ami(data):
    print("\nBipolar AMI Encoding:")

    level = -1

    for bit in data:
        if bit == '0':
            print("0V", end=" ")
        else:
            level = -level

            if level == 1:
                print("+V", end=" ")
            else:
                print("-V", end=" ")

    print()


data = input("Enter binary data: ")

if not data or any(bit not in '01' for bit in data):
    print("Invalid binary input!")

else:
    while True:
        print("\n--- NRZ Variants Menu ---")
        print("1. NRZ-L")
        print("2. NRZ-I")
        print("3. Bipolar AMI")
        print("4. Exit")

        choice = int(input("Enter choice: "))

        if choice == 1:
            nrz_l(data)

        elif choice == 2:
            nrz_i(data)

        elif choice == 3:
            bipolar_ami(data)

        elif choice == 4:
            print("Exiting...")
            break

        else:
            print("Invalid choice!")
