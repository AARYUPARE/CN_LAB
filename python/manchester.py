
def print_wave(data, differential):

    rows = 5
    cols = len(data) * 6 + 1

    arr = [[' ' for j in range(cols)] for i in range(rows)]

    level = -1

    for i in range(len(data)):

        start = i * 6

        if differential:

            if data[i] == '0':
                level = -level

            # Beginning transition
            if i > 0 or level == 1:
                arr[2][start] = '|'

            # First half
            if level == 1:
                arr[0][start + 1] = '_'
                arr[0][start + 2] = '_'
            else:
                arr[4][start + 1] = '_'
                arr[4][start + 2] = '_'

            level = -level

            # Middle transition
            arr[2][start + 3] = '|'

            # Second half
            if level == 1:
                arr[0][start + 4] = '_'
            else:
                arr[4][start + 4] = '_'

        else:

            if data[i] == '0':

                arr[4][start + 1] = '_'
                arr[4][start + 2] = '_'

                arr[2][start + 3] = '|'

                arr[0][start + 4] = '_'

            else:

                arr[0][start + 1] = '_'
                arr[0][start + 2] = '_'

                arr[2][start + 3] = '|'

                arr[4][start + 4] = '_'

    print("\nEncoded Waveform:")

    for i in range(rows):
        for j in range(cols):
            print(arr[i][j], end="")
        print()


data = input("Enter binary data: ")

if not data or any(bit not in '01' for bit in data):
    print("Invalid binary input!")

else:
    while True:

        print("\n--- Encoding Menu ---")
        print("1. Manchester Encoding")
        print("2. Differential Manchester Encoding")
        print("3. Exit")

        choice = int(input("Enter choice: "))

        if choice == 1:
            print_wave(data, False)

        elif choice == 2:
            print_wave(data, True)

        elif choice == 3:
            print("Exiting...")
            break

        else:
            print("Invalid choice!")
