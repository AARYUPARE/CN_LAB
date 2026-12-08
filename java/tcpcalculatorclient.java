
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class tcpcalculatorclient {

    static void sendRequest(PrintWriter out, BufferedReader in,
                            String request) throws IOException {

        out.println(request);
        System.out.println("Server: " + in.readLine());
    }

    static void arithmeticMenu(Scanner sc, PrintWriter out,
                               BufferedReader in) throws IOException {

        while (true) {
            System.out.println("\n--- ARITHMETIC CALCULATOR ---");
            System.out.println("1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");
            System.out.println("5. Modulus");
            System.out.println("6. Power");
            System.out.println("7. Back to Main Menu");

            System.out.print("Enter your choice: ");
            String choice = sc.nextLine();

            String[] operations = {
                "", "ADD", "SUB", "MUL", "DIV", "MOD", "POW"
            };

            if (choice.equals("7"))
                break;

            try {
                int option = Integer.parseInt(choice);

                if (option < 1 || option > 6) {
                    System.out.println("Invalid choice!");
                    continue;
                }

                System.out.print("Enter first number: ");
                double a = Double.parseDouble(sc.nextLine());

                System.out.print("Enter second number: ");
                double b = Double.parseDouble(sc.nextLine());

                String request = "ARITH|" + operations[option]
                        + "|" + a + "|" + b;

                sendRequest(out, in, request);

            } catch (NumberFormatException e) {
                System.out.println("Please enter valid numbers and choices.");
            }
        }
    }

    static void trigonometryMenu(Scanner sc, PrintWriter out,
                                 BufferedReader in) throws IOException {

        while (true) {
            System.out.println("\n--- TRIGONOMETRY CALCULATOR ---");
            System.out.println("1. Sine");
            System.out.println("2. Cosine");
            System.out.println("3. Tangent");
            System.out.println("4. Back to Main Menu");

            System.out.print("Enter your choice: ");
            String choice = sc.nextLine();

            String[] operations = {"", "SIN", "COS", "TAN"};

            if (choice.equals("4"))
                break;

            try {
                int option = Integer.parseInt(choice);

                if (option < 1 || option > 3) {
                    System.out.println("Invalid choice!");
                    continue;
                }

                System.out.print("Enter angle in degrees: ");
                double angle = Double.parseDouble(sc.nextLine());

                String request = "TRIG|" + operations[option]
                        + "|" + angle;

                sendRequest(out, in, request);

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {

        try (
            Scanner sc = new Scanner(System.in);
            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true)
        ) {
            System.out.println("Connected to Calculator Server!");

            while (true) {
                System.out.println("\n===== MAIN MENU =====");
                System.out.println("1. Arithmetic Calculator");
                System.out.println("2. Trigonometry Calculator");
                System.out.println("3. Exit");

                System.out.print("Enter your choice: ");
                String choice = sc.nextLine();

                switch (choice) {
                    case "1":
                        arithmeticMenu(sc, out, in);
                        break;

                    case "2":
                        trigonometryMenu(sc, out, in);
                        break;

                    case "3":
                        out.println("EXIT");
                        System.out.println("Server: " + in.readLine());
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// Main Menu: 1
// Arithmetic Menu: 1
// First number: 10
// Second number: 5
// Expected result: 15.000000
//
// Main Menu: 1
// Arithmetic Menu: 4
// First number: 20
// Second number: 4
// Expected result: 5.000000
//
// Main Menu: 2
// Trigonometry Menu: 1
// Angle: 30
// Expected result: 0.500000
//
// Main Menu: 2
// Trigonometry Menu: 3
// Angle: 45
// Expected result: 1.000000
//
// Main Menu: 3
// Exit
