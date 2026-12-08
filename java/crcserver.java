
import java.net.*;
import java.io.*;

public class crcserver {

    static String divide(String data, String divisor) {

        char[] bits = data.toCharArray();

        int n = bits.length;
        int m = divisor.length();

        for (int i = 0; i <= n - m; i++) {

            if (bits[i] == '1') {

                for (int j = 0; j < m; j++) {

                    bits[i + j] =
                        (bits[i + j] == divisor.charAt(j))
                        ? '0' : '1';
                }
            }
        }

        return new String(bits, n - m + 1, m - 1);
    }

    static boolean isBinary(String data) {
        return data != null && data.matches("[01]+");
    }

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(5000)) {

            System.out.println("CRC Server Started...");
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

                    String message = in.readLine();

                    if (message == null) {
                        continue;
                    }

                    String[] parts = message.split("\\|", -1);

                    if (parts.length != 2) {
                        out.println("Invalid message format!");
                        continue;
                    }

                    String received = parts[0];
                    String divisor = parts[1];

                    System.out.println("Received Frame: " + received);
                    System.out.println("Divisor: " + divisor);

                    if (!isBinary(received) ||
                        !isBinary(divisor) ||
                        divisor.length() < 2 ||
                        divisor.charAt(0) != '1' ||
                        received.length() < divisor.length()) {

                        System.out.println("Invalid CRC Data!");
                        out.println("Invalid CRC Data!");
                        continue;
                    }

                    // Perform CRC checking
                    String remainder = divide(received, divisor);

                    System.out.println("Remainder: " + remainder);

                    if (remainder.matches("0+")) {

                        System.out.println("No Error Detected!");
                        System.out.println("Data Received Successfully!");

                        String original = received.substring(
                            0, received.length() - divisor.length() + 1
                        );

                        System.out.println("Original Data: " + original);

                        out.println("No Error Detected! Data is Valid.");

                    } else {

                        System.out.println("Error Detected!");
                        out.println("Error Detected! CRC Check Failed.");
                    }

                } catch (IOException e) {

                    System.out.println("Client Error: " + e.getMessage());
                }
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }
}
