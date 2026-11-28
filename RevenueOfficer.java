package com.auca.revenueofficer;
import com.auca.abstracts.TaxParty;
import com.auca.exceptions.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RevenueOfficer extends TaxParty {

    private String staffNumber;
    private String department;
    private String role;
    private LocalDate hireDate;
    private BigDecimal approvalLimit;
    private boolean active;

    public RevenueOfficer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String staffNumber, String department, String role, LocalDate hireDate, BigDecimal approvalLimit, boolean active) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.staffNumber = staffNumber;
        this.department = department;
        this.role = role;
        this.hireDate = hireDate;
        this.approvalLimit = approvalLimit;
        this.active = active;
    }

    public String getStaffNumber() { return staffNumber; }
    public void setStaffNumber(String v) { this.staffNumber = v; }
    public String getDepartment() { return department; }
    public void setDepartment(String v) { this.department = v; }
    public String getRole() { return role; }
    public void setRole(String v) { this.role = v; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate v) { this.hireDate = v; }
    public BigDecimal getApprovalLimit() { return approvalLimit; }
    public void setApprovalLimit(BigDecimal v) { this.approvalLimit = v; }
    public void setActive(boolean v) { this.active = v; }

    @Override public boolean isActive() { return active; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (staffNumber == null || staffNumber.trim().isEmpty())
            throw new ValidationException("staffNumber", "Staff number is required.");
        if (department == null || department.trim().isEmpty())
            throw new ValidationException("department", "Department is required.");
        if (role == null || role.trim().isEmpty())
            throw new ValidationException("role", "Role is required.");
        if (hireDate == null)
            throw new ValidationException("hireDate", "Hire date is required.");
        if (hireDate.isAfter(LocalDate.now()))
            throw new ValidationException("hireDate", "Hire date cannot be in the future.");
        if (approvalLimit == null || approvalLimit.signum() < 0)
            throw new ValidationException("approvalLimit", "Approval limit must be >= 0.");
        if (approvalLimit.scale() > 2)
            throw new ValidationException("approvalLimit", "Approval limit max 2 decimal places.");
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("Staff no     : " + staffNumber);
        System.out.println("Department   : " + department);
        System.out.println("Role         : " + role);
        System.out.println("Hire date    : " + hireDate);
        System.out.println("Approval lim : " + approvalLimit);
        System.out.println("Active       : " + (active ? "YES" : "NO"));
    }
}