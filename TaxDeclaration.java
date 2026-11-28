package com.auca.taxdeclaration;
import com.auca.exceptions.InvalidTaxCalculationException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxobligation.TaxObligation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class TaxDeclaration implements Identifiable, Validatable {

    // ---- Six declared attributes (Section 3.8) ----
    private String declarationId;
    private TaxObligation obligation;
    private LocalDate filingDate;
    private BigDecimal taxableAmount;
    private BigDecimal declaredTax;
    private String status; // DRAFT, FILED, LATE, REJECTED, ASSESSED
    public TaxDeclaration(String declarationId, TaxObligation obligation, LocalDate filingDate, BigDecimal taxableAmount, BigDecimal declaredTax, String status) {
        this.declarationId = declarationId;
        this.obligation = obligation;
        this.filingDate = filingDate;
        this.taxableAmount = taxableAmount;
        this.declaredTax = declaredTax;
        this.status = status;
    }

    // ---- Getters / setters ----
    public String getDeclarationId() { return declarationId; }
    public void setDeclarationId(String v) { this.declarationId = v; }

    public TaxObligation getObligation() { return obligation; }
    public void setObligation(TaxObligation v) { this.obligation = v; }

    public LocalDate getFilingDate() { return filingDate; }
    public void setFilingDate(LocalDate v) { this.filingDate = v; }

    public BigDecimal getTaxableAmount() { return taxableAmount; }
    public void setTaxableAmount(BigDecimal v) { this.taxableAmount = v; }

    public BigDecimal getDeclaredTax() { return declaredTax; }
    public void setDeclaredTax(BigDecimal v) { this.declaredTax = v; }

    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }

    // ---- Identifiable ----
    @Override public String getId() { return declarationId; }
    @Override public String getDisplayName() { return "Declaration " + declarationId; }
    @Override public boolean isActive() { return !"REJECTED".equalsIgnoreCase(status); }

    // ---- Validatable ----
    @Override
    public void validate() throws ValidationException {
        if (declarationId == null || declarationId.trim().isEmpty())
            throw new ValidationException("declarationId", "Declaration ID is required.");
        if (obligation == null)
            throw new ValidationException("obligation", "Obligation is required.");
        if (filingDate == null)
            throw new ValidationException("filingDate", "Filing date is required.");
        if (filingDate.isAfter(LocalDate.now()))
            throw new ValidationException("filingDate", "Filing date cannot be in the future.");
        if (taxableAmount == null || taxableAmount.signum() < 0)
            throw new ValidationException("taxableAmount", "Taxable amount must be >= 0.");
        if (taxableAmount.scale() > 2)
            throw new ValidationException("taxableAmount", "Taxable amount max 2 decimal places.");
        if (taxableAmount.compareTo(new BigDecimal("999999999999.99")) > 0)
            throw new ValidationException("taxableAmount", "Taxable amount exceeds maximum.");
        if (declaredTax == null || declaredTax.signum() < 0)
            throw new ValidationException("declaredTax", "Declared tax must be >= 0.");
        if (declaredTax.scale() > 2)
            throw new ValidationException("declaredTax", "Declared tax max 2 decimal places.");
        if (status == null ||
                !(status.equals("DRAFT") || status.equals("FILED")
                        || status.equals("LATE") || status.equals("REJECTED")
                        || status.equals("ASSESSED")))
            throw new ValidationException("status", "Invalid declaration status.");
    }

    /**
     * Section 5: expected tax = taxableAmount × rate / 100, HALF_UP, 2 dp.
     * Declared tax must match within 0.01.
     */
    public void checkTaxCalculation() throws InvalidTaxCalculationException {
        if (obligation == null || obligation.getTaxType() == null)
            throw new InvalidTaxCalculationException("Obligation/TaxType is missing.");
        BigDecimal expected = taxableAmount
                .multiply(obligation.getTaxType().getRate())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal diff = expected.subtract(declaredTax).abs();
        if (diff.compareTo(new BigDecimal("0.01")) > 0)
            throw new InvalidTaxCalculationException(
                    "Declared tax " + declaredTax + " does not match expected "
                            + expected + " (tolerance 0.01).");
    }

    /**
     * Section 5: filing after dueDate marks the declaration LATE.
     * Never silently change the filing date.
     */
    public void markLateIfApplicable() {
        if (obligation != null && obligation.getDueDate() != null
                && filingDate != null && filingDate.isAfter(obligation.getDueDate()))
            status = "LATE";
    }

    // ---- Reports / display ----
    @Override
    public String getSummary() {
        return String.format("Declaration %s | obligation=%s | filed %s | taxable=%s | tax=%s | %s",
                declarationId,
                obligation == null ? "-" : obligation.getObligationId(),
                filingDate, taxableAmount, declaredTax, status);
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxDeclaration ---");
        System.out.println("ID          : " + declarationId);
        System.out.println("Obligation  : " + (obligation == null ? "-" : obligation.getObligationId()));
        System.out.println("Filed       : " + filingDate
                + (obligation == null ? "" : " (due " + obligation.getDueDate() + ")"));
        System.out.println("Taxable     : " + taxableAmount);
        System.out.println("Declared    : " + declaredTax);
        System.out.println("Status      : " + status);
    }

    @Override
    public String toString() {
        return getSummary();
    }
}