
import java.io.*;
import java.net.*;

public class tcpcalculatorserver {

    static double calculateArithmetic(String operation, double a, double b) {
        switch (operation) {
            case "ADD":
                return a + b;

            case "SUB":
                return a - b;

            case "MUL":
                return a * b;

            case "DIV":
                if (b == 0)
                    throw new ArithmeticException("Division by zero is not allowed");
                return a / b;

            case "MOD":
                if (b == 0)
                    throw new ArithmeticException("Modulus by zero is not allowed");
                return a % b;

            case "POW":
                return Math.pow(a, b);

            default:
                throw new IllegalArgumentException("Invalid arithmetic operation");
        }
    }

    static double calculateTrigonometry(String operation, double angle) {
        double radians = Math.toRadians(angle);

        switch (operation) {
            case "SIN":
                return Math.sin(radians);

            case "COS":
                return Math.cos(radians);

            case "TAN":
                if (Math.abs(Math.cos(radians)) < 1e-10)
                    throw new ArithmeticException("Tangent is undefined for this angle");
                return Math.tan(radians);

            default:
                throw new IllegalArgumentException("Invalid trigonometric operation");
        }
    }

    static void handleClient(Socket socket) {
        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true)
        ) {
            System.out.println("\nClient connected: "
                    + socket.getInetAddress().getHostAddress());

            String request;

            while ((request = in.readLine()) != null) {

                String[] parts = request.split("\\|");
                String response;

                try {
                    if (parts[0].equals("ARITH")) {
                        String operation = parts[1];
                        double a = Double.parseDouble(parts[2]);
                        double b = Double.parseDouble(parts[3]);

                        double result = calculateArithmetic(operation, a, b);

                        response = String.format("Result: %.6f", result);
                    }

                    else if (parts[0].equals("TRIG")) {
                        String operation = parts[1];
                        double angle = Double.parseDouble(parts[2]);

                        double result = calculateTrigonometry(operation, angle);

                        response = String.format("Result: %.6f", result);
                    }

                    else if (parts[0].equals("EXIT")) {
                        out.println("Goodbye Client!");
                        System.out.println("Client disconnected.");
                        break;
                    }

                    else {
                        response = "Error: Invalid calculator type";
                    }

                } catch (IllegalArgumentException |
                         ArithmeticException |
                         IndexOutOfBoundsException e) {

                    response = "Error: " + e.getMessage();
                }

                System.out.println("Request: " + request);
                System.out.println(response);

                out.println(response);
            }

        } catch (IOException e) {
            System.out.println("Client connection error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(5000)) {

            System.out.println("TCP Calculator Server running on port 5000...");

            while (true) {
                Socket socket = server.accept();
                handleClient(socket);
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// No input required.
// Run TCPServer.java first to start the server.
