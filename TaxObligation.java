package com.auca.taxobligation;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.InvalidTaxPeriodException;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.taxtype.TaxType;

import java.time.LocalDate;

public class TaxObligation implements Identifiable, Validatable {

    private String obligationId;
    private RegisteredTaxpayer taxpayer;
    private TaxType taxType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate dueDate;


    public TaxObligation(String obligationId, RegisteredTaxpayer taxpayer, TaxType taxType, LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate) {
        this.obligationId = obligationId;
        this.taxpayer = taxpayer;
        this.taxType = taxType;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.dueDate = dueDate;
    }

    public String getObligationId() { return obligationId; }
    public RegisteredTaxpayer getTaxpayer() { return taxpayer; }
    public TaxType getTaxType() { return taxType; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public LocalDate getDueDate() { return dueDate; }

    @Override public String getId() { return obligationId; }
    @Override public boolean isActive() { return true; }
    @Override public String getDisplayName() { return "Obligation " + obligationId; }

    @Override
    public void validate() throws ValidationException {
        if (obligationId == null || obligationId.trim().isEmpty())
            throw new ValidationException("obligationId", "Obligation ID is required.");
        if (taxpayer == null)
            throw new ValidationException("taxpayer", "Taxpayer is required.");
        if (taxType == null)
            throw new ValidationException("taxType", "Tax type is required.");
        if (!taxpayer.isActive())
            throw new ValidationException("taxpayer", "Taxpayer must be active.");
        if (!taxType.isActive())
            throw new ValidationException("taxType", "Tax type must be active.");
        if (periodStart == null || periodEnd == null || dueDate == null)
            throw new ValidationException("period", "All period and due dates are required.");
        if (periodStart.isAfter(periodEnd))
            throw new ValidationException("periodStart", "Period start must be on or before period end.");
        if (dueDate.isBefore(periodEnd))
            throw new ValidationException("dueDate", "Due date must not precede period end.");
    }

    public void checkOverlap(TaxObligation[] existing, int count) throws InvalidTaxPeriodException {
        for (int i = 0; i < count; i++) {
            TaxObligation other = existing[i];
            if (other == null || other == this) continue;
            if (!other.getTaxpayer().getTin().equals(getTaxpayer().getTin())) continue;
            if (!other.getTaxType().getTaxCode().equals(getTaxType().getTaxCode())) continue;
            boolean overlaps = !(getPeriodEnd().isBefore(other.getPeriodStart())
                    || getPeriodStart().isAfter(other.getPeriodEnd()));
            if (overlaps)
                throw new InvalidTaxPeriodException(
                        "Overlapping obligation: " + other.getObligationId()
                                + " already covers " + other.getPeriodStart()
                                + ".." + other.getPeriodEnd());
        }
    }

    @Override
    public String getSummary() {
        return String.format("Obligation %s | TIN=%s | %s | %s..%s | due %s",
                obligationId, taxpayer.getTin(), taxType.getTaxCode(),
                periodStart, periodEnd, dueDate);
    }

    @Override
    public void printDetails() {
        System.out.println("--- TaxObligation ---");
        System.out.println("ID        : " + obligationId);
        System.out.println("Taxpayer  : " + taxpayer.getDisplayName() + " / TIN " + taxpayer.getTin());
        System.out.println("Tax type  : " + taxType.getDisplayName());
        System.out.println("Period    : " + periodStart + " -> " + periodEnd);
        System.out.println("Due date  : " + dueDate);
    }
}