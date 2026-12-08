
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class hammingclient {

    static boolean isPowerOfTwo(int n) {
        return (n & (n - 1)) == 0;
    }

    static String encode(String data) {

        int m = data.length();
        int r = 4;

        int n = m + r;

        char[] code = new char[n];

        // Initialize array
        for (int i = 0; i < n; i++) {
            code[i] = '0';
        }

        // Place data bits
        int j = 0;

        for (int i = 1; i <= n; i++) {

            if (!isPowerOfTwo(i)) {
                code[i - 1] = data.charAt(j);
                j++;
            }
        }

        // Calculate parity bits
        for (int p = 1; p <= n; p *= 2) {

            int parity = 0;

            for (int i = 1; i <= n; i++) {

                if ((i & p) != 0 && i != p &&
                    code[i - 1] == '1') {

                    parity ^= 1;
                }
            }

            code[p - 1] = (parity == 1) ? '1' : '0';
        }

        return new String(code);
    }

    public static void main(String[] args) {

        try(Scanner sc = new Scanner(System.in);) {

            System.out.print("Enter a character: ");
            String input = sc.nextLine();

            if (input.length() != 1) {
                System.out.println("Enter exactly one character!");
                return;
            }

            char ch = input.charAt(0);

            System.out.println("\n1. 7-bit ASCII");
            System.out.println("2. 8-bit ASCII");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();

            int ascii = ch;

            if (choice != 1 && choice != 2) {
                System.out.println("Invalid choice!");
                return;
            }

            if (choice == 1 && ascii > 127) {
                System.out.println("Character is outside 7-bit ASCII!");
                return;
            }

            if (ascii > 255) {
                System.out.println("Character is outside 8-bit range!");
                return;
            }

            int bits = (choice == 1) ? 7 : 8;

            String binary = String.format(
                "%" + bits + "s",
                Integer.toBinaryString(ascii)
            ).replace(' ', '0');

            System.out.println("\nASCII Value: " + ascii);
            System.out.println("Binary Data: " + binary);

            // Generate Hamming Code
            String encoded = encode(binary);

            System.out.println("Hamming Code: " + encoded);

            // Error injection
            System.out.print(
                "\nEnter error position (0 for no error, 1 to "
                + encoded.length() + " to introduce error): "
            );

            int position = sc.nextInt();

            if (position < 0 || position > encoded.length()) {
                System.out.println("Invalid error position!");
                return;
            }

            char[] transmitted = encoded.toCharArray();

            if (position != 0) {

                int index = position - 1;

                transmitted[index] =
                    (transmitted[index] == '1') ? '0' : '1';

                System.out.println("Error introduced!");
            }

            String sendData = new String(transmitted);

            System.out.println("Transmitted Data: " + sendData);

            // Connect to server
            try (
                Socket socket = new Socket("localhost", 5000);

                PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true
                );

                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                )
            ) {

                // Send encoded data
                out.println(sendData);

                System.out.println("\nData sent to server!");

                // Receive server response
                String response = in.readLine();

                System.out.println("Server Response: " + response);
            }

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
