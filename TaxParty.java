package com.auca.abstracts;
import com.auca.exceptions.ValidationException;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public abstract class TaxParty implements Identifiable, Validatable {

    private String partyId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;

    protected TaxParty(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth) {
        this.partyId = partyId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
    }

    public String getPartyId() { return partyId; }
    public void setPartyId(String v) { this.partyId = v; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String v) { this.firstName = v; }
    public String getLastName() { return lastName; }
    public void setLastName(String v) { this.lastName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String v) { this.phoneNumber = v; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate v) { this.dateOfBirth = v; }

    @Override public String getId() { return partyId; }
    @Override public String getDisplayName() { return firstName + " " + lastName + " (" + partyId + ")"; }
    @Override public boolean isActive() { return true; }

    @Override
    public void validate() throws ValidationException {
        if (partyId == null || partyId.trim().length() < 4 || partyId.trim().length() > 30)
            throw new ValidationException("partyId", "Party ID must be 4-30 characters.");
        if (firstName == null || firstName.trim().length() < 2 || firstName.trim().length() > 60)
            throw new ValidationException("firstName", "First name must be 2-60 characters.");
        if (lastName == null || lastName.trim().length() < 2 || lastName.trim().length() > 60)
            throw new ValidationException("lastName", "Last name must be 2-60 characters.");
        if (email == null || email.length() > 120 || !email.matches("\"^.+@.+\\\\..+$"))
            throw new ValidationException("email", "Email is invalid or too long.");
        if (phoneNumber == null || !phoneNumber.matches("^\\+?\\d{10,15}$"))
            throw new ValidationException("phoneNumber", "Phone must be 10-15 digits with optional +.");
        if (dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.now()))
            throw new ValidationException("dateOfBirth", "Date of birth must be in the past.");
    }

    @Override
    public String getSummary() {
        return partyId + " | " + firstName + " " + lastName + " | " + email;
    }

    @Override
    public void printDetails() {
        System.out.println("--- " + getClass().getSimpleName() + " ---");
        System.out.println("Party ID   : " + partyId);
        System.out.println("Name       : " + firstName + " " + lastName);
        System.out.println("Email      : " + email);
        System.out.println("Phone      : " + phoneNumber);
        System.out.println("DOB        : " + dateOfBirth);
    }

    public static LocalDate parseDate(String field, String raw) throws ValidationException {
        if (raw == null || raw.trim().isEmpty())
            throw new ValidationException(field, field + " is required (YYYY-MM-DD).");
        try {
            return LocalDate.parse(raw.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field, field + " must be a strict YYYY-MM-DD date.");
        }
    }
}
