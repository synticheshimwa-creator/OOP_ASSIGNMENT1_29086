package com.auca.taxpayment;
import com.auca.exceptions.DuplicateRecordException;
import com.auca.exceptions.OverpaymentException;
import com.auca.exceptions.PrerequisiteMissingException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxassessment.TaxAssessment;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TaxPayment implements Identifiable, Validatable {

    private String paymentId;
    private TaxAssessment assessment;
    private String paymentReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentMethod;

    public TaxPayment(String paymentId, TaxAssessment assessment, String paymentReference, BigDecimal amount, LocalDate paymentDate, String paymentMethod) {
        this.paymentId = paymentId;
        this.assessment = assessment;
        this.paymentReference = paymentReference;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentId() { return paymentId; }
    public TaxAssessment getAssessment() { return assessment; }
    public String getPaymentReference() { return paymentReference; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getPaymentMethod() { return paymentMethod; }

    @Override public String getId() { return paymentId; }
    @Override public boolean isActive() { return true; }
    @Override public String getDisplayName() { return "Payment " + paymentId; }

    @Override
    public void validate() throws ValidationException {
        if (paymentId == null || paymentId.trim().isEmpty())
            throw new ValidationException("paymentId", "Payment ID is required.");
        if (assessment == null)
            throw new ValidationException("assessment", "Assessment is required.");
        if (paymentReference == null || paymentReference.trim().isEmpty())
            throw new ValidationException("paymentReference", "Payment reference is required.");
        if (amount == null || amount.signum() <= 0)
            throw new ValidationException("amount", "Payment amount must be > 0.");
        if (amount.scale() > 2)
            throw new ValidationException("amount", "Payment amount max 2 decimal places.");
        if (paymentDate == null)
            throw new ValidationException("paymentDate", "Payment date is required.");
        if (paymentDate.isAfter(LocalDate.now()))
            throw new ValidationException("paymentDate", "Payment date cannot be in the future.");
        if (paymentMethod == null ||
                !(paymentMethod.equals("CASH") || paymentMethod.equals("CARD")
                        || paymentMethod.equals("BANK_TRANSFER") || paymentMethod.equals("MOBILE_MONEY")))
            throw new ValidationException("paymentMethod", "Invalid payment method.");
    }

    public void checkAssessmentConfirmed() throws PrerequisiteMissingException {
        if (!"CONFIRMED".equalsIgnoreCase(assessment.getStatus()))
            throw new PrerequisiteMissingException(
                    "Payments require a CONFIRMED assessment (current: " + assessment.getStatus() + ").");
    }

    public void checkReferenceUnique(TaxPayment[] existing, int count) throws DuplicateRecordException {
        for (int i = 0; i < count; i++) {
            if (existing[i] != null
                    && existing[i].getPaymentReference().equalsIgnoreCase(paymentReference))
                throw new DuplicateRecordException("paymentReference", paymentReference);
        }
    }

    public void checkOutstanding(BigDecimal outstanding) throws OverpaymentException {
        if (amount.compareTo(outstanding) > 0)
            throw new OverpaymentException(
                    "Payment " + amount + " exceeds outstanding balance " + outstanding + ".");
    }

    @Override
    public String getSummary() {
        return String.format("Payment %s | ref=%s | %s | %s | %s",
                paymentId, paymentReference, amount, paymentDate, paymentMethod);
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxPayment ---");
        System.out.println("ID          : " + paymentId);
        System.out.println("Assessment  : " + (assessment == null ? "-" : assessment.getAssessmentId()));
        System.out.println("Reference   : " + paymentReference);
        System.out.println("Amount      : " + amount);
        System.out.println("Date        : " + paymentDate);
        System.out.println("Method      : " + paymentMethod);
    }
}