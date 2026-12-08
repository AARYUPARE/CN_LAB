
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.net.URI;

public class dns {

    static HashMap<String, String> domainToIP = new HashMap<>();
    static HashMap<String, String> ipToDomain = new HashMap<>();

    // Add a DNS record in both HashMaps
    static void addRecord(String domain, String ip) {

        domain = domain.toLowerCase();

        // Remove old reverse mapping if domain already exists
        String oldIP = domainToIP.get(domain);

        if (oldIP != null) {
            ipToDomain.remove(oldIP);
        }

        // Maintain one-to-one mapping
        String oldDomain = ipToDomain.get(ip);

        if (oldDomain != null) {
            domainToIP.remove(oldDomain);
        }

        domainToIP.put(domain, ip);
        ipToDomain.put(ip, domain);

        System.out.println("DNS record added successfully!");
    }

    // Convert URL into domain name
    static String extractDomain(String url) {

        try {
            if (!url.contains("://")) {
                url = "http://" + url;
            }

            URI uri = new URI(url);

            if (uri.getHost() == null) {
                return null;
            }

            return uri.getHost().toLowerCase();

        } catch (Exception e) {
            return null;
        }
    }

    // Forward DNS lookup
    static void forwardLookup(String url) {

        String domain = extractDomain(url);

        if (domain == null) {
            System.out.println("Invalid URL or domain name!");
            return;
        }

        String ip = domainToIP.get(domain);

        if (ip != null) {
            System.out.println("Domain Name: " + domain);
            System.out.println("IP Address: " + ip);
        } else {
            System.out.println("DNS record not found!");
        }
    }

    // Reverse DNS lookup
    static void reverseLookup(String ip) {

        String domain = ipToDomain.get(ip);

        if (domain != null) {
            System.out.println("IP Address: " + ip);
            System.out.println("Domain Name: " + domain);
        } else {
            System.out.println("DNS record not found!");
        }
    }

    // Display all DNS records
    static void displayRecords() {

        System.out.println("\n--- DNS RECORDS ---");

        if (domainToIP.isEmpty()) {
            System.out.println("No records available.");
            return;
        }

        for (Map.Entry<String, String> entry :
                domainToIP.entrySet()) {

            System.out.println(entry.getKey()
                    + " --> " + entry.getValue());
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Initial DNS records
        addRecord("www.example.com", "93.184.216.34");
        addRecord("www.test.com", "192.168.1.10");
        addRecord("www.demo.com", "192.168.1.20");

        while (true) {

            System.out.println("\n===== DNS LOOKUP MENU =====");
            System.out.println("1. URL to IP Address");
            System.out.println("2. IP Address to URL");
            System.out.println("3. Add DNS Record");
            System.out.println("4. Display All DNS Records");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");
            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    System.out.print("Enter URL: ");
                    String url = sc.nextLine();

                    forwardLookup(url);
                    break;

                case "2":
                    System.out.print("Enter IP Address: ");
                    String ip = sc.nextLine();

                    reverseLookup(ip);
                    break;

                case "3":
                    System.out.print("Enter Domain Name: ");
                    String domain = extractDomain(sc.nextLine());

                    if (domain == null) {
                        System.out.println("Invalid domain name!");
                        break;
                    }

                    System.out.print("Enter IP Address: ");
                    String newIP = sc.nextLine();

                    addRecord(domain, newIP);
                    break;

                case "4":
                    displayRecords();
                    break;

                case "5":
                    System.out.println("Exiting DNS Lookup...");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}


// SAMPLE INPUT FOR TESTING:
//
// 1
// Enter URL: www.example.com
// Expected IP: 93.184.216.34
//
// 2
// Enter IP Address: 192.168.1.10
// Expected Domain: www.test.com
//
// 3
// Enter Domain Name: www.google.com
// Enter IP Address: 142.250.190.14
//
// 1
// Enter URL: https://www.google.com
// Expected IP: 142.250.190.14
//
// 5
// Exit
