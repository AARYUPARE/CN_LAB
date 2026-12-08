
import java.util.Scanner;

public class nrz {

    static Scanner sc = new Scanner(System.in);

    static void nrzL(String data) {
        System.out.println("\nNRZ-L Encoding:");

        for (int i = 0; i < data.length(); i++) {
            if (data.charAt(i) == '1')
                System.out.print("+V ");
            else
                System.out.print("-V ");
        }
        System.out.println();
    }

    static void nrzI(String data) {
        System.out.println("\nNRZ-I Encoding:");

        int level = -1;

        for (int i = 0; i < data.length(); i++) {

            if (data.charAt(i) == '1')
                level = -level;

            if (level == 1)
                System.out.print("+V ");
            else
                System.out.print("-V ");
        }
        System.out.println();
    }

    static void bipolarAMI(String data) {
        System.out.println("\nBipolar AMI Encoding:");

        int level = -1;

        for (int i = 0; i < data.length(); i++) {

            if (data.charAt(i) == '0') {
                System.out.print("0V ");
            } else {
                level = -level;

                if (level == 1)
                    System.out.print("+V ");
                else
                    System.out.print("-V ");
            }
        }
        System.out.println();
    }

    public static void main(String[] args) {

        System.out.print("Enter binary data: ");
        String data = sc.next();

        if (!data.matches("[01]+")) {
            System.out.println("Invalid binary input!");
            return;
        }

        int choice;

        do {
            System.out.println("\n--- NRZ Variants Menu ---");
            System.out.println("1. NRZ-L");
            System.out.println("2. NRZ-I");
            System.out.println("3. Bipolar AMI");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    nrzL(data);
                    break;

                case 2:
                    nrzI(data);
                    break;

                case 3:
                    bipolarAMI(data);
                    break;

                case 4:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);
    }
}
