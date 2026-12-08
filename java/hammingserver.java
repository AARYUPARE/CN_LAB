
import java.net.*;
import java.io.*;

public class hammingserver {

    static boolean isPowerOfTwo(int n) {
        return (n & (n - 1)) == 0;
    }

    static void processData(String received, PrintWriter out) {

        char[] code = received.toCharArray();

        int n = code.length;
        int errorPosition = 0;

        // Calculate syndrome
        for (int p = 1; p <= n; p *= 2) {

            int parity = 0;

            for (int i = 1; i <= n; i++) {

                if ((i & p) != 0 && code[i - 1] == '1') {
                    parity ^= 1;
                }
            }

            if (parity == 1) {
                errorPosition += p;
            }
        }

        System.out.println("\nReceived Data: " + received);

        if (errorPosition == 0) {
            System.out.println("No error detected.");
        }
        else if (errorPosition <= n) {

            System.out.println("Error detected at position: "
                               + errorPosition);

            // Correct the erroneous bit
            int index = errorPosition - 1;

            code[index] = (code[index] == '1') ? '0' : '1';

            System.out.println("Error corrected!");
        }
        else {
            System.out.println("Invalid syndrome. Cannot correct.");
            out.println("Invalid syndrome. Cannot correct.");
            return;
        }

        StringBuilder original = new StringBuilder();

        // Extract data bits (excluding parity positions)
        for (int i = 1; i <= n; i++) {

            if (!isPowerOfTwo(i)) {
                original.append(code[i - 1]);
            }
        }

        String binary = original.toString();

        int ascii = Integer.parseInt(binary, 2);

        char character = (char) ascii;

        System.out.println("Corrected Hamming Code: "
                           + new String(code));

        System.out.println("Original ASCII Bits: " + binary);

        System.out.println("ASCII Value: " + ascii);

        System.out.println("Original Character: " + character);

        out.println("Decoded Character: " + character);
    }

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(5000)) {

            System.out.println("Hamming Code Server Started...");
            System.out.println("Waiting for client on port 5000...");

            while (true) {

                try (
                    Socket socket = server.accept();

                    BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream())
                    );

                    PrintWriter out = new PrintWriter(
                        socket.getOutputStream(), true
                    )
                ) {

                    System.out.println("\nClient Connected: "
                        + socket.getInetAddress().getHostAddress());

                    String received = in.readLine();

                    if (received != null &&
                        (received.length() == 11 ||
                         received.length() == 12) &&
                        received.matches("[01]+")) {

                        processData(received, out);

                    } else {

                        System.out.println("Invalid Hamming Code!");
                        out.println("Invalid Hamming Code!");
                    }

                } catch (IOException e) {
                    System.out.println("Client error: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
