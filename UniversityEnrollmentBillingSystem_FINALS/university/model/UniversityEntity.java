package university.model;

public abstract class UniversityEntity {

    protected final String id;
    protected final String fullName;
    protected double balance;

    protected UniversityEntity(String id, String fullName) {
        this(id, fullName, 0.0);
    }

    protected UniversityEntity(String id, String fullName, double initialBalance) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be blank.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be blank.");
        }
        this.id = id.trim();
        this.fullName = fullName.trim();
        this.balance = initialBalance;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public double getBalance() {
        return balance;
    }

    protected void addCharge(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Charge amount cannot be negative.");
        }
        this.balance += amount;
    }

    protected void applyCredit(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Credit amount cannot be negative.");
        }
        this.balance -= amount;
    }

    public void processPayment(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (balance <= 0) {
            System.out.printf("[INFO] %s (%s) has no outstanding tuition balance (Balance: PHP %.2f).%n",
                    fullName, id, balance);
            return;
        }
        double applied = Math.min(amount, balance);
        balance -= applied;
        System.out.printf("[PAYMENT] Applied PHP %.2f to %s. Remaining balance: PHP %.2f%n",
                applied, fullName, balance);
    }

    public abstract void assess();

    public abstract void issueRecord();

    public String summaryLine() {
        return String.format("[%s] %s (%s) | Balance: PHP %.2f",
                getClass().getSimpleName(), fullName, id, balance);
    }
}
