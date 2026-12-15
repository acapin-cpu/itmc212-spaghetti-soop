# University Enrollment & Billing System (Refactored OOP)

## Package Structure
- `university.interfaces`: Capability interfaces (`Enrollable`, `Clearable`, `FixedGrantEligible`, `PercentageDiscountEligible`, `StipendRecipient`)
- `university.model`: Abstract base class `UniversityEntity` and concrete classes (`RegularUndergrad`, `GraduateStudent`, `InternationalExchangeStudent`, `TeachingAssistant`, `ExternalAuditor`)
- `university.service`: `UniversityService` managing records, assessments, adjustments, and safe polymorphic updates
- `university.app`: `UniversityLegacySystem` console entry point

## Compile & Run (from project root)
```bash
javac -d out university/interfaces/*.java university/model/*.java university/service/*.java university/app/*.java
java -cp out university.app.UniversityLegacySystem
```
