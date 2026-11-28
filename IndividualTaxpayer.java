package com.auca.individualtaxpayer;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IndividualTaxpayer extends RegisteredTaxpayer {

    private String nationalId;
    private String occupation;
    private String businessName;
    private LocalDate businessStartDate;
    private BigDecimal annualTurnover;
    private boolean resident;

    public IndividualTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice, String nationalId, String occupation, String businessName, LocalDate businessStartDate, BigDecimal annualTurnover, boolean resident) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth,
                tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.nationalId = nationalId;
        this.occupation = occupation;
        this.businessName = businessName;
        this.businessStartDate = businessStartDate;
        this.annualTurnover = annualTurnover;
        this.resident = resident;
    }

    public String getNationalId() { return nationalId; }
    public void setNationalId(String v) { this.nationalId = v; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String v) { this.occupation = v; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String v) { this.businessName = v; }
    public LocalDate getBusinessStartDate() { return businessStartDate; }
    public void setBusinessStartDate(LocalDate v) { this.businessStartDate = v; }
    public BigDecimal getAnnualTurnover() { return annualTurnover; }
    public void setAnnualTurnover(BigDecimal v) { this.annualTurnover = v; }
    public boolean isResident() { return resident; }
    public void setResident(boolean v) { this.resident = v; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (nationalId == null || !nationalId.matches("\\d{16}"))
            throw new ValidationException("nationalId", "National ID must be exactly 16 digits.");
        if (occupation == null || occupation.trim().isEmpty())
            throw new ValidationException("occupation", "Occupation is required.");
        if (businessStartDate == null)
            throw new ValidationException("businessStartDate", "Business start date is required.");
        if (!businessStartDate.isBefore(getRegistrationDate()))
            throw new ValidationException("businessStartDate",
                    "Business start date must strictly precede registration date.");
        if (annualTurnover == null || annualTurnover.signum() < 0)
            throw new ValidationException("annualTurnover", "Annual turnover must be >= 0.");
        if (annualTurnover.scale() > 2)
            throw new ValidationException("annualTurnover", "Annual turnover max 2 decimal places.");
        if (annualTurnover.compareTo(new BigDecimal("999999999999.99")) > 0)
            throw new ValidationException("annualTurnover", "Annual turnover exceeds maximum.");
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("National ID  : " + nationalId);
        System.out.println("Occupation   : " + occupation);
        System.out.println("Business     : " + businessName);
        System.out.println("Biz start    : " + businessStartDate);
        System.out.println("Turnover     : " + annualTurnover);
        System.out.println("Resident     : " + (resident ? "YES" : "NO"));
    }
}