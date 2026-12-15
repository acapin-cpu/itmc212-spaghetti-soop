package university.app;

import university.interfaces.Clearable;
import university.interfaces.Enrollable;
import university.interfaces.FixedGrantEligible;
import university.interfaces.PercentageDiscountEligible;
import university.interfaces.StipendRecipient;
import university.model.ExternalAuditor;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.RegularUndergrad;
import university.model.TeachingAssistant;
import university.model.UniversityEntity;
import university.service.UniversityService;

import java.util.Scanner;

public class UniversityLegacySystem {

    private final Scanner scanner = new Scanner(System.in);
    private final UniversityService service = new UniversityService();

    public static void main(String[] args) {
        new UniversityLegacySystem().run();
    }

    private void run() {
        seedDefaultRecords();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> service.listRecords();
                    case "2" -> registerPerson();
                    case "3" -> enrollOrDrop();
                    case "4" -> assessAndAdjust();
                    case "5" -> processPayment();
                    case "6" -> viewRecord();
                    case "7" -> updateSpecialAttribute();
                    case "0" -> {
                        running = false;
                        System.out.println("Shutting down University Enrollment & Billing System...");
                    }
                    default -> System.out.println("[ERROR] Invalid menu option.");
                }
            } catch (RuntimeException ex) {
                System.out.println("[ERROR] " + ex.getMessage());
            }
        }

        scanner.close();
    }

    private void seedDefaultRecords() {
        RegularUndergrad undergrad = new RegularUndergrad("2026-1001", "Maria Santos", "BS Information Technology");
        undergrad.enrollCourse("ITMC212", 3);
        undergrad.assess();

        GraduateStudent grad = new GraduateStudent("2026-2001", "Carlos Reyes", "Object-Oriented Software Metrics");
        grad.enrollCourse("CS501", 3);
        grad.assess();

        InternationalExchangeStudent exchange = new InternationalExchangeStudent(
                "2026-3001", "Hana Takahashi", "Kyoto University", "ACTIVE");
        exchange.enrollCourse("ITMC212", 3);
        exchange.assess();

        TeachingAssistant ta = new TeachingAssistant("2026-4001", "Paolo Mendoza", "ITMC212");
        ExternalAuditor auditor = new ExternalAuditor("2026-5001", "Elena Cruz", "Naga City ICT Council");

        service.seedRecord(undergrad);
        service.seedRecord(grad);
        service.seedRecord(exchange);
        service.seedRecord(ta);
        service.seedRecord(auditor);
    }

    private void printMenu() {
        System.out.println("\n=======================================================");
        System.out.println("       UNIVERSITY ENROLLMENT & BILLING SYSTEM");
        System.out.println("=======================================================");
        System.out.println("1. List All Registered Records");
        System.out.println("2. Register New Person");
        System.out.println("3. Enroll / Drop Course");
        System.out.println("4. Assess Tuition / Billing & Apply Grant");
        System.out.println("5. Process Payment");
        System.out.println("6. View Official Record & Check Clearance");
        System.out.println("7. Special Administrative Update");
        System.out.println("0. Exit System");
        System.out.print("Select option: ");
    }

    private void registerPerson() {
        System.out.print("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
        String type = scanner.nextLine().trim();

        System.out.print("Enter ID: ");
        String id = scanner.nextLine();

        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine();

        UniversityEntity entity;

        switch (type) {
            case "1" -> {
                System.out.print("Enter Degree Program: ");
                entity = new RegularUndergrad(id, name, scanner.nextLine());
            }
            case "2" -> {
                System.out.print("Enter Thesis Topic: ");
                entity = new GraduateStudent(id, name, scanner.nextLine());
            }
            case "3" -> {
                System.out.print("Enter Home University: ");
                String uni = scanner.nextLine();
                System.out.print("Enter Visa Status (ACTIVE/EXPIRED): ");
                entity = new InternationalExchangeStudent(id, name, uni, scanner.nextLine());
            }
            case "4" -> {
                System.out.print("Enter Assigned Course to Assist: ");
                entity = new TeachingAssistant(id, name, scanner.nextLine());
            }
            case "5" -> {
                System.out.print("Enter External Organization: ");
                entity = new ExternalAuditor(id, name, scanner.nextLine());
            }
            default -> {
                System.out.println("[ERROR] Unknown entity type.");
                return;
            }
        }

        service.addRecord(entity);
    }

    private void enrollOrDrop() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }

        if (!(entity instanceof Enrollable enrollable)) {
            System.out.println("[ERROR] This record cannot enroll in courses.");
            return;
        }

        System.out.print("Action (1=Enroll, 2=Drop): ");
        String action = scanner.nextLine().trim();

        System.out.print("Course Code: ");
        String code = scanner.nextLine();

        if ("1".equals(action)) {
            int units = readInt("Units: ");
            enrollable.enrollCourse(code, units);
        } else if ("2".equals(action)) {
            enrollable.dropCourse(code);
        } else {
            System.out.println("[ERROR] Invalid course action.");
        }
    }

    private void assessAndAdjust() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }

        service.assess(entity);

        System.out.print("Apply grant/discount or stipend increase? (y/n): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            if (entity instanceof FixedGrantEligible) {
                System.out.print("Enter fixed research grant in PHP: ");
            } else if (entity instanceof StipendRecipient) {
                System.out.print("Enter stipend increase rate (e.g. 0.10 for 10%): ");
            } else if (entity instanceof PercentageDiscountEligible) {
                System.out.print("Enter discount rate (e.g. 0.20 for 20%): ");
            } else {
                System.out.println("[INFO] No adjustment available.");
                return;
            }

            double value = readDouble("Value: ");
            service.applyAdjustment(entity, value);
        }
    }

    private void processPayment() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }

        System.out.printf("Outstanding balance: PHP %.2f%n", entity.getBalance());
        double amount = readDouble("Enter Payment Amount (PHP): ");
        entity.processPayment(amount);
    }

    private void viewRecord() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }

        entity.issueRecord();

        if (entity instanceof Clearable clearable) {
            clearable.approveClearance();
        } else {
            System.out.println("[INFO] Clearance is not applicable.");
        }
    }

    private void updateSpecialAttribute() {
        UniversityEntity entity = selectEntity();
        if (entity == null) {
            return;
        }

        System.out.println("1. Update Thesis Topic (Graduate Student Only)");
        System.out.println("2. Update Visa Status (Exchange Student Only)");
        System.out.println("3. Update Stipend Amount (TA Only)");

        int option = readInt("Select update: ");

        if (option == 3) {
            double amount = readDouble("New Monthly Stipend: ");
            service.updateSpecialAttribute(entity, option, String.valueOf(amount));
        } else if (option == 1 || option == 2) {
            System.out.print(option == 1 ? "New Thesis Topic: " : "New Visa Status: ");
            service.updateSpecialAttribute(entity, option, scanner.nextLine());
        } else {
            System.out.println("[ERROR] Invalid update option.");
        }
    }

    private UniversityEntity selectEntity() {
        if (service.getAllRecords().isEmpty()) {
            service.listRecords();
            return null;
        }
        service.listRecords();
        int index = readInt("Enter Record Index: ");
        UniversityEntity entity = service.getRecord(index);
        if (entity == null) {
            System.out.println("[ERROR] Invalid record index.");
        }
        return entity;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (!Double.isFinite(value)) {
                    throw new NumberFormatException();
                }
                return value;
            } catch (NumberFormatException ex) {
                System.out.println("[ERROR] Enter a valid number.");
            }
        }
    }
}
