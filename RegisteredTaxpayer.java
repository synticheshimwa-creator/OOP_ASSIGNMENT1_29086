package com.auca.abstracts;
import com.auca.exceptions.ValidationException;

import java.time.LocalDate;

public abstract class RegisteredTaxpayer extends TaxParty {

    private String tin;
    private LocalDate registrationDate;
    private String taxpayerStatus;
    private String district;
    private String sector;
    private String taxOffice;

    protected RegisteredTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth, String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.tin = tin;
        this.registrationDate = registrationDate;
        this.taxpayerStatus = taxpayerStatus;
        this.district = district;
        this.sector = sector;
        this.taxOffice = taxOffice;
    }

    public String getTin() { return tin; }
    public void setTin(String v) { this.tin = v; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate v) { this.registrationDate = v; }
    public String getTaxpayerStatus() { return taxpayerStatus; }
    public void setTaxpayerStatus(String v) { this.taxpayerStatus = v; }
    public String getDistrict() { return district; }
    public void setDistrict(String v) { this.district = v; }
    public String getSector() { return sector; }
    public void setSector(String v) { this.sector = v; }
    public String getTaxOffice() { return taxOffice; }
    public void setTaxOffice(String v) { this.taxOffice = v; }

    @Override
    public void validate() throws ValidationException {
        super.validate();
        if (tin == null || !tin.matches("\\d{9}"))
            throw new ValidationException("tin", "TIN must be exactly 9 digits.");
        if (registrationDate == null)
            throw new ValidationException("registrationDate", "Registration date is required.");
        if (getDateOfBirth() != null && !getDateOfBirth().isBefore(registrationDate))
            throw new ValidationException("registrationDate", "Date of birth must precede registration date.");
        if (registrationDate.isAfter(LocalDate.now()))
            throw new ValidationException("registrationDate", "Registration date cannot be in the future.");
        if (taxpayerStatus == null ||
                !(taxpayerStatus.equals("ACTIVE") || taxpayerStatus.equals("SUSPENDED")
                        || taxpayerStatus.equals("DEREGISTERED")))
            throw new ValidationException("taxpayerStatus", "Status must be ACTIVE, SUSPENDED or DEREGISTERED.");
        if (district == null || district.trim().isEmpty())
            throw new ValidationException("district", "District is required.");
        if (sector == null || sector.trim().isEmpty())
            throw new ValidationException("sector", "Sector is required.");
        if (taxOffice == null || taxOffice.trim().isEmpty())
            throw new ValidationException("taxOffice", "Tax office is required.");
    }

    @Override
    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(taxpayerStatus);
    }

    @Override
    public void printDetails() {
        super.printDetails();
        System.out.println("TIN         : " + tin);
        System.out.println("Registered  : " + registrationDate);
        System.out.println("Status      : " + taxpayerStatus);
        System.out.println("District    : " + district);
        System.out.println("Sector      : " + sector);
        System.out.println("Tax office  : " + taxOffice);
    }
}