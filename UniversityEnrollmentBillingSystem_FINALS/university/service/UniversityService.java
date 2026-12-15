package university.service;

import university.interfaces.FixedGrantEligible;
import university.interfaces.PercentageDiscountEligible;
import university.interfaces.StipendRecipient;
import university.model.GraduateStudent;
import university.model.InternationalExchangeStudent;
import university.model.UniversityEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UniversityService {

    private final List<UniversityEntity> records = new ArrayList<>();

    public void addRecord(UniversityEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null.");
        }
        boolean duplicateId = records.stream()
                .anyMatch(r -> r.getId().equalsIgnoreCase(entity.getId()));
        if (duplicateId) {
            throw new IllegalArgumentException("A record with ID '" + entity.getId() + "' already exists.");
        }
        records.add(entity);
        System.out.println("[REGISTERED] " + entity.summaryLine());
    }

    public void seedRecord(UniversityEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null.");
        }
        records.add(entity);
    }

    public UniversityEntity getRecord(int index) {
        if (index < 0 || index >= records.size()) {
            return null;
        }
        return records.get(index);
    }

    public List<UniversityEntity> getAllRecords() {
        return Collections.unmodifiableList(records);
    }

    public void listRecords() {
        if (records.isEmpty()) {
            System.out.println("[INFO] No registered records found.");
            return;
        }
        System.out.println("\n--- REGISTERED RECORDS ---");
        for (int i = 0; i < records.size(); i++) {
            System.out.printf("%d. %s%n", i, records.get(i).summaryLine());
        }
    }

    public void assess(UniversityEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null.");
        }
        entity.assess();
    }

    public void applyAdjustment(UniversityEntity entity, double value) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null.");
        }

        if (entity instanceof FixedGrantEligible grantEligible) {
            grantEligible.applyFixedGrant(value);
        } else if (entity instanceof StipendRecipient stipendRecipient) {
            stipendRecipient.applyStipendIncrease(value);
        } else if (entity instanceof PercentageDiscountEligible discountEligible) {
            discountEligible.applyPercentageDiscount(value);
        } else {
            System.out.println("[INFO] No grant, discount, or stipend adjustment applies to this record.");
        }
    }

    public void updateSpecialAttribute(UniversityEntity entity, int option, String value) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null.");
        }

        switch (option) {
            case 1 -> {
                if (entity instanceof GraduateStudent grad) {
                    grad.setThesisTopic(value);
                    System.out.println("[UPDATED] Thesis topic updated for " + grad.getFullName() + ".");
                } else {
                    System.out.println("[ERROR] Selected record is not a Graduate Student.");
                }
            }
            case 2 -> {
                if (entity instanceof InternationalExchangeStudent exchange) {
                    exchange.setVisaStatus(value);
                    System.out.println("[UPDATED] Visa status updated for " + exchange.getFullName() + ".");
                } else {
                    System.out.println("[ERROR] Selected record is not an International Exchange Student.");
                }
            }
            case 3 -> {
                if (entity instanceof StipendRecipient stipendRecipient) {
                    double amount;
                    try {
                        amount = Double.parseDouble(value.trim());
                    } catch (NumberFormatException ex) {
                        throw new IllegalArgumentException("Stipend amount must be a valid number.");
                    }
                    stipendRecipient.updateMonthlyStipend(amount);
                } else {
                    System.out.println("[ERROR] Selected record is not eligible for a stipend.");
                }
            }
            default -> throw new IllegalArgumentException("Unsupported special update option: " + option);
        }
    }
}
