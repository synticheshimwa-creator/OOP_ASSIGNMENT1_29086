package com.auca.taxclearance;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.PrerequisiteMissingException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.revenueofficer.RevenueOfficer;

import java.time.LocalDate;

public class TaxClearance implements Identifiable, Validatable {

    private String clearanceId;
    private RegisteredTaxpayer taxpayer;
    private LocalDate requestDate;
    private LocalDate expiryDate;
    private String status; // PENDING, APPROVED, REJECTED
    private RevenueOfficer approvedBy;
    public TaxClearance(String clearanceId, RegisteredTaxpayer taxpayer, LocalDate requestDate, LocalDate expiryDate, String status, RevenueOfficer approvedBy) {
        this.clearanceId = clearanceId;
        this.taxpayer = taxpayer;
        this.requestDate = requestDate;
        this.expiryDate = expiryDate;
        this.status = status;
        this.approvedBy = approvedBy;
    }

    public String getClearanceId() { return clearanceId; }
    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public LocalDate getRequestDate() { return requestDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public RevenueOfficer getApprovedBy() { return approvedBy; }
    public void setApprovedBy(RevenueOfficer o) { this.approvedBy = o; }

    @Override public String getId() { return clearanceId; }
    @Override public boolean isActive() { return "APPROVED".equalsIgnoreCase(status); }
    @Override public String getDisplayName() { return "Clearance " + clearanceId; }

    @Override
    public void validate() throws ValidationException {
        if (clearanceId == null || clearanceId.trim().isEmpty())
            throw new ValidationException("clearanceId", "Clearance ID is required.");
        if (taxpayer == null)
            throw new ValidationException("taxpayer", "Taxpayer is required.");
        if (requestDate == null || expiryDate == null)
            throw new ValidationException("dates", "Request and expiry dates are required.");
        if (requestDate.isAfter(LocalDate.now()))
            throw new ValidationException("requestDate", "Request date cannot be in the future.");
        if (!expiryDate.isAfter(requestDate))
            throw new ValidationException("expiryDate", "Expiry date must be after request date.");
        if (status == null ||
                !(status.equals("PENDING") || status.equals("APPROVED") || status.equals("REJECTED")))
            throw new ValidationException("status", "Status must be PENDING, APPROVED or REJECTED.");
    }

    public void approve(RevenueOfficer officer, boolean hasOverdue, boolean hasUnresolved)
            throws PrerequisiteMissingException {
        if (!taxpayer.isActive())
            throw new PrerequisiteMissingException("Taxpayer must be ACTIVE to receive clearance.");
        if (hasOverdue)
            throw new PrerequisiteMissingException("Taxpayer has overdue unpaid obligations.");
        if (hasUnresolved)
            throw new PrerequisiteMissingException("Taxpayer has unresolved declarations.");
        if (officer == null || !officer.isActive())
            throw new PrerequisiteMissingException("Approving officer must be active.");
        status = "APPROVED";
        approvedBy = officer;
    }

    @Override
    public String getSummary() {
        return String.format("Clearance %s | TIN=%s | expires %s | %s",
                clearanceId, taxpayer.getTin(), expiryDate, status);
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxClearance ---");
        System.out.println("ID          : " + clearanceId);
        System.out.println("Taxpayer    : " + taxpayer.getDisplayName() + " / TIN " + taxpayer.getTin());
        System.out.println("Requested   : " + requestDate);
        System.out.println("Expires     : " + expiryDate);
        System.out.println("Status      : " + status);
        System.out.println("Approved by : " + (approvedBy == null ? "-" : approvedBy.getDisplayName()));
    }
}