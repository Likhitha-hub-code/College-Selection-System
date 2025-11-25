import java.util.*;

/**
 * CollegeApp.java
 * Full OOP implementation:
 * - Registration & Authentication
 * - Payment system with interfaces and polymorphism
 * - College selection using abstract class & concrete subclasses
 *
 * Compile:
 *    javac CollegeApp.java
 * Run:
 *    java CollegeApp
 *
 * (Program stores a single registered user in memory for simplicity.)
 */

interface PaymentMethod {
    boolean payByUPI(String upiId, double amount);
    boolean payByAccount(long accountNo, double amount);
    boolean payByMobile(long mobile, double amount);
    String getBankName();
}

abstract class Bank implements PaymentMethod {
    protected String bankName;
    protected double balance; // simulated balance for the bank operations

    public Bank(String bankName, double initialBalance) {
        this.bankName = bankName;
        this.balance = initialBalance;
    }

    public String getBankName() {
        return bankName;
    }

    protected boolean charge(double amount) {
        if (amount <= 0) return false;
        if (balance >= amount) {
            balance -= amount;
            return true;
        } else {
            return false;
        }
    }
}

class SBI extends Bank {
    public SBI(double initialBalance) { super("SBI", initialBalance); }

    public boolean payByUPI(String upiId, double amount) {
        // Basic validation mock
        if (upiId == null || !upiId.contains("@")) return false;
        return charge(amount);
    }
    public boolean payByAccount(long accountNo, double amount) {
        if (String.valueOf(accountNo).length() < 6) return false;
        return charge(amount);
    }
    public boolean payByMobile(long mobile, double amount) {
        String s = String.valueOf(mobile);
        if (s.length() != 10) return false;
        return charge(amount);
    }
}

class UnionBank extends Bank {
    public UnionBank(double initialBalance) { super("Union Bank", initialBalance); }

    public boolean payByUPI(String upiId, double amount) {
        if (upiId == null || upiId.isBlank()) return false;
        return charge(amount);
    }
    public boolean payByAccount(long accountNo, double amount) {
        if (String.valueOf(accountNo).length() < 6) return false;
        return charge(amount);
    }
    public boolean payByMobile(long mobile, double amount) {
        String s = String.valueOf(mobile);
        if (s.length() != 10) return false;
        return charge(amount);
    }
}

/* ---------------- Registration & Auth ---------------- */

class User {
    private String name;
    private int age;
    private String branch;
    private long mobile;
    private String username;
    private int pin; // 4-digit

    public User(String name, int age, String branch, long mobile, String username, int pin) {
        this.name = name;
        this.age = age;
        this.branch = branch;
        this.mobile = mobile;
        this.username = username;
        this.pin = pin;
    }

    // Getters only (encapsulation)
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getBranch() { return branch; }
    public long getMobile() { return mobile; }
    public String getUsername() { return username; }
    public int getPin() { return pin; }

    public void displaySummary() {
        System.out.println("----- User Details -----");
        System.out.println("Name : " + name);
        System.out.println("Age  : " + age);
        System.out.println("Branch : " + branch);
        System.out.println("Mobile : " + mobile);
        System.out.println("Username : " + username);
    }
}

class AuthService {
    private User registeredUser = null;
    private final Scanner sc;

    public AuthService(Scanner sc) {
        this.sc = sc;
    }

    public void register() {
        System.out.println("\n--- Registration ---");
        System.out.print("Name: "); String name = sc.next();
        System.out.print("Age: "); int age = readInt(sc);
        System.out.print("Branch: "); String branch = sc.next();

        long mobile = 0;
        while (true) {
            System.out.print("Mobile (10 digits starting 6/7/8/9): ");
            mobile = readLong(sc);
            String ms = String.valueOf(mobile);
            if (ms.length() == 10 && ms.charAt(0) >= '6' && ms.charAt(0) <= '9') break;
            System.out.println("Invalid mobile. Try again.");
        }

        String username;
        while (true) {
            System.out.print("Username (10 chars): ");
            username = sc.next();
            if (username.length() == 10) break;
            System.out.println("Username must be exactly 10 characters.");
        }

        int pin;
        while (true) {
            System.out.print("4-digit PIN: ");
            pin = readInt(sc);
            if (String.valueOf(pin).length() == 4) break;
            System.out.println("PIN must be 4 digits.");
        }

        registeredUser = new User(name, age, branch, mobile, username, pin);
        System.out.println("Registration successful.");
    }

    public boolean login() {
        if (registeredUser == null) {
            System.out.println("No registered user. Please register first.");
            return false;
        }

        System.out.println("\n--- Login ---");
        int attempts = 0;
        while (attempts < 3) {
            System.out.print("Username: "); String username = sc.next();
            System.out.print("PIN: "); int pin = readInt(sc);

            if (registeredUser.getUsername().equals(username) && registeredUser.getPin() == pin) {
                System.out.println("Login successful.");
                return true;
            } else {
                attempts++;
                System.out.println("Invalid credentials. Attempts left: " + (3 - attempts));
            }
        }
        System.out.println("Too many failed attempts. Exiting.");
        return false;
    }

    public User getRegisteredUser() {
        return registeredUser;
    }

    private static int readInt(Scanner s) {
        while (!s.hasNextInt()) {
            s.next();
            System.out.print("Enter a valid integer: ");
        }
        return s.nextInt();
    }
    private static long readLong(Scanner s) {
        while (!s.hasNextLong()) {
            s.next();
            System.out.print("Enter a valid number: ");
        }
        return s.nextLong();
    }
}

/* ---------------- College Abstraction & Implementations ---------------- */

abstract class College {
    protected String name;
    protected int facultyExperience;    // years
    protected float placementPercent;
    protected float passPercent;
    protected Map<String, String> branchRankMap = new LinkedHashMap<>(); // branch -> rank requirement

    public College(String name, int facultyExp, float placement, float pass) {
        this.name = name;
        this.facultyExperience = facultyExp;
        this.placementPercent = placement;
        this.passPercent = pass;
        initBranches();
    }

    // child classes fill branchRankMap
    protected abstract void initBranches();

    public boolean matches(int facultyExp, float placement, float pass) {
        final float EPS = 0.001f;
        return facultyExperience == facultyExp &&
               Math.abs(placementPercent - placement) < EPS &&
               Math.abs(passPercent - pass) < EPS;
    }

    public void displayBasicInfo() {
        System.out.println("\n--- College: " + name + " ---");
        System.out.println("Faculty Experience: " + facultyExperience + " years");
        System.out.println("Placement %: " + placementPercent);
        System.out.println("Pass %: " + passPercent);
    }

    public void displayBranches() {
        System.out.println("Available Branches and Rank Requirements:");
        branchRankMap.forEach((b, r) -> System.out.println(" - " + b + " : " + r));
    }

    public void displayCoCurricular() {
        System.out.println("Sports: Cricket, Volleyball, Badminton, Kabaddi, Chess");
        System.out.println("NCC: Available (Battalion training and practice sessions)");
    }

    public String getName() { return name; }
}

class College1 extends College {
    public College1() { super("College1", 5, 85f, 90f); }
    protected void initBranches() {
        branchRankMap.put("CSE", "Below 2000");
        branchRankMap.put("IT", "Below 4000");
        branchRankMap.put("ECE", "Below 6000");
        branchRankMap.put("EEE", "Below 9000");
        branchRankMap.put("MechE", "Below 10000");
    }
}

class College2 extends College {
    public College2() { super("College2", 4, 80f, 80f); }
    protected void initBranches() {
        branchRankMap.put("CSE", "Below 2000");
        branchRankMap.put("IT", "Below 4000");
        branchRankMap.put("ECE", "Below 6000");
        branchRankMap.put("EEE", "Below 9000");
    }
}

class College3 extends College {
    public College3() { super("College3", 3, 75f, 75f); }
    protected void initBranches() {
        branchRankMap.put("CSE", "Below 2000");
        branchRankMap.put("ECE", "Below 4000");
        branchRankMap.put("EEE", "Below 6000");
        branchRankMap.put("MechE", "Below 9000");
    }
}

class College4 extends College {
    public College4() { super("College4", 3, 70f, 70f); }
    protected void initBranches() {
        branchRankMap.put("CSE", "Below 20000");
        branchRankMap.put("IT", "Below 40000");
        branchRankMap.put("ECE", "Below 70000");
    }
}

/* ---------------- College Selection Service ---------------- */

class CollegeSelector {
    private List<College> colleges = new ArrayList<>();

    public CollegeSelector() {
        colleges.add(new College1());
        colleges.add(new College2());
        colleges.add(new College3());
        colleges.add(new College4());
    }

    // returns matched college or fallback (closest match could be extended)
    public College selectCollege(int facultyExp, float placement, float pass) {
        for (College c : colleges) {
            if (c.matches(facultyExp, placement, pass)) return c;
        }
        return colleges.get(colleges.size() - 1); // fallback to last college
    }
}

/* ---------------- Main Application ---------------- */

public class CollegeApp {
    private static final Scanner sc = new Scanner(System.in);
    private static final double REGISTRATION_FEE = 100.0;

    public static void main(String[] args) {
        AuthService auth = new AuthService(sc);
        CollegeSelector selector = new CollegeSelector();

        System.out.println("===== Welcome to College Selection System (OOP version) =====");

        while (true) {
            System.out.println("\nMain Menu:");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            int choice = readInt(sc);

            switch (choice) {
                case 1:
                    auth.register();
                    break;
                case 2:
                    if (!auth.login()) {
                        // too many attempts or login failed
                        System.exit(0);
                    }
                    // upon login
                    User user = auth.getRegisteredUser();
                    user.displaySummary();
                    System.out.println("\nYou must pay a registration fee to see college details.");

                    // let user pick bank
                    PaymentMethod bank = chooseBank(sc);
                    if (bank == null) {
                        System.out.println("No bank chosen. Returning to main menu.");
                        break;
                    }

                    boolean paid = paymentFlow(sc, bank, REGISTRATION_FEE);
                    if (!paid) {
                        System.out.println("Payment failed. Returning to main menu.");
                        break;
                    }
                    System.out.println("Payment successful. Proceeding to college selection.");

                    // get criteria
                    System.out.print("\nEnter Faculty Experience (years): ");
                    int fexp = readInt(sc);
                    System.out.print("Enter Placement Percentage: ");
                    float ppercent = readFloat(sc);
                    System.out.print("Enter Student Pass Percentage: ");
                    float spass = readFloat(sc);

                    College matched = selector.selectCollege(fexp, ppercent, spass);
                    matched.displayBasicInfo();
                    matched.displayBranches();
                    matched.displayCoCurricular();

                    System.out.println("\nThank you for using the system. Returning to main menu.");
                    break;
                case 3:
                    System.out.println("Goodbye!");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static PaymentMethod chooseBank(Scanner sc) {
        System.out.println("\nChoose Bank:");
        System.out.println("1. SBI");
        System.out.println("2. Union Bank");
        System.out.print("Choice: ");
        int b = readInt(sc);
        switch (b) {
            case 1: return new SBI(5000.0); // initial balance
            case 2: return new UnionBank(5000.0);
            default: System.out.println("Invalid bank."); return null;
        }
    }

    private static boolean paymentFlow(Scanner sc, PaymentMethod bank, double amount) {
        System.out.println("\nPayment methods:");
        System.out.println("1. UPI");
        System.out.println("2. Account Number");
        System.out.println("3. Mobile Number");
        System.out.print("Choose: ");
        int m = readInt(sc);

        boolean result = false;
        switch (m) {
            case 1:
                System.out.print("Enter UPI id (example: abc@bank): ");
                String upi = sc.next();
                result = bank.payByUPI(upi, amount);
                break;
            case 2:
                System.out.print("Enter Account Number: ");
                long acc = readLong(sc);
                result = bank.payByAccount(acc, amount);
                break;
            case 3:
                System.out.print("Enter Mobile Number: ");
                long mob = readLong(sc);
                result = bank.payByMobile(mob, amount);
                break;
            default:
                System.out.println("Invalid method.");
        }

        if (!result) {
            System.out.println("Transaction failed or insufficient balance.");
        } else {
            System.out.println("Transaction successful via " + bank.getBankName());
        }
        return result;
    }

    // Safe input helpers
    private static int readInt(Scanner s) {
        while (!s.hasNextInt()) {
            s.next();
            System.out.print("Enter a valid integer: ");
        }
        return s.nextInt();
    }

    private static long readLong(Scanner s) {
        while (!s.hasNextLong()) {
            s.next();
            System.out.print("Enter a valid number: ");
        }
        return s.nextLong();
    }

    private static float readFloat(Scanner s) {
        while (!s.hasNextFloat()) {
            s.next();
            System.out.print("Enter a valid float: ");
        }
        return s.nextFloat();
    }
}
