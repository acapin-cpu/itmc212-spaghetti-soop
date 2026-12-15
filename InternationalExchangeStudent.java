package university.model;

import university.interfaces.Clearable;
import university.interfaces.Enrollable;
import university.interfaces.PercentageDiscountEligible;

import java.util.LinkedHashMap;
import java.util.Map;

public class InternationalExchangeStudent extends UniversityEntity
        implements Enrollable, Clearable, PercentageDiscountEligible {

    private static final double EXCHANGE_FEE = 4000.0;

    private final String homeUniversity;
    private String visaStatus;
    private final Map<String, Integer> courses = new LinkedHashMap<>();

    public InternationalExchangeStudent(String id, String fullName, String homeUniversity, String visaStatus) {
        super(id, fullName);
        if (homeUniversity == null || homeUniversity.trim().isEmpty()) {
            throw new IllegalArgumentException("Home university cannot be blank.");
        }
        this.homeUniversity = homeUniversity.trim();
        setVisaStatus(visaStatus);
    }

    public String getHomeUniversity() {
        return homeUniversity;
    }

    public String getVisaStatus() {
        return visaStatus;
    }

    public void setVisaStatus(String visaStatus) {
        if (visaStatus == null) {
            throw new IllegalArgumentException("Visa status cannot be null.");
        }
        String normalized = visaStatus.trim().toUpperCase();
        if (!normalized.equals("ACTIVE") && !normalized.equals("EXPIRED")) {
            throw new IllegalArgumentException("Visa status must be ACTIVE or EXPIRED.");
        }
        this.visaStatus = normalized;
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (!"ACTIVE".equals(visaStatus)) {
            throw new IllegalStateException("Cannot enroll courses while visa status is " + visaStatus + ".");
        }
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        if (units <= 0) {
            throw new IllegalArgumentException("Units must be positive.");
        }
        String code = courseCode.trim().toUpperCase();
        courses.put(code, units);
        System.out.printf("[ENROLLED] Exchange student %s in %s (%d units).%n", fullName, code, units);
    }

    @Override
    public void dropCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        String code = courseCode.trim().toUpperCase();
        if (courses.remove(code) != null) {
            System.out.printf("[DROPPED] Exchange student %s from %s.%n", fullName, code);
        } else {
            System.out.printf("[INFO] %s is not enrolled in %s.%n", fullName, code);
        }
    }

    @Override
    public void assess() {
        this.balance = courses.isEmpty() ? 0.0 : EXCHANGE_FEE;
        System.out.printf("[ASSESSED] Exchange %s (%s) | Balance: PHP %.2f%n",
                fullName, homeUniversity, balance);
    }

    @Override
    public void applyPercentageDiscount(double discountRate) {
        if (discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0.0 and 1.0.");
        }
        double discount = balance * discountRate;
        applyCredit(discount);
        System.out.printf("[DISCOUNT] Applied %.1f%% (PHP %.2f) to %s. Balance: PHP %.2f%n",
                discountRate * 100.0, discount, fullName, balance);
    }

    @Override
    public void approveClearance() {
        if (!"ACTIVE".equals(visaStatus)) {
            System.out.printf("[CLEARANCE DENIED] %s visa status is %s.%n", fullName, visaStatus);
        } else if (balance > 0.0) {
            System.out.printf("[CLEARANCE ON HOLD] %s has unpaid fees of PHP %.2f.%n", fullName, balance);
        } else {
            System.out.printf("[CLEARANCE APPROVED] Exchange student %s cleared.%n", fullName);
        }
    }

    @Override
    public void issueRecord() {
        System.out.println("--- OFFICIAL EXCHANGE STUDENT RECORD ---");
        System.out.println("ID: " + id + " | Name: " + fullName);
        System.out.println("Home University: " + homeUniversity + " | Visa: " + visaStatus);
        System.out.println("Courses: " + (courses.isEmpty() ? "None" : courses));
        System.out.printf("Current Balance: PHP %.2f%n", balance);
    }
}
