package university.model;

import university.interfaces.StipendRecipient;

public class TeachingAssistant extends UniversityEntity implements StipendRecipient {

    private static final double DEFAULT_MONTHLY_STIPEND = 12000.0;

    private String assignedCourse;
    private double monthlyStipend;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName, 0.0);
        setAssignedCourse(assignedCourse);
        this.monthlyStipend = DEFAULT_MONTHLY_STIPEND;
    }

    public String getAssignedCourse() {
        return assignedCourse;
    }

    public void setAssignedCourse(String assignedCourse) {
        if (assignedCourse == null || assignedCourse.trim().isEmpty()) {
            throw new IllegalArgumentException("Assigned course cannot be blank.");
        }
        this.assignedCourse = assignedCourse.trim().toUpperCase();
    }

    public double getMonthlyStipend() {
        return monthlyStipend;
    }

    @Override
    public void updateMonthlyStipend(double newStipend) {
        if (newStipend < 0) {
            throw new IllegalArgumentException("Monthly stipend cannot be negative.");
        }
        this.monthlyStipend = newStipend;
        System.out.printf("[STIPEND UPDATED] %s monthly stipend set to PHP %.2f.%n",
                fullName, monthlyStipend);
    }

    @Override
    public void applyStipendIncrease(double increaseRate) {
        if (increaseRate < 0.0) {
            throw new IllegalArgumentException("Increase rate cannot be negative.");
        }
        this.monthlyStipend += this.monthlyStipend * increaseRate;
        System.out.printf("[STIPEND INCREASED] %s by %.1f%% -> New Monthly Stipend: PHP %.2f%n",
                fullName, increaseRate * 100.0, monthlyStipend);
    }

    @Override
    public void assess() {
        System.out.printf("[PAYROLL / STIPEND SUMMARY] TA %s | Course: %s | Monthly Stipend: PHP %.2f | Tuition Balance: PHP %.2f%n",
                fullName, assignedCourse, monthlyStipend, balance);
    }

    @Override
    public void issueRecord() {
        System.out.println("--- TEACHING ASSISTANT RECORD ---");
        System.out.println("ID: " + id + " | Name: " + fullName);
        System.out.println("Assigned Course: " + assignedCourse);
        System.out.printf("Monthly Stipend: PHP %.2f | Tuition Balance: PHP %.2f%n",
                monthlyStipend, balance);
    }
}
