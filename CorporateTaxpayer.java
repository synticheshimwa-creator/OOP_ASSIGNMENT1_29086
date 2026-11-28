package com.auca.corporatetaxpayer;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CorporateTaxpayer extends RegisteredTaxpayer {

    private String companyRegistrationNo;
    private String legalName;
    private LocalDate incorporationDate;
    private String businessSector;
    private String authorizedRepresentative;
    private BigDecimal annualTurnover;

    public CorporateTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice, String companyRegistrationNo, String legalName, LocalDate incorporationDate, String businessSector, String authorizedRepresentative, BigDecimal annualTurnover) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.companyRegistrationNo = companyRegistrationNo;
        this.legalName = legalName;
        this.incorporationDate = incorporationDate;
        this.businessSector = businessSector;
        this.authorizedRepresentative = authorizedRepresentative;
        this.annualTurnover = annualTurnover;
    }

    public String getCompanyRegistrationNo() { return companyRegistrationNo; }
    public void setCompanyRegistrationNo(String v) { this.companyRegistrationNo = v; }
    public String getLegalName() { return legalName; }
    public void setLegalName(String v) { this.legalName = v; }
    public LocalDate getIncorporationDate() { return incorporationDate; }
    public void setIncorporationDate(LocalDate v) { this.incorporationDate = v; }
    public String getBusinessSector() { return businessSector; }
    public void setBusinessSector(String v) { this.businessSector = v; }
    public String getAuthorizedRepresentative() { return authorizedRepresentative; }
    public void setAuthorizedRepresentative(String v) { this.authorizedRepresentative = v; }
    public BigDecimal getAnnualTurnover() { return annualTurnover; }
    public void setAnnualTurnover(BigDecimal v) { this.annualTurnover = v; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (companyRegistrationNo == null || !companyRegistrationNo.matches("^[A-Z0-9-]{5,30}$"))
            throw new ValidationException("companyRegistrationNo",
                    "Company registration number must be 5-30 uppercase letters/digits/hyphens.");
        if (legalName == null || legalName.trim().length() < 3 || legalName.trim().length() > 120)
            throw new ValidationException("legalName", "Legal name must be 3-120 characters.");
        if (incorporationDate == null)
            throw new ValidationException("incorporationDate", "Incorporation date is required.");
        if (!incorporationDate.isBefore(getRegistrationDate()))
            throw new ValidationException("incorporationDate",
                    "Incorporation date must strictly precede registration date.");
        if (businessSector == null || businessSector.trim().isEmpty())
            throw new ValidationException("businessSector", "Business sector is required.");
        if (authorizedRepresentative == null || authorizedRepresentative.trim().isEmpty())
            throw new ValidationException("authorizedRepresentative", "Authorized representative is required.");
        if (annualTurnover == null || annualTurnover.signum() < 0)
            throw new ValidationException("annualTurnover", "Annual turnover must be >= 0.");
        if (annualTurnover.scale() > 2)
            throw new ValidationException("annualTurnover", "Annual turnover max 2 decimal places.");
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("Company reg  : " + companyRegistrationNo);
        System.out.println("Legal name   : " + legalName);
        System.out.println("Incorporated : " + incorporationDate);
        System.out.println("Biz sector   : " + businessSector);
        System.out.println("Representative: " + authorizedRepresentative);
        System.out.println("Turnover     : " + annualTurnover);
    }
}
