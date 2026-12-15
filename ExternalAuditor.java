package university.model;

import university.interfaces.Enrollable;

import java.util.LinkedHashMap;
import java.util.Map;

public class ExternalAuditor extends UniversityEntity implements Enrollable {

    private static final double AUDIT_FEE_PER_UNIT = 1000.0;

    private String externalOrganization;
    private final Map<String, Integer> courses = new LinkedHashMap<>();

    public ExternalAuditor(String id, String fullName, String externalOrganization) {
        super(id, fullName);
        setExternalOrganization(externalOrganization);
    }

    public String getExternalOrganization() {
        return externalOrganization;
    }

    public void setExternalOrganization(String externalOrganization) {
        if (externalOrganization == null || externalOrganization.trim().isEmpty()) {
            throw new IllegalArgumentException("External organization cannot be blank.");
        }
        this.externalOrganization = externalOrganization.trim();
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
        System.out.printf("[AUDIT ENROLLED] %s in %s (%d audit units).%n", fullName, code, units);
    }

    @Override
    public void dropCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }
        String code = courseCode.trim().toUpperCase();
        if (courses.remove(code) != null) {
            System.out.printf("[AUDIT DROPPED] %s from %s.%n", fullName, code);
        } else {
            System.out.printf("[INFO] %s is not auditing %s.%n", fullName, code);
        }
    }

    @Override
    public void assess() {
        int totalUnits = courses.values().stream().mapToInt(Integer::intValue).sum();
        this.balance = totalUnits * AUDIT_FEE_PER_UNIT;
        System.out.printf("[ASSESSED] Auditor %s (%s) | Audit Units: %d | Fee: PHP %.2f%n",
                fullName, externalOrganization, totalUnits, balance);
    }

    @Override
    public void issueRecord() {
        System.out.println("--- EXTERNAL AUDITOR RECORD ---");
        System.out.println("ID: " + id + " | Name: " + fullName);
        System.out.println("Organization: " + externalOrganization);
        System.out.println("Audited Courses: " + (courses.isEmpty() ? "None" : courses));
        System.out.printf("Current Balance: PHP %.2f%n", balance);
    }
}
