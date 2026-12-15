package university.model;

import university.interfaces.Clearable;
import university.interfaces.Enrollable;
import university.interfaces.PercentageDiscountEligible;

import java.util.LinkedHashMap;
import java.util.Map;

public class RegularUndergrad extends UniversityEntity
        implements Enrollable, Clearable, PercentageDiscountEligible {

    private static final double RATE_PER_UNIT = 1500.0;
    private static final double MISC_FEE = 3500.0;

    private String degreeProgram;
    private final Map<String, Integer> courses = new LinkedHashMap<>();

    public RegularUndergrad(String id, String fullName, String degreeProgram) {
        super(id, fullName);
        setDegreeProgram(degreeProgram);
    }

    public String getDegreeProgram() {
        return degreeProgram;
    }

    public void setDegreeProgram(String degreeProgram) {
        if (degreeProgram == null || degreeProgram.trim().isEmpty()) {
            throw new IllegalArgumentException("Degree program cannot be blank.");
        }
        this.degreeProgram = degreeProgram.trim();
    }

    @Override
    public void enrollCourse(String courseCode, int units) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        if (units <= 0) {
            throw new IllegalArgumentException("Units must be positive.");
        }
        String code = courseCode.trim().toUpperCase();
        courses.put(code, units);
        System.out.printf("[ENROLLED] %s in %s (%d units).%n", fullName, code, units);
    }

    @Override
    public void dropCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        String code = courseCode.trim().toUpperCase();
        if (courses.remove(code) != null) {
            System.out.printf("[DROPPED] %s from %s.%n", fullName, code);
        } else {
            System.out.printf("[INFO] %s is not enrolled in %s.%n", fullName, code);
        }
    }

    @Override
    public void assess() {
        int totalUnits = courses.values().stream().mapToInt(Integer::intValue).sum();
        double assessed = totalUnits > 0 ? (totalUnits * RATE_PER_UNIT) + MISC_FEE : 0.0;
        this.balance = assessed;
        System.out.printf("[ASSESSED] Undergrad %s | Units: %d | Assessed Tuition: PHP %.2f%n",
                fullName, totalUnits, balance);
    }

    @Override
    public void applyPercentageDiscount(double discountRate) {
        if (discountRate < 0.0 || discountRate > 1.0) {
            throw new IllegalArgumentException("Discount rate must be between 0.0 and 1.0.");
        }
        double discountAmount = balance * discountRate;
        applyCredit(discountAmount);
        System.out.printf("[DISCOUNT] Applied %.1f%% (PHP %.2f) to %s. New Balance: PHP %.2f%n",
                discountRate * 100.0, discountAmount, fullName, balance);
    }

    @Override
    public void approveClearance() {
        if (balance <= 0.0) {
            System.out.printf("[CLEARANCE APPROVED] %s has settled all balances.%n", fullName);
        } else {
            System.out.printf("[CLEARANCE ON HOLD] %s has an unpaid balance of PHP %.2f.%n",
                    fullName, balance);
        }
    }

    @Override
    public void issueRecord() {
        System.out.println("--- OFFICIAL UNDERGRADUATE RECORD ---");
        System.out.println("ID: " + id + " | Name: " + fullName);
        System.out.println("Program: " + degreeProgram);
        System.out.println("Enrolled Courses: " + (courses.isEmpty() ? "None" : courses));
        System.out.printf("Current Balance: PHP %.2f%n", balance);
    }
}
