import java.util.Scanner;
import java.time.LocalDate;

public class GymFlow {
    static Scanner input = new Scanner(System.in);
    static int[] ids = new int[100];
    static String[] names = new String[100];
    static String[] phones = new String[100];
    static int[] plans = new int[100];
    static LocalDate[] expiryDates = new LocalDate[100];
    static int[][] sessions = new int[100][3];
    static String[] services = {"Spa", "Jacuzzi", "InBody"};
    static int count = 0;
    static int nextId = 1;

    public static void main(String[] args) {
        System.out.println("==============================");
        System.out.println("          GYMFLOW");
        System.out.println("==============================");
        System.out.println("Records last for this session only.\n");
        String adminPassword = "admin123";
        String receptionPassword = "reception123";
        int role = login(adminPassword, receptionPassword);
        if (role == 0) return;

        int choice;
        do {
            System.out.println("\n---------- MAIN MENU ----------");
            System.out.println("1. Add member");
            System.out.println("2. Search member");
            System.out.println("3. Renew membership");
            System.out.println("4. Check-in or use service");
            if (role == 1) {
                System.out.println("5. Expiring memberships");
                System.out.println("6. Delete member");
            }
            System.out.println("0. Exit");
            choice = readNumber("Choice: ", 0, 6);
            switch (choice) {
                case 1: addMember(); break;
                case 2: searchMember(); break;
                case 3: renewMember(); break;
                case 4: useService(); break;
                case 5:
                    if (role == 1) report();
                    else System.out.println("Access denied.");
                    break;
                case 6:
                    if (role == 1) deleteMember();
                    else System.out.println("Access denied.");
                    break;
            }
        } while (choice != 0);
    }

    static int login(String adminPassword, String receptionPassword) {
        int tries = 0;
        long lockedUntil = 0;
        while (true) {
            if (System.currentTimeMillis() < lockedUntil) {
                System.out.println("Login locked for five minutes. Press Enter to check again.");
                input.nextLine();
                continue;
            }
            String username = readText("Username (admin or receptionist): ");
            String password = readText("Password: ");
            if (username.equals("admin") && password.equals(adminPassword)) return 1;
            if (username.equals("receptionist") && password.equals(receptionPassword)) return 2;
            System.out.println("Invalid username or password.");
            tries++;
            if (tries == 3) {
                lockedUntil = System.currentTimeMillis() + 5 * 60 * 1000;
                tries = 0;
            }
        }
    }

    static String readText(String prompt) {
        String text;
        do {
            System.out.print(prompt);
            text = input.nextLine().trim();
            if (text.isEmpty()) System.out.println("Please enter a value.");
        } while (text.isEmpty());
        return text;
    }

    static int readNumber(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextInt()) {
                int number = input.nextInt();
                input.nextLine();
                if (number >= min && number <= max) return number;
            } else input.nextLine();
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    static String readPhone() {
        while (true) {
            String phone = readText("Phone (11 digits): ");
            boolean valid = phone.length() == 11;
            for (int i = 0; i < phone.length(); i++) {
                if (phone.charAt(i) < '0' || phone.charAt(i) > '9') valid = false;
            }
            if (valid) return phone;
            System.out.println("Enter exactly 11 digits.");
        }
    }

    static int findMember(int id, int index) {
        if (index == count) return -1;
        if (ids[index] == id) return index;
        return findMember(id, index + 1);
    }

    static int selectMember() {
        int id = readNumber("Member ID: ", 1, 2147483647);
        int index = findMember(id, 0);
        if (index == -1) System.out.println("Member not found.");
        return index;
    }

    static long daysLeft(int index) {
        LocalDate today = LocalDate.now();
        LocalDate expiry = expiryDates[index];
        return (expiry.getYear() - today.getYear()) * 365
                + expiry.getDayOfYear() - today.getDayOfYear();
    }

    static void setMembership(int index) {
        System.out.println("\nMembership plans");
        System.out.println("1. 3 months");
        System.out.println("2. 6 months");
        System.out.println("3. 12 months");
        plans[index] = readNumber("Choose a plan: ", 1, 3);
        int months = 3;
        switch (plans[index]) {
            case 2: months = 6; break;
            case 3: months = 12; break;
        }
        LocalDate startDate = LocalDate.now();
        if (expiryDates[index] != null && expiryDates[index].isAfter(startDate)) {
            startDate = expiryDates[index];
        }
        expiryDates[index] = startDate.plusMonths(months);
        System.out.println("\nEnter included sessions:");
        for (int i = 0; i < services.length; i++) {
            sessions[index][i] += readNumber(services[i] + " sessions: ", 0, 10000);
        }
    }

    static void addMember() {
        if (count == ids.length) {
            System.out.println("Member list is full.");
            return;
        }
        System.out.println("\n---------- ADD MEMBER ----------");
        String name = readText("Name: ");
        String phone = readPhone();
        names[count] = name;
        phones[count] = phone;
        expiryDates[count] = null;
        for (int i = 0; i < services.length; i++) sessions[count][i] = 0;
        setMembership(count);
        ids[count] = nextId++;
        System.out.println("Member added. ID: " + ids[count]);
        count++;
    }

    static void searchMember() {
        System.out.println("\n-------- SEARCH MEMBER --------");
        int index = selectMember();
        if (index == -1) return;
        System.out.println("\nMember details");
        System.out.println("ID: " + ids[index]);
        System.out.println("Name: " + names[index]);
        System.out.println("Phone: " + phones[index]);
        System.out.println("Plan: " + plans[index]);
        System.out.println("Expiry date: " + expiryDates[index]);
        System.out.println("Days remaining: " + daysLeft(index));
        for (int i = 0; i < services.length; i++) {
            System.out.println(services[i] + ": " + sessions[index][i]);
        }
    }

    static void renewMember() {
        System.out.println("\n------ RENEW MEMBERSHIP ------");
        int index = selectMember();
        if (index == -1) return;
        setMembership(index);
        System.out.println("Membership renewed.");
    }

    static void useService() {
        System.out.println("\n------ CHECK-IN / SERVICE -----");
        int index = selectMember();
        if (index == -1) return;
        if (!LocalDate.now().isBefore(expiryDates[index])) {
            System.out.println("Membership is expired.");
            return;
        }
        System.out.println("\n0. Gym check-in");
        System.out.println("1. Spa");
        System.out.println("2. Jacuzzi");
        System.out.println("3. InBody");
        int service = readNumber("Choice: ", 0, 3);
        if (service == 0) {
            System.out.println("Check-in successful.");
        } else if (sessions[index][service - 1] > 0) {
            sessions[index][service - 1]--;
            System.out.println("Service used. Sessions left: " + sessions[index][service - 1]);
        } else {
            System.out.println("No sessions left.");
        }
    }

    static void report() {
        System.out.println("\n------ EXPIRING MEMBERSHIPS -----");
        int limit = readNumber("Expiring within how many days (1-60): ", 1, 60);
        boolean found = false;
        for (int i = 0; i < count; i++) {
            if (daysLeft(i) >= 0 && daysLeft(i) <= limit) {
                System.out.println(ids[i] + " | " + names[i] + " | " + daysLeft(i) + " days left");
                found = true;
            }
        }
        if (!found) System.out.println("No memberships found.");
    }

    static void deleteMember() {
        System.out.println("\n-------- DELETE MEMBER --------");
        int index = selectMember();
        if (index == -1) return;
        String answer;
        do {
            answer = readText("Delete this member? (y/n): ").toLowerCase();
        } while (!answer.equals("y") && !answer.equals("n"));
        if (answer.equals("n")) return;
        for (int i = index; i < count - 1; i++) {
            ids[i] = ids[i + 1];
            names[i] = names[i + 1];
            phones[i] = phones[i + 1];
            plans[i] = plans[i + 1];
            expiryDates[i] = expiryDates[i + 1];
            for (int j = 0; j < services.length; j++) sessions[i][j] = sessions[i + 1][j];
        }
        count--;
        System.out.println("Member deleted.");
    }
}
