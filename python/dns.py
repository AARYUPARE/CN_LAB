
from urllib.parse import urlparse

# Two dictionaries for bidirectional DNS lookup
domain_to_ip = {}
ip_to_domain = {}


# Add DNS record in both dictionaries
def add_record(domain, ip):

    domain = domain.lower()

    # Remove old reverse mapping
    old_ip = domain_to_ip.get(domain)

    if old_ip:
        ip_to_domain.pop(old_ip, None)

    # Maintain one-to-one mapping
    old_domain = ip_to_domain.get(ip)

    if old_domain:
        domain_to_ip.pop(old_domain, None)

    domain_to_ip[domain] = ip
    ip_to_domain[ip] = domain

    print("DNS record added successfully!")


# Extract domain name from URL
def extract_domain(url):

    if "://" not in url:
        url = "http://" + url

    try:
        parsed = urlparse(url)

        if not parsed.hostname:
            return None

        return parsed.hostname.lower()

    except ValueError:
        return None


# Forward DNS lookup
def forward_lookup(url):

    domain = extract_domain(url)

    if domain is None:
        print("Invalid URL or domain name!")
        return

    ip = domain_to_ip.get(domain)

    if ip:
        print("Domain Name:", domain)
        print("IP Address:", ip)
    else:
        print("DNS record not found!")


# Reverse DNS lookup
def reverse_lookup(ip):

    domain = ip_to_domain.get(ip)

    if domain:
        print("IP Address:", ip)
        print("Domain Name:", domain)
    else:
        print("DNS record not found!")


# Display all DNS records
def display_records():

    print("\n--- DNS RECORDS ---")

    if not domain_to_ip:
        print("No records available.")
        return

    for domain, ip in domain_to_ip.items():
        print(domain, "-->", ip)


def main():

    # Initial DNS records
    add_record("www.example.com", "93.184.216.34")
    add_record("www.test.com", "192.168.1.10")
    add_record("www.demo.com", "192.168.1.20")

    while True:

        print("\n===== DNS LOOKUP MENU =====")
        print("1. URL to IP Address")
        print("2. IP Address to URL")
        print("3. Add DNS Record")
        print("4. Display All DNS Records")
        print("5. Exit")

        choice = input("Enter your choice: ")

        if choice == "1":

            url = input("Enter URL: ")
            forward_lookup(url)

        elif choice == "2":

            ip = input("Enter IP Address: ")
            reverse_lookup(ip)

        elif choice == "3":

            domain_input = input("Enter Domain Name: ")
            domain = extract_domain(domain_input)

            if domain is None:
                print("Invalid domain name!")
                continue

            ip = input("Enter IP Address: ")
            add_record(domain, ip)

        elif choice == "4":

            display_records()

        elif choice == "5":

            print("Exiting DNS Lookup...")
            break

        else:

            print("Invalid choice!")


if __name__ == "__main__":
    main()


# SAMPLE INPUT FOR TESTING:
#
# 1
# Enter URL: www.example.com
# Expected IP: 93.184.216.34
#
# 2
# Enter IP Address: 192.168.1.10
# Expected Domain: www.test.com
#
# 3
# Enter Domain Name: www.google.com
# Enter IP Address: 142.250.190.14
#
# 1
# Enter URL: https://www.google.com
# Expected IP: 142.250.190.14
#
# 5
# Exit
