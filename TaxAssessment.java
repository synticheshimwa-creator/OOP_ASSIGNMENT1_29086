package com.auca.taxassessment;
import com.auca.exceptions.InvalidStatusTransitionException;
import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxdeclaration.TaxDeclaration;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TaxAssessment implements Identifiable, Validatable {

    private String assessmentId;
    private TaxDeclaration declaration;
    private BigDecimal assessedTax;
    private BigDecimal adjustmentAmount;
    private LocalDate assessmentDate;
    private String status; // DRAFT, CONFIRMED, CANCELLED

    public TaxAssessment(String assessmentId, TaxDeclaration declaration, BigDecimal assessedTax, BigDecimal adjustmentAmount, LocalDate assessmentDate, String status) {
        this.assessmentId = assessmentId;
        this.declaration = declaration;
        this.assessedTax = assessedTax;
        this.adjustmentAmount = adjustmentAmount;
        this.assessmentDate = assessmentDate;
        this.status = status;
    }

    public String getAssessmentId() { return assessmentId; }
    public void setAssessmentId(String v) { this.assessmentId = v; }
    public TaxDeclaration getDeclaration() { return declaration; }
    public void setDeclaration(TaxDeclaration v) { this.declaration = v; }
    public BigDecimal getAssessedTax() { return assessedTax; }
    public void setAssessedTax(BigDecimal v) { this.assessedTax = v; }
    public BigDecimal getAdjustmentAmount() { return adjustmentAmount; }
    public void setAdjustmentAmount(BigDecimal v) { this.adjustmentAmount = v; }
    public LocalDate getAssessmentDate() { return assessmentDate; }
    public void setAssessmentDate(LocalDate v) { this.assessmentDate = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }

    @Override public String getId() { return assessmentId; }
    @Override public boolean isActive() { return !"CANCELLED".equalsIgnoreCase(status); }
    @Override public String getDisplayName() { return "Assessment " + assessmentId; }

    /** Total = assessedTax + adjustmentAmount. */
    public BigDecimal total() {
        BigDecimal a = assessedTax == null ? BigDecimal.ZERO : assessedTax;
        BigDecimal b = adjustmentAmount == null ? BigDecimal.ZERO : adjustmentAmount;
        return a.add(b);
    }

    @Override
    public void validate() throws ValidationException {
        if (assessmentId == null || assessmentId.trim().isEmpty())
            throw new ValidationException("assessmentId", "Assessment ID is required.");
        if (declaration == null)
            throw new ValidationException("declaration", "Declaration is required.");
        if ("REJECTED".equalsIgnoreCase(declaration.getStatus()))
            throw new ValidationException("declaration", "A rejected declaration cannot be assessed.");
        if (assessedTax == null || assessedTax.signum() < 0)
            throw new ValidationException("assessedTax", "Assessed tax must be >= 0.");
        if (adjustmentAmount == null)
            throw new ValidationException("adjustmentAmount", "Adjustment amount is required.");
        if (assessmentDate == null)
            throw new ValidationException("assessmentDate", "Assessment date is required.");
        if (assessmentDate.isAfter(LocalDate.now()))
            throw new ValidationException("assessmentDate", "Assessment date cannot be in the future.");
        if (status == null ||
                !(status.equals("DRAFT") || status.equals("CONFIRMED") || status.equals("CANCELLED")))
            throw new ValidationException("status", "Status must be DRAFT, CONFIRMED or CANCELLED.");
    }

    /** Section 5: assessment total cannot be negative. */
    public void checkTotal() throws InvalidTaxCalculationException {
        if (total().signum() < 0)
            throw new InvalidTaxCalculationException(
                    "Assessment total cannot be negative (got " + total() + ").");
    }

    /** Section 5: legal state transitions only. */
    public void transitionTo(String target) throws InvalidStatusTransitionException {
        if ("CANCELLED".equals(status))
            throw new InvalidStatusTransitionException("A cancelled assessment cannot change state.");
        if ("CONFIRMED".equals(status))
            throw new InvalidStatusTransitionException("A confirmed assessment cannot change state.");
        if ("CONFIRMED".equals(target)) {
            if (!"DRAFT".equals(status))
                throw new InvalidStatusTransitionException("Only DRAFT assessments can be CONFIRMED.");
            status = "CONFIRMED";
        } else if ("CANCELLED".equals(target)) {
            if (!"DRAFT".equals(status) && !"CONFIRMED".equals(status))
                throw new InvalidStatusTransitionException(
                        "Only DRAFT or CONFIRMED assessments can be CANCELLED.");
            status = "CANCELLED";
        } else {
            throw new InvalidStatusTransitionException("Unknown assessment status: " + target);
        }
    }

    @Override
    public String getSummary() {
        return String.format("Assessment %s | decl=%s | total=%s | %s",
                assessmentId, declaration.getDeclarationId(), total(), status);
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxAssessment ---");
        System.out.println("ID          : " + assessmentId);
        System.out.println("Declaration : " + (declaration == null ? "-" : declaration.getDeclarationId()));
        System.out.println("Assessed    : " + assessedTax);
        System.out.println("Adjustment  : " + adjustmentAmount);
        System.out.println("Total       : " + total());
        System.out.println("Date        : " + assessmentDate);
        System.out.println("Status      : " + status);
    }
}