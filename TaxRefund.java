package com.auca.taxrefund;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.DuplicateRecordException;
import com.auca.exceptions.OverpaymentException;
import com.auca.exceptions.UnauthorizedApprovalException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxassessment.TaxAssessment;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TaxRefund implements Identifiable, Validatable {

    private String refundId;
    private RegisteredTaxpayer taxpayer;
    private TaxAssessment assessment;
    private BigDecimal requestedAmount;
    private LocalDate requestDate;
    private String status; // PENDING, APPROVED, REJECTED, PAID

    public TaxRefund(String refundId, RegisteredTaxpayer taxpayer, TaxAssessment assessment, BigDecimal requestedAmount, LocalDate requestDate, String status) {
        this.refundId = refundId;
        this.taxpayer = taxpayer;
        this.assessment = assessment;
        this.requestedAmount = requestedAmount;
        this.requestDate = requestDate;
        this.status = status;
    }

    public String getRefundId() { return refundId; }
    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public TaxAssessment getAssessment() { return assessment; }
    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }

    @Override public String getId() { return refundId; }
    @Override public boolean isActive() { return !"REJECTED".equalsIgnoreCase(status); }
    @Override public String getDisplayName() { return "Refund " + refundId; }

    @Override
    public void validate() throws ValidationException {
        if (refundId == null || refundId.trim().isEmpty())
            throw new ValidationException("refundId", "Refund ID is required.");
        if (taxpayer == null)
            throw new ValidationException("taxpayer", "Taxpayer is required.");
        if (assessment == null)
            throw new ValidationException("assessment", "Assessment is required.");
        if (requestedAmount == null || requestedAmount.signum() <= 0)
            throw new ValidationException("requestedAmount", "Requested amount must be > 0.");
        if (requestedAmount.scale() > 2)
            throw new ValidationException("requestedAmount", "Requested amount max 2 decimal places.");
        if (requestDate == null)
            throw new ValidationException("requestDate", "Request date is required.");
        if (requestDate.isAfter(LocalDate.now()))
            throw new ValidationException("requestDate", "Request date cannot be in the future.");
        if (status == null ||
                !(status.equals("PENDING") || status.equals("APPROVED")
                        || status.equals("REJECTED") || status.equals("PAID")))
            throw new ValidationException("status", "Invalid refund status.");
    }

    public void checkOverpayment(BigDecimal verifiedOverpayment) throws OverpaymentException {
        if (verifiedOverpayment.signum() <= 0)
            throw new OverpaymentException("No verified overpayment exists for this assessment.");
        if (requestedAmount.compareTo(verifiedOverpayment) > 0)
            throw new OverpaymentException(
                    "Refund " + requestedAmount + " exceeds verified overpayment " + verifiedOverpayment + ".");
    }

    public void checkNoDuplicatePending(TaxRefund[] existing, int count) throws DuplicateRecordException {
        for (int i = 0; i < count; i++) {
            if (existing[i] == null) continue;
            if ("PENDING".equalsIgnoreCase(existing[i].getStatus())
                    && existing[i].getAssessment().getAssessmentId()
                    .equalsIgnoreCase(getAssessment().getAssessmentId()))
                throw new DuplicateRecordException("pending refund",
                        getAssessment().getAssessmentId());
        }
    }

    public void approve(RevenueOfficer officer) throws UnauthorizedApprovalException {
        if (officer == null || !officer.isActive())
            throw new UnauthorizedApprovalException("Officer must be active to approve a refund.");
        if (officer.getApprovalLimit().compareTo(requestedAmount) < 0)
            throw new UnauthorizedApprovalException(
                    "Officer approval limit " + officer.getApprovalLimit()
                            + " is below requested refund " + requestedAmount + ".");
        if (!"PENDING".equalsIgnoreCase(status))
            throw new UnauthorizedApprovalException("Only PENDING refunds can be approved.");
        status = "APPROVED";
    }

    @Override
    public String getSummary() {
        return String.format("Refund %s | TIN=%s | %s | %s",
                refundId, taxpayer.getTin(), requestedAmount, status);
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxRefund ---");
        System.out.println("ID          : " + refundId);
        System.out.println("Taxpayer    : " + taxpayer.getDisplayName() + " / TIN " + taxpayer.getTin());
        System.out.println("Assessment  : " + (assessment == null ? "-" : assessment.getAssessmentId()));
        System.out.println("Requested   : " + requestedAmount);
        System.out.println("Requested on: " + requestDate);
        System.out.println("Status      : " + status);
    }
}