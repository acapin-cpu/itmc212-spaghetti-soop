package university.model;

import university.interfaces.Clearable;
import university.interfaces.Enrollable;
import university.interfaces.FixedGrantEligible;

import java.util.LinkedHashMap;
import java.util.Map;

public class GraduateStudent extends UniversityEntity
        implements Enrollable, Clearable, FixedGrantEligible {

    private static final double RATE_PER_UNIT = 2500.0;
    private static final double GRAD_FEE = 5000.0;

    private String thesisTopic;
    private final Map<String, Integer> courses = new LinkedHashMap<>();

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        setThesisTopic(thesisTopic);
    }

    public String getThesisTopic() {
        return thesisTopic;
    }

    public void setThesisTopic(String thesisTopic) {
        if (thesisTopic == null || thesisTopic.trim().isEmpty()) {
            throw new IllegalArgumentException("Thesis topic cannot be blank.");
        }
        this.thesisTopic = thesisTopic.trim();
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
        System.out.printf("[ENROLLED] Graduate %s in %s (%d units).%n", fullName, code, units);
    }

    @Override
    public void dropCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        String code = courseCode.trim().toUpperCase();
        if (courses.remove(code) != null) {
            System.out.printf("[DROPPED] Graduate %s from %s.%n", fullName, code);
        } else {
            System.out.printf("[INFO] %s is not enrolled in %s.%n", fullName, code);
        }
    }

    @Override
    public void assess() {
        int totalUnits = courses.values().stream().mapToInt(Integer::intValue).sum();
        this.balance = totalUnits > 0 ? (totalUnits * RATE_PER_UNIT) + GRAD_FEE : 0.0;
        System.out.printf("[ASSESSED] Graduate %s | Units: %d | Assessed Tuition: PHP %.2f%n",
                fullName, totalUnits, balance);
    }

    @Override
    public void applyFixedGrant(double grantAmount) {
        if (grantAmount < 0) {
            throw new IllegalArgumentException("Grant amount cannot be negative.");
        }
        applyCredit(grantAmount);
        System.out.printf("[GRANT APPLIED] Fixed grant of PHP %.2f applied to %s. Balance: PHP %.2f%n",
                grantAmount, fullName, balance);
    }

    @Override
    public void approveClearance() {
        if (balance <= 0.0) {
            System.out.printf("[CLEARANCE APPROVED] Graduate %s cleared.%n", fullName);
        } else {
            System.out.printf("[CLEARANCE ON HOLD] Graduate %s owes PHP %.2f.%n",
                    fullName, balance);
        }
    }

    @Override
    public void issueRecord() {
        System.out.println("--- OFFICIAL GRADUATE RECORD ---");
        System.out.println("ID: " + id + " | Name: " + fullName);
        System.out.println("Thesis Topic: " + thesisTopic);
        System.out.println("Courses: " + (courses.isEmpty() ? "None" : courses));
        System.out.printf("Current Balance: PHP %.2f%n", balance);
    }
}
