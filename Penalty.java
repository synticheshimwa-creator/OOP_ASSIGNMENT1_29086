package com.auca.penalty;
import com.auca.exceptions.DuplicateRecordException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxobligation.TaxObligation;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Penalty implements Identifiable, Validatable {

    private String penaltyId;
    private TaxObligation obligation;
    private String penaltyType;
    private BigDecimal baseAmount;
    private BigDecimal penaltyRate;
    private BigDecimal penaltyAmount;

    public Penalty(String penaltyId, TaxObligation obligation, String penaltyType, BigDecimal baseAmount, BigDecimal penaltyRate) {
        this.penaltyId = penaltyId;
        this.obligation = obligation;
        this.penaltyType = penaltyType;
        this.baseAmount = baseAmount;
        this.penaltyRate = penaltyRate;
        this.penaltyAmount = computeAmount();
    }

    private BigDecimal computeAmount() {
        if (baseAmount == null || penaltyRate == null) return BigDecimal.ZERO;
        return baseAmount.multiply(penaltyRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public String getPenaltyId() { return penaltyId; }
    public TaxObligation getObligation() { return obligation; }
    public String getPenaltyType() { return penaltyType; }
    public BigDecimal getBaseAmount() { return baseAmount; }
    public BigDecimal getPenaltyRate() { return penaltyRate; }
    public BigDecimal getPenaltyAmount() { return penaltyAmount; }

    @Override public String getId() { return penaltyId; }
    @Override public boolean isActive() { return true; }
    @Override public String getDisplayName() { return "Penalty " + penaltyId; }

    @Override
    public void validate() throws ValidationException {
        if (penaltyId == null || penaltyId.trim().isEmpty())
            throw new ValidationException("penaltyId", "Penalty ID is required.");
        if (obligation == null)
            throw new ValidationException("obligation", "Obligation is required.");
        if (penaltyType == null || penaltyType.trim().isEmpty())
            throw new ValidationException("penaltyType", "Penalty type is required.");
        if (baseAmount == null || baseAmount.signum() < 0)
            throw new ValidationException("baseAmount", "Base amount must be >= 0.");
        if (penaltyRate == null || penaltyRate.signum() < 0)
            throw new ValidationException("penaltyRate", "Penalty rate must be >= 0.");
    }

    public void checkUnique(Penalty[] existing, int count) throws DuplicateRecordException {
        for (int i = 0; i < count; i++) {
            if (existing[i] == null) continue;
            if (existing[i].getObligation().getObligationId()
                    .equalsIgnoreCase(getObligation().getObligationId())
                    && existing[i].getPenaltyType().equalsIgnoreCase(getPenaltyType()))
                throw new DuplicateRecordException("penalty (obligation+type)",
                        getObligation().getObligationId() + "/" + getPenaltyType());
        }
    }

    @Override
    public String getSummary() {
        return String.format("Penalty %s | %s | base=%s rate=%s%% -> %s",
                penaltyId, penaltyType, baseAmount, penaltyRate, penaltyAmount);
    }

    @Override
    public void printDetails() {
        System.out.println("--- Penalty ---");
        System.out.println("ID         : " + penaltyId);
        System.out.println("Obligation : " + (obligation == null ? "-" : obligation.getObligationId()));
        System.out.println("Type       : " + penaltyType);
        System.out.println("Base       : " + baseAmount);
        System.out.println("Rate       : " + penaltyRate + "%");
        System.out.println("Penalty    : " + penaltyAmount);
    }
}
