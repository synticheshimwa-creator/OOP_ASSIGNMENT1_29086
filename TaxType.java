package com.auca.taxtype;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;

import java.math.BigDecimal;

public class TaxType implements Identifiable, Validatable {

    private String taxTypeId;
    private String taxCode;
    private String taxName;
    private BigDecimal rate;
    private String filingFrequency;
    private boolean active;

    public TaxType(String taxTypeId, String taxCode, String taxName, BigDecimal rate, String filingFrequency, boolean active) {
        this.taxTypeId = taxTypeId;
        this.taxCode = taxCode;
        this.taxName = taxName;
        this.rate = rate;
        this.filingFrequency = filingFrequency;
        this.active = active;
    }

    public String getTaxTypeId() { return taxTypeId; }
    public void setTaxTypeId(String v) { this.taxTypeId = v; }
    public String getTaxCode() { return taxCode; }
    public void setTaxCode(String v) { this.taxCode = v; }
    public String getTaxName() { return taxName; }
    public void setTaxName(String v) { this.taxName = v; }
    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal v) { this.rate = v; }
    public String getFilingFrequency() { return filingFrequency; }
    public void setFilingFrequency(String v) { this.filingFrequency = v; }
    public void setActive(boolean v) { this.active = v; }

    @Override public String getId() { return taxTypeId; }
    @Override public boolean isActive() { return active; }
    @Override public String getDisplayName() { return taxName + " (" + taxCode + ")"; }

    @Override
    public void validate() throws ValidationException {
        if (taxTypeId == null || taxTypeId.trim().isEmpty())
            throw new ValidationException("taxTypeId", "Tax type ID is required.");
        if (taxCode == null || taxCode.trim().isEmpty())
            throw new ValidationException("taxCode", "Tax code is required.");
        if (taxName == null || taxName.trim().isEmpty())
            throw new ValidationException("taxName", "Tax name is required.");
        if (rate == null)
            throw new ValidationException("rate", "Rate is required.");
        if (rate.signum() < 0 || rate.compareTo(new BigDecimal("100")) > 0)
            throw new ValidationException("rate", "Rate must be between 0 and 100 inclusive.");
        if (filingFrequency == null ||
                !(filingFrequency.equals("MONTHLY") || filingFrequency.equals("QUARTERLY")
                        || filingFrequency.equals("ANNUAL")))
            throw new ValidationException("filingFrequency",
                    "Filing frequency must be MONTHLY, QUARTERLY or ANNUAL.");
    }

    @Override
    public String getSummary() {
        return String.format("TaxType %s | rate=%s%% | %s | %s",
                taxCode, rate, filingFrequency, active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxType ---");
        System.out.println("Tax type ID: " + taxTypeId);
        System.out.println("Code       : " + taxCode);
        System.out.println("Name       : " + taxName);
        System.out.println("Rate       : " + rate + "%");
        System.out.println("Frequency  : " + filingFrequency);
        System.out.println("Active     : " + (active ? "YES" : "NO"));
    }
}