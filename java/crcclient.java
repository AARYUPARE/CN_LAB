
import java.net.*;
import java.io.*;
import java.util.Scanner;

public class crcclient {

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

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter binary data: ");
        String data = sc.next();

        System.out.print("Enter divisor: ");
        String divisor = sc.next();

        if (!data.matches("[01]+") ||
            !divisor.matches("[01]+") ||
            divisor.length() < 2 ||
            divisor.charAt(0) != '1') {

            System.out.println("Invalid binary data or divisor!");
            sc.close();
            return;
        }

        int r = divisor.length() - 1;

        // Append zeros
        String appended = data + "0".repeat(r);

        System.out.println("\nData: " + data);
        System.out.println("Divisor: " + divisor);
        System.out.println("Data after appending zeros: " + appended);

        // Calculate CRC remainder
        String remainder = divide(appended, divisor);

        System.out.println("CRC Remainder: " + remainder);

        // Generate transmitted frame
        String frame = data + remainder;

        System.out.println("Transmitted Frame: " + frame);

        // Error introduction
        System.out.print(
            "\nEnter error position (0 for no error, 1 to "
            + frame.length() + " to introduce error): "
        );

        int position = sc.nextInt();

        if (position < 0 || position > frame.length()) {

            System.out.println("Invalid error position!");
            sc.close();
            return;
        }

        char[] transmitted = frame.toCharArray();

        if (position != 0) {

            int index = position - 1;

            transmitted[index] =
                (transmitted[index] == '1') ? '0' : '1';

            System.out.println("Error Introduced!");
        }

        String sendData = new String(transmitted);

        System.out.println("Final Transmitted Frame: " + sendData);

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

            // Send frame and divisor
            out.println(sendData + "|" + divisor);

            System.out.println("\nData sent to server!");

            // Receive server response
            String response = in.readLine();

            System.out.println("Server Response: " + response);

        } catch (Exception e) {

            System.out.println("Connection Error: " + e.getMessage());
        }
        finally
        {
            sc.close();
        }
    }
}
