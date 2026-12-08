
import java.util.Scanner;

public class unipolarpolar {

    static Scanner sc = new Scanner(System.in);

    static void unipolarNRZ(String data) {
        System.out.println("\nUnipolar NRZ Encoding:");

        for (int i = 0; i < data.length(); i++) {
            if (data.charAt(i) == '1')
                System.out.print("V ");
            else
                System.out.print("0V ");
        }
        System.out.println();
    }

    static void polarNRZ(String data) {
        System.out.println("\nPolar NRZ Encoding:");

        for (int i = 0; i < data.length(); i++) {
            if (data.charAt(i) == '1')
                System.out.print("+V ");
            else
                System.out.print("-V ");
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
            System.out.println("\n--- NRZ Encoding Menu ---");
            System.out.println("1. Unipolar NRZ");
            System.out.println("2. Polar NRZ");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    unipolarNRZ(data);
                    break;

                case 2:
                    polarNRZ(data);
                    break;

                case 3:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 3);
    }
}
