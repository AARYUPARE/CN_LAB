
import java.util.Scanner;

public class manchester {

    static Scanner sc = new Scanner(System.in);

    static void printWave(String data, boolean differential) {

        int rows = 5;
        int cols = data.length() * 6 + 1;

        char[][] arr = new char[rows][cols];

        // Fill array with spaces
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                arr[i][j] = ' ';
            }
        }

        int level = -1;

        for (int i = 0; i < data.length(); i++) {

            int start = i * 6;

            if (differential) {

                if (data.charAt(i) == '0')
                    level = -level;

                // Beginning transition
                if (i > 0 || level == 1) {
                    arr[2][start] = '|';
                }

                // First half
                if (level == 1) {
                    arr[0][start + 1] = '_';
                    arr[0][start + 2] = '_';
                } else {
                    arr[4][start + 1] = '_';
                    arr[4][start + 2] = '_';
                }

                level = -level;

                arr[2][start + 3] = '|';

                // Second half
                if (level == 1) {
                    arr[0][start + 4] = '_';
                } else {
                    arr[4][start + 4] = '_';
                }

            } else {

                // Manchester: 0 = Low to High
                //              1 = High to Low

                if (data.charAt(i) == '0') {

                    arr[4][start + 1] = '_';
                    arr[4][start + 2] = '_';

                    arr[2][start + 3] = '|';

                    arr[0][start + 4] = '_';

                } else {

                    arr[0][start + 1] = '_';
                    arr[0][start + 2] = '_';

                    arr[2][start + 3] = '|';

                    arr[4][start + 4] = '_';
                }
            }
        }

        System.out.println("\nEncoded Waveform:");

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                System.out.print(arr[i][j]);
            }
            System.out.println();
        }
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
            System.out.println("\n--- Encoding Menu ---");
            System.out.println("1. Manchester Encoding");
            System.out.println("2. Differential Manchester Encoding");
            System.out.println("3. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    printWave(data, false);
                    break;

                case 2:
                    printWave(data, true);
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
