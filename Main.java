package com.auca.main;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.abstracts.TaxParty;
import com.auca.corporatetaxpayer.CorporateTaxpayer;
import com.auca.exceptions.*;
import com.auca.individualtaxpayer.IndividualTaxpayer;
import com.auca.interfaces.Identifiable;
import com.auca.penalty.Penalty;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxassessment.TaxAssessment;
import com.auca.taxclearance.TaxClearance;
import com.auca.taxdeclaration.TaxDeclaration;
import com.auca.taxobligation.TaxObligation;
import com.auca.taxpayment.TaxPayment;
import com.auca.taxrefund.TaxRefund;
import com.auca.taxtype.TaxType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    // ---- Fixed-size typed arrays (Section 8: no collections) ----
    private static final IndividualTaxpayer[] individuals = new IndividualTaxpayer[100];
    private static final CorporateTaxpayer[] corporates = new CorporateTaxpayer[100];
    private static final RevenueOfficer[] officers = new RevenueOfficer[50];
    private static final TaxType[] taxTypes = new TaxType[50];
    private static final TaxObligation[] obligations = new TaxObligation[200];
    private static final TaxDeclaration[] declarations = new TaxDeclaration[200];
    private static final TaxAssessment[] assessments = new TaxAssessment[200];
    private static final TaxPayment[] payments = new TaxPayment[300];
    private static final Penalty[] penalties = new Penalty[100];
    private static final TaxRefund[] refunds = new TaxRefund[100];
    private static final TaxClearance[] clearances = new TaxClearance[100];

    private static int individualCount = 0, corporateCount = 0, officerCount = 0,
            taxTypeCount = 0, obligationCount = 0, declarationCount = 0,
            assessmentCount = 0, paymentCount = 0, penaltyCount = 0,
            refundCount = 0, clearanceCount = 0;

    public static void main(String[] args) {
        System.out.println("TAX ADMINISTRATION MANAGEMENT SYSTEM (TAMS)");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine("Select option: ");
            try {
                switch (choice) {
                    case "1" -> registerIndividual();
                    case "2" -> registerCorporate();
                    case "3" -> registerOfficer();
                    case "4" -> registerTaxType();
                    case "5" -> createObligation();
                    case "6" -> fileDeclaration();
                    case "7" -> assessDeclaration();
                    case "8" -> confirmAssessment();
                    case "9" -> viewAllRecords();
                    case "10" -> viewDeclarationHistory();
                    case "11" -> viewAssessmentHistory();
                    case "12" -> recordPayment();
                    case "13" -> recordPenalty();
                    case "14" -> requestOrApproveRefund();
                    case "15" -> requestOrIssueClearance();
                    case "16" -> searchByIdOrTin();
                    case "17" -> updateEligibleRecord();
                    case "18" -> viewTaxpayerStatement();
                    case "19" -> viewOutstandingBalances();
                    case "20" -> viewTaxReports();
                    case "21" -> demonstratePolymorphism();
                    case "0" -> running = false;
                    default -> System.out.println("! Invalid option.");
                }
            } catch (RuntimeException e) {
                // Safety net: no user-facing stack trace, no crash
                System.out.println("! Unexpected error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println("\nTAX ADMINISTRATION MANAGEMENT");
        System.out.println("1  Register Individual Taxpayer");
        System.out.println("2  Register Corporate Taxpayer");
        System.out.println("3  Register Revenue Officer");
        System.out.println("4  Register Tax Type");
        System.out.println("5  Create Tax Obligation");
        System.out.println("6  File Tax Declaration");
        System.out.println("7  Assess Declaration");
        System.out.println("8  Confirm Assessment");
        System.out.println("9  View All Records");
        System.out.println("10 View Declaration History");
        System.out.println("11 View Assessment History");
        System.out.println("12 Record Tax Payment");
        System.out.println("13 Calculate / Record Penalty");
        System.out.println("14 Request / Approve Refund");
        System.out.println("15 Request / Issue Tax Clearance");
        System.out.println("16 Search Record by ID / TIN");
        System.out.println("17 Update Eligible Record");
        System.out.println("18 View Taxpayer Statement");
        System.out.println("19 View Outstanding Balances");
        System.out.println("20 View Tax Reports");
        System.out.println("21 Demonstrate Polymorphism");
        System.out.println("0  Exit");
    }

    // ============================================================
    // Read helpers — always nextLine() + parse
    // ============================================================
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine();
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt).trim()); }
            catch (NumberFormatException e) { System.out.println("! Invalid integer. Try again."); }
        }
    }

    private static BigDecimal readMoney(String prompt) {
        while (true) {
            try { return new BigDecimal(readLine(prompt).trim()); }
            catch (NumberFormatException e) { System.out.println("! Invalid amount. Try again."); }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            try { return LocalDate.parse(readLine(prompt).trim()); }
            catch (DateTimeParseException e) {
                System.out.println("! Invalid date: use YYYY-MM-DD.");
            }
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt).trim().toUpperCase();
            if (s.equals("YES") || s.equals("Y")) return true;
            if (s.equals("NO") || s.equals("N")) return false;
            System.out.println("! Enter YES or NO.");
        }
    }

    // ============================================================
    // 1 — Register Individual Taxpayer
    // ============================================================
    private static void registerIndividual() {
        System.out.println("\n+------ REGISTER INDIVIDUAL TAXPAYER ------+");
        String partyId  = readLine("Party ID [String, unique, 4-30] : ");
        String firstName= readLine("First name [String, 2-60]       : ");
        String lastName = readLine("Last name  [String, 2-60]       : ");
        String email    = readLine("Email [valid email]             : ");
        String phone    = readLine("Phone [10-15 digits]            : ");
        LocalDate dob;
        try { dob = TaxParty.parseDate("dateOfBirth", readLine("Date of birth [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }

        String tin = readLine("TIN [exactly 9 digits]   : ");
        LocalDate regDate;
        try { regDate = TaxParty.parseDate("registrationDate", readLine("Registration date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        String status    = readLine("Status [ACTIVE/SUSPENDED/DEREGISTERED] : ");
        String district  = readLine("District : ");
        String sector    = readLine("Sector   : ");
        String taxOffice = readLine("Tax office : ");

        String nationalId = readLine("National ID [exactly 16 digits] : ");
        String occupation = readLine("Occupation : ");
        String businessName = readLine("Business name : ");
        LocalDate startDate;
        try { startDate = TaxParty.parseDate("businessStartDate", readLine("Business start date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        BigDecimal turnover = readMoney("Annual turnover : ");
        boolean resident = readYesNo("Resident [YES/NO] : ");

        IndividualTaxpayer p = new IndividualTaxpayer(partyId, firstName, lastName, email, phone, dob,
                tin, regDate, status, district, sector, taxOffice,
                nationalId, occupation, businessName, startDate, turnover, resident);

        try {
            p.validate();
            ensureUniqueTin(tin);
            ensureUniqueNationalId(nationalId);
            ensureUniquePartyId(partyId);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (DuplicateRecordException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (individualCount >= individuals.length) { System.out.println("! Capacity reached."); return; }
        individuals[individualCount++] = p;
        System.out.println("✓ Individual taxpayer registered: " + p.getDisplayName());
    }

    // ============================================================
    // 2 — Register Corporate Taxpayer
    // ============================================================
    private static void registerCorporate() {
        System.out.println("\n+------ REGISTER CORPORATE TAXPAYER ------+");
        String partyId  = readLine("Party ID : ");
        String firstName= readLine("Contact first name : ");
        String lastName = readLine("Contact last name  : ");
        String email    = readLine("Email : ");
        String phone    = readLine("Phone : ");
        LocalDate dob;
        try { dob = TaxParty.parseDate("dateOfBirth", readLine("Contact DOB [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        String tin = readLine("TIN [9 digits] : ");
        LocalDate regDate;
        try { regDate = TaxParty.parseDate("registrationDate", readLine("Registration date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        String status    = readLine("Status [ACTIVE/SUSPENDED/DEREGISTERED] : ");
        String district  = readLine("District : ");
        String sector    = readLine("Sector   : ");
        String taxOffice = readLine("Tax office : ");
        String companyNo = readLine("Company reg no [5-30 A-Z0-9-] : ");
        String legalName = readLine("Legal name [3-120] : ");
        LocalDate incorp;
        try { incorp = TaxParty.parseDate("incorporationDate", readLine("Incorporation date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        String bizSector = readLine("Business sector : ");
        String representative = readLine("Authorized representative : ");
        BigDecimal turnover = readMoney("Annual turnover : ");

        CorporateTaxpayer c = new CorporateTaxpayer(partyId, firstName, lastName, email, phone, dob,
                tin, regDate, status, district, sector, taxOffice,
                companyNo, legalName, incorp, bizSector, representative, turnover);
        try {
            c.validate();
            ensureUniqueTin(tin);
            ensureUniqueCompanyNo(companyNo);
            ensureUniquePartyId(partyId);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (DuplicateRecordException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (corporateCount >= corporates.length) { System.out.println("! Capacity reached."); return; }
        corporates[corporateCount++] = c;
        System.out.println("✓ Corporate taxpayer registered: " + c.getDisplayName());
    }

    // ============================================================
    // 3 — Register Revenue Officer
    // ============================================================
    private static void registerOfficer() {
        System.out.println("\n+------ REGISTER REVENUE OFFICER ------+");
        String partyId  = readLine("Party ID : ");
        String firstName= readLine("First name : ");
        String lastName = readLine("Last name  : ");
        String email    = readLine("Email : ");
        String phone    = readLine("Phone : ");
        LocalDate dob;
        try { dob = TaxParty.parseDate("dateOfBirth", readLine("Date of birth [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        String staffNumber = readLine("Staff number : ");
        String department  = readLine("Department : ");
        String role        = readLine("Role : ");
        LocalDate hireDate;
        try { hireDate = TaxParty.parseDate("hireDate", readLine("Hire date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        BigDecimal limit = readMoney("Approval limit : ");
        boolean active = readYesNo("Active [YES/NO] : ");

        RevenueOfficer o = new RevenueOfficer(partyId, firstName, lastName, email, phone, dob,
                staffNumber, department, role, hireDate, limit, active);
        try {
            o.validate();
            ensureUniqueStaffNumber(staffNumber);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (DuplicateRecordException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (officerCount >= officers.length) { System.out.println("! Capacity reached."); return; }
        officers[officerCount++] = o;
        System.out.println("✓ Officer registered: " + o.getDisplayName());
    }

    // ============================================================
    // 4 — Register Tax Type
    // ============================================================
    private static void registerTaxType() {
        System.out.println("\n+------ REGISTER TAX TYPE ------+");
        String id   = readLine("Tax type ID : ");
        String code = readLine("Tax code    : ");
        String name = readLine("Tax name    : ");
        BigDecimal rate = readMoney("Rate [0-100]: ");
        String freq = readLine("Filing frequency [MONTHLY/QUARTERLY/ANNUAL] : ");
        boolean active = readYesNo("Active [YES/NO] : ");

        TaxType t = new TaxType(id, code, name, rate, freq, active);
        try { t.validate(); ensureUniqueTaxCode(code); }
        catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (DuplicateRecordException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (taxTypeCount >= taxTypes.length) { System.out.println("! Capacity reached."); return; }
        taxTypes[taxTypeCount++] = t;
        System.out.println("✓ Tax type registered: " + t.getDisplayName());
    }

    // ============================================================
    // 5 — Create Tax Obligation
    // ============================================================
    private static void createObligation() {
        System.out.println("\n+------ CREATE TAX OBLIGATION ------+");
        RegisteredTaxpayer tp = selectTaxpayer();
        if (tp == null) return;
        TaxType tt = selectTaxType();
        if (tt == null) return;
        String id = readLine("Obligation ID : ");
        LocalDate ps, pe, due;
        try {
            ps = TaxParty.parseDate("periodStart", readLine("Period start [YYYY-MM-DD] : "));
            pe = TaxParty.parseDate("periodEnd",   readLine("Period end   [YYYY-MM-DD] : "));
            due = TaxParty.parseDate("dueDate",    readLine("Due date     [YYYY-MM-DD] : "));
        } catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }

        TaxObligation o = new TaxObligation(id, tp, tt, ps, pe, due);
        try {
            o.validate();
            o.checkOverlap(obligations, obligationCount);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (InvalidTaxPeriodException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (obligationCount >= obligations.length) { System.out.println("! Capacity reached."); return; }
        obligations[obligationCount++] = o;
        System.out.println("✓ Obligation created: " + o.getDisplayName());
    }

    // ============================================================
    // 6 — File Tax Declaration
    // ============================================================
    private static void fileDeclaration() {
        System.out.println("\n+------ FILE TAX DECLARATION ------+");
        TaxObligation ob = selectObligation();
        if (ob == null) return;
        // Reject if there is already an active declaration
        for (int i = 0; i < declarationCount; i++)
            if (declarations[i] != null
                    && declarations[i].getObligation().getObligationId().equalsIgnoreCase(ob.getObligationId())
                    && !"REJECTED".equalsIgnoreCase(declarations[i].getStatus())) {
                System.out.println("! An active declaration already exists for this obligation.");
                return;
            }
        String id = readLine("Declaration ID : ");
        LocalDate filed;
        try { filed = TaxParty.parseDate("filingDate", readLine("Filing date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        BigDecimal taxable = readMoney("Taxable amount : ");
        BigDecimal declaredTax = readMoney("Declared tax   : ");

        TaxDeclaration d = new TaxDeclaration(id, ob, filed, taxable, declaredTax, "FILED");
        try {
            d.validate();
            d.checkTaxCalculation();
            d.markLateIfApplicable();
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (InvalidTaxCalculationException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (declarationCount >= declarations.length) { System.out.println("! Capacity reached."); return; }
        declarations[declarationCount++] = d;
        System.out.println("✓ Declaration filed: " + d.getDisplayName() + " status=" + d.getStatus());
    }

    // ============================================================
    // 7 — Assess Declaration
    // ============================================================
    private static void assessDeclaration() {
        System.out.println("\n+------ ASSESS DECLARATION ------+");
        TaxDeclaration d = selectDeclaration();
        if (d == null) return;
        if ("REJECTED".equalsIgnoreCase(d.getStatus())) {
            System.out.println("! A rejected declaration cannot be assessed.");
            return;
        }
        String id = readLine("Assessment ID : ");
        BigDecimal assessed = readMoney("Assessed tax : ");
        BigDecimal adjustment = readMoney("Adjustment (+/-) : ");
        LocalDate today = LocalDate.now();

        TaxAssessment a = new TaxAssessment(id, d, assessed, adjustment, today, "DRAFT");
        try {
            a.validate();
            a.checkTotal();
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (InvalidTaxCalculationException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (assessmentCount >= assessments.length) { System.out.println("! Capacity reached."); return; }
        assessments[assessmentCount++] = a;
        System.out.println("✓ Assessment created: " + a.getDisplayName() + " total=" + a.total());
    }

    // ============================================================
    // 8 — Confirm Assessment
    // ============================================================
    private static void confirmAssessment() {
        System.out.println("\n+------ CONFIRM ASSESSMENT ------+");
        TaxAssessment a = selectAssessment();
        if (a == null) return;
        try {
            a.transitionTo("CONFIRMED");
            System.out.println("✓ Assessment confirmed: " + a.getDisplayName());
        } catch (InvalidStatusTransitionException e) {
            System.out.println("! " + e.getMessage());
        }
    }

    // ============================================================
    // 9 — View All Records
    // ============================================================
    private static void viewAllRecords() {
        System.out.println("\n--- ALL RECORDS ---");
        System.out.println("Individuals: " + individualCount);
        for (int i = 0; i < individualCount; i++) System.out.println("  " + individuals[i].getSummary());
        System.out.println("Corporates : " + corporateCount);
        for (int i = 0; i < corporateCount; i++)  System.out.println("  " + corporates[i].getSummary());
        System.out.println("Officers   : " + officerCount);
        for (int i = 0; i < officerCount; i++)    System.out.println("  " + officers[i].getSummary());
        System.out.println("TaxTypes   : " + taxTypeCount);
        for (int i = 0; i < taxTypeCount; i++)    System.out.println("  " + taxTypes[i].getSummary());
        System.out.println("Obligations: " + obligationCount);
        for (int i = 0; i < obligationCount; i++) System.out.println("  " + obligations[i].getSummary());
        System.out.println("Declarations: " + declarationCount);
        for (int i = 0; i < declarationCount; i++) System.out.println("  " + declarations[i].getSummary());
        System.out.println("Assessments: " + assessmentCount);
        for (int i = 0; i < assessmentCount; i++) System.out.println("  " + assessments[i].getSummary());
        System.out.println("Payments   : " + paymentCount);
        for (int i = 0; i < paymentCount; i++)    System.out.println("  " + payments[i].getSummary());
        System.out.println("Penalties  : " + penaltyCount);
        for (int i = 0; i < penaltyCount; i++)    System.out.println("  " + penalties[i].getSummary());
        System.out.println("Refunds    : " + refundCount);
        for (int i = 0; i < refundCount; i++)     System.out.println("  " + refunds[i].getSummary());
        System.out.println("Clearances : " + clearanceCount);
        for (int i = 0; i < clearanceCount; i++)  System.out.println("  " + clearances[i].getSummary());
    }

    // ============================================================
    // 10, 11 — History views
    // ============================================================
    private static void viewDeclarationHistory() {
        System.out.println("\n--- DECLARATION HISTORY ---");
        for (int i = 0; i < declarationCount; i++) declarations[i].printDetails();
    }

    private static void viewAssessmentHistory() {
        System.out.println("\n--- ASSESSMENT HISTORY ---");
        for (int i = 0; i < assessmentCount; i++) assessments[i].printDetails();
    }

    // ============================================================
    // 12 — Record Payment
    // ============================================================
    private static void recordPayment() {
        System.out.println("\n+------ RECORD TAX PAYMENT ------+");
        TaxAssessment a = selectAssessment();
        if (a == null) return;
        String id = readLine("Payment ID : ");
        String ref = readLine("Payment reference : ");
        BigDecimal amount = readMoney("Amount : ");
        LocalDate date;
        try { date = TaxParty.parseDate("paymentDate", readLine("Payment date [YYYY-MM-DD] : ")); }
        catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
        String method = readLine("Method [CASH/CARD/BANK_TRANSFER/MOBILE_MONEY] : ");

        TaxPayment p = new TaxPayment(id, a, ref, amount, date, method);
        try {
            p.validate();
            p.checkAssessmentConfirmed();
            p.checkReferenceUnique(payments, paymentCount);
            BigDecimal outstanding = outstandingFor(a);
            p.checkOutstanding(outstanding);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (PrerequisiteMissingException | DuplicateRecordException | OverpaymentException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (paymentCount >= payments.length) { System.out.println("! Capacity reached."); return; }
        payments[paymentCount++] = p;
        System.out.println("✓ Payment recorded: " + p.getSummary());
    }

    // ============================================================
    // 13 — Record Penalty
    // ============================================================
    private static void recordPenalty() {
        System.out.println("\n+------ CALCULATE / RECORD PENALTY ------+");
        TaxObligation ob = selectObligation();
        if (ob == null) return;
        String id = readLine("Penalty ID : ");
        String type = readLine("Penalty type (e.g. LATE_FILING) : ");
        BigDecimal base = readMoney("Base amount : ");
        BigDecimal rate = readMoney("Penalty rate (e.g. 5) : ");

        Penalty p = new Penalty(id, ob, type, base, rate);
        try {
            p.validate();
            p.checkUnique(penalties, penaltyCount);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
        } catch (DuplicateRecordException e) {
            System.out.println("! " + e.getMessage()); return;
        }
        if (penaltyCount >= penalties.length) { System.out.println("! Capacity reached."); return; }
        penalties[penaltyCount++] = p;
        System.out.println("✓ Penalty recorded: " + p.getSummary());
    }

    // ============================================================
    // 14 — Request / Approve Refund
    // ============================================================
    private static void requestOrApproveRefund() {
        System.out.println("\n+------ REFUND ------+");
        System.out.println("1 Request new refund   2 Approve existing refund   0 Cancel");
        String c = readLine("Select: ");
        if (c.equals("0")) return;
        if (c.equals("1")) {
            RegisteredTaxpayer tp = selectTaxpayer();
            if (tp == null) return;
            TaxAssessment a = selectAssessment();
            if (a == null) return;
            String id = readLine("Refund ID : ");
            BigDecimal amount = readMoney("Requested amount : ");
            LocalDate today = LocalDate.now();
            TaxRefund r = new TaxRefund(id, tp, a, amount, today, "PENDING");
            try {
                r.validate();
                // Overpayment = confirmed payments - total
                BigDecimal paid = paidFor(a);
                BigDecimal overpay = paid.subtract(a.total());
                r.checkOverpayment(overpay);
                r.checkNoDuplicatePending(refunds, refundCount);
            } catch (ValidationException e) {
                System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
            } catch (OverpaymentException | DuplicateRecordException e) {
                System.out.println("! " + e.getMessage()); return;
            }
            if (refundCount >= refunds.length) { System.out.println("! Capacity reached."); return; }
            refunds[refundCount++] = r;
            System.out.println("✓ Refund requested: " + r.getSummary());
        } else if (c.equals("2")) {
            TaxRefund r = selectRefund();
            if (r == null) return;
            RevenueOfficer off = selectOfficer();
            if (off == null) return;
            try {
                r.approve(off);
                System.out.println("✓ Refund approved.");
            } catch (UnauthorizedApprovalException e) {
                System.out.println("! " + e.getMessage());
            }
        }
    }

    // ============================================================
    // 15 — Request / Issue Tax Clearance
    // ============================================================
    private static void requestOrIssueClearance() {
        System.out.println("\n+------ TAX CLEARANCE ------+");
        System.out.println("1 Request new clearance   2 Approve pending   0 Cancel");
        String c = readLine("Select: ");
        if (c.equals("0")) return;
        if (c.equals("1")) {
            RegisteredTaxpayer tp = selectTaxpayer();
            if (tp == null) return;
            String id = readLine("Clearance ID : ");
            LocalDate reqDate = LocalDate.now();
            LocalDate exp;
            try { exp = TaxParty.parseDate("expiryDate", readLine("Expiry date [YYYY-MM-DD] : ")); }
            catch (ValidationException e) { System.out.println("! " + e.getMessage()); return; }
            TaxClearance cl = new TaxClearance(id, tp, reqDate, exp, "PENDING", null);
            try {
                cl.validate();
            } catch (ValidationException e) {
                System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage()); return;
            }
            if (clearanceCount >= clearances.length) { System.out.println("! Capacity reached."); return; }
            clearances[clearanceCount++] = cl;
            System.out.println("✓ Clearance requested: " + cl.getSummary());
        } else if (c.equals("2")) {
            TaxClearance cl = selectClearance();
            if (cl == null) return;
            RevenueOfficer off = selectOfficer();
            if (off == null) return;
            boolean overdue = hasOverdueObligations(cl.getTaxpayer());
            boolean unresolved = hasUnresolvedDeclarations(cl.getTaxpayer());
            try {
                cl.approve(off, overdue, unresolved);
                System.out.println("✓ Clearance approved.");
            } catch (PrerequisiteMissingException e) {
                System.out.println("! " + e.getMessage());
            }
        }
    }

    // ============================================================
    // 16 — Search by ID / TIN
    // ============================================================
    private static void searchByIdOrTin() {
        String key = readLine("Enter ID or TIN: ").trim();
        try {
            RegisteredTaxpayer tp = findTaxpayerByTinOrId(key);
            if (tp != null) { tp.printDetails(); return; }
            TaxType t = findTaxType(key);
            if (t != null) { t.printDetails(); return; }
            TaxObligation ob = findObligation(key);
            if (ob != null) { ob.printDetails(); return; }
            TaxDeclaration d = findDeclaration(key);
            if (d != null) { d.printDetails(); return; }
            TaxAssessment a = findAssessment(key);
            if (a != null) { a.printDetails(); return; }
            TaxPayment p = findPayment(key);
            if (p != null) { p.printDetails(); return; }
            Penalty pen = findPenalty(key);
            if (pen != null) { pen.printDetails(); return; }
            TaxRefund r = findRefund(key);
            if (r != null) { r.printDetails(); return; }
            TaxClearance cl = findClearance(key);
            if (cl != null) { cl.printDetails(); return; }
            throw new RecordNotFoundException("Record", key);
        } catch (RecordNotFoundException e) {
            System.out.println("! " + e.getMessage());
        }
    }

    // ============================================================
    // 17 — Update Eligible Record
    // ============================================================
    private static void updateEligibleRecord() {
        String key = readLine("Enter ID or TIN to update: ").trim();
        try {
            RegisteredTaxpayer tp = findTaxpayerByTinOrId(key);
            if (tp != null) {
                System.out.println("Current: " + tp.getDisplayName());
                String newDistrict = readLine("New district (leave blank to keep): ");
                if (!newDistrict.trim().isEmpty()) tp.setDistrict(newDistrict.trim());
                String newSector = readLine("New sector (leave blank to keep): ");
                if (!newSector.trim().isEmpty()) tp.setSector(newSector.trim());
                tp.validate();
                System.out.println("✓ Updated.");
                return;
            }
            throw new RecordNotFoundException("Updatable record", key);
        } catch (ValidationException e) {
            System.out.println("! Validation error (" + e.getFieldName() + "): " + e.getMessage());
        } catch (RecordNotFoundException e) {
            System.out.println("! " + e.getMessage());
        }
    }

    // ============================================================
    // 18 — View Taxpayer Statement
    // ============================================================
    private static void viewTaxpayerStatement() {
        RegisteredTaxpayer tp = selectTaxpayer();
        if (tp == null) return;
        tp.printDetails();
        System.out.println("--- Obligations ---");
        for (int i = 0; i < obligationCount; i++) {
            TaxObligation ob = obligations[i];
            if (!ob.getTaxpayer().getTin().equals(tp.getTin())) continue;
            System.out.println("  " + ob.getSummary());
        }
        System.out.println("--- Declarations ---");
        for (int i = 0; i < declarationCount; i++) {
            TaxDeclaration d = declarations[i];
            if (!d.getObligation().getTaxpayer().getTin().equals(tp.getTin())) continue;
            System.out.println("  " + d.getSummary());
        }
        System.out.println("--- Assessments ---");
        for (int i = 0; i < assessmentCount; i++) {
            TaxAssessment a = assessments[i];
            if (!a.getDeclaration().getObligation().getTaxpayer().getTin().equals(tp.getTin())) continue;
            System.out.println("  " + a.getSummary());
        }
        System.out.println("--- Payments ---");
        for (int i = 0; i < paymentCount; i++) {
            TaxPayment p = payments[i];
            if (!p.getAssessment().getDeclaration().getObligation().getTaxpayer().getTin().equals(tp.getTin())) continue;
            System.out.println("  " + p.getSummary());
        }
    }

    // ============================================================
    // 19 — View Outstanding Balances
    // ============================================================
    private static void viewOutstandingBalances() {
        System.out.println("\n--- OUTSTANDING BALANCES ---");
        for (int i = 0; i < assessmentCount; i++) {
            TaxAssessment a = assessments[i];
            if (!"CONFIRMED".equalsIgnoreCase(a.getStatus())) continue;
            BigDecimal outstanding = outstandingFor(a);
            System.out.println("  " + a.getAssessmentId() + " | TIN="
                    + a.getDeclaration().getObligation().getTaxpayer().getTin()
                    + " | outstanding=" + outstanding);
        }
    }

    // ============================================================
    // 20 — View Tax Reports
    // ============================================================
    private static void viewTaxReports() {
        System.out.println("\n--- TAX REPORTS ---");
        BigDecimal totalAssessed = BigDecimal.ZERO;
        for (int i = 0; i < assessmentCount; i++)
            totalAssessed = totalAssessed.add(assessments[i].total());
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (int i = 0; i < paymentCount; i++)
            totalPaid = totalPaid.add(payments[i].getAmount());
        BigDecimal totalPenalty = BigDecimal.ZERO;
        for (int i = 0; i < penaltyCount; i++)
            totalPenalty = totalPenalty.add(penalties[i].getPenaltyAmount());
        System.out.println("Total assessed : " + totalAssessed);
        System.out.println("Total paid     : " + totalPaid);
        System.out.println("Total penalties: " + totalPenalty);
    }

    // ============================================================
    // 21 — Demonstrate Polymorphism
    // ============================================================
    private static void demonstratePolymorphism() {
        System.out.println("\n--- POLYMORPHISM DEMONSTRATION ---");
        TaxParty[] taxParties = new TaxParty[individualCount + corporateCount + officerCount];
        int idx = 0;
        for (int i = 0; i < individualCount; i++) taxParties[idx++] = individuals[i];
        for (int i = 0; i < corporateCount; i++)  taxParties[idx++] = corporates[i];
        for (int i = 0; i < officerCount; i++)    taxParties[idx++] = officers[i];
        for (int i = 0; i < idx; i++) {
            TaxParty p = taxParties[i];
            System.out.println("[" + p.getClass().getSimpleName() + "] " + p.getDisplayName()
                    + " active=" + p.isActive());
        }

        Identifiable[] idents = new Identifiable[
                taxTypeCount + obligationCount + declarationCount + assessmentCount
                        + paymentCount + penaltyCount + refundCount + clearanceCount];
        idx = 0;
        for (int i = 0; i < taxTypeCount; i++)      idents[idx++] = taxTypes[i];
        for (int i = 0; i < obligationCount; i++)   idents[idx++] = obligations[i];
        for (int i = 0; i < declarationCount; i++)  idents[idx++] = declarations[i];
        for (int i = 0; i < assessmentCount; i++)   idents[idx++] = assessments[i];
        for (int i = 0; i < paymentCount; i++)      idents[idx++] = payments[i];
        for (int i = 0; i < penaltyCount; i++)      idents[idx++] = penalties[i];
        for (int i = 0; i < refundCount; i++)       idents[idx++] = refunds[i];
        for (int i = 0; i < clearanceCount; i++)    idents[idx++] = clearances[i];
        System.out.println("\nIdentifiable[] array:");
        for (int i = 0; i < idx; i++)
            System.out.println("  ID=" + idents[i].getId() + " -> " + idents[i].getDisplayName());
    }

    // ============================================================
    // Selection helpers
    // ============================================================
    private static RegisteredTaxpayer selectTaxpayer() {
        int total = individualCount + corporateCount;
        if (total == 0) { System.out.println("! No taxpayer registered."); return null; }
        System.out.println("+--------------- CHOOSE TAXPAYER ---------------+");
        int n = 1;
        for (int i = 0; i < individualCount; i++)
            System.out.println("| " + (n++) + " [Individual] " + individuals[i].getDisplayName()
                    + " / TIN " + individuals[i].getTin());
        for (int i = 0; i < corporateCount; i++)
            System.out.println("| " + (n++) + " [Corporate]  " + corporates[i].getDisplayName()
                    + " / TIN " + corporates[i].getTin());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > total) return null;
        if (pick <= individualCount) return individuals[pick - 1];
        return corporates[pick - 1 - individualCount];
    }

    private static RevenueOfficer selectOfficer() {
        if (officerCount == 0) { System.out.println("! No officer registered."); return null; }
        System.out.println("+--------------- CHOOSE OFFICER ---------------+");
        for (int i = 0; i < officerCount; i++)
            System.out.println("| " + (i + 1) + " " + officers[i].getDisplayName());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > officerCount) return null;
        return officers[pick - 1];
    }

    private static TaxType selectTaxType() {
        if (taxTypeCount == 0) { System.out.println("! No tax type registered."); return null; }
        System.out.println("+--------------- CHOOSE TAX TYPE ---------------+");
        for (int i = 0; i < taxTypeCount; i++)
            System.out.println("| " + (i + 1) + " " + taxTypes[i].getDisplayName());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > taxTypeCount) return null;
        return taxTypes[pick - 1];
    }

    private static TaxObligation selectObligation() {
        if (obligationCount == 0) { System.out.println("! No obligation exists."); return null; }
        System.out.println("+--------------- CHOOSE OBLIGATION ---------------+");
        for (int i = 0; i < obligationCount; i++)
            System.out.println("| " + (i + 1) + " " + obligations[i].getSummary());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > obligationCount) return null;
        return obligations[pick - 1];
    }

    private static TaxDeclaration selectDeclaration() {
        if (declarationCount == 0) { System.out.println("! No declaration exists."); return null; }
        System.out.println("+--------------- CHOOSE DECLARATION ---------------+");
        for (int i = 0; i < declarationCount; i++)
            System.out.println("| " + (i + 1) + " " + declarations[i].getSummary());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > declarationCount) return null;
        return declarations[pick - 1];
    }

    private static TaxAssessment selectAssessment() {
        if (assessmentCount == 0) { System.out.println("! No assessment exists."); return null; }
        System.out.println("+--------------- CHOOSE ASSESSMENT ---------------+");
        for (int i = 0; i < assessmentCount; i++)
            System.out.println("| " + (i + 1) + " " + assessments[i].getSummary());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > assessmentCount) return null;
        return assessments[pick - 1];
    }

    private static TaxRefund selectRefund() {
        if (refundCount == 0) { System.out.println("! No refund exists."); return null; }
        System.out.println("+--------------- CHOOSE REFUND ---------------+");
        for (int i = 0; i < refundCount; i++)
            System.out.println("| " + (i + 1) + " " + refunds[i].getSummary());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > refundCount) return null;
        return refunds[pick - 1];
    }

    private static TaxClearance selectClearance() {
        if (clearanceCount == 0) { System.out.println("! No clearance exists."); return null; }
        System.out.println("+--------------- CHOOSE CLEARANCE ---------------+");
        for (int i = 0; i < clearanceCount; i++)
            System.out.println("| " + (i + 1) + " " + clearances[i].getSummary());
        System.out.println("| 0 Cancel");
        int pick = readInt("Select: ");
        if (pick == 0 || pick > clearanceCount) return null;
        return clearances[pick - 1];
    }

    // ============================================================
    // Lookup helpers
    // ============================================================
    private static RegisteredTaxpayer findTaxpayerByTinOrId(String key) {
        for (int i = 0; i < individualCount; i++)
            if (individuals[i].getTin().equalsIgnoreCase(key) || individuals[i].getId().equalsIgnoreCase(key))
                return individuals[i];
        for (int i = 0; i < corporateCount; i++)
            if (corporates[i].getTin().equalsIgnoreCase(key) || corporates[i].getId().equalsIgnoreCase(key))
                return corporates[i];
        return null;
    }
    private static TaxType findTaxType(String key) {
        for (int i = 0; i < taxTypeCount; i++)
            if (taxTypes[i].getId().equalsIgnoreCase(key)) return taxTypes[i];
        return null;
    }
    private static TaxObligation findObligation(String key) {
        for (int i = 0; i < obligationCount; i++)
            if (obligations[i].getId().equalsIgnoreCase(key)) return obligations[i];
        return null;
    }
    private static TaxDeclaration findDeclaration(String key) {
        for (int i = 0; i < declarationCount; i++)
            if (declarations[i].getId().equalsIgnoreCase(key)) return declarations[i];
        return null;
    }
    private static TaxAssessment findAssessment(String key) {
        for (int i = 0; i < assessmentCount; i++)
            if (assessments[i].getId().equalsIgnoreCase(key)) return assessments[i];
        return null;
    }
    private static TaxPayment findPayment(String key) {
        for (int i = 0; i < paymentCount; i++)
            if (payments[i].getId().equalsIgnoreCase(key)
                    || payments[i].getPaymentReference().equalsIgnoreCase(key))
                return payments[i];
        return null;
    }
    private static Penalty findPenalty(String key) {
        for (int i = 0; i < penaltyCount; i++)
            if (penalties[i].getId().equalsIgnoreCase(key)) return penalties[i];
        return null;
    }
    private static TaxRefund findRefund(String key) {
        for (int i = 0; i < refundCount; i++)
            if (refunds[i].getId().equalsIgnoreCase(key)) return refunds[i];
        return null;
    }
    private static TaxClearance findClearance(String key) {
        for (int i = 0; i < clearanceCount; i++)
            if (clearances[i].getId().equalsIgnoreCase(key)) return clearances[i];
        return null;
    }

    // ============================================================
    // Business helpers
    // ============================================================
    private static BigDecimal paidFor(TaxAssessment a) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < paymentCount; i++)
            if (payments[i].getAssessment().getAssessmentId().equalsIgnoreCase(a.getAssessmentId()))
                total = total.add(payments[i].getAmount());
        return total;
    }

    private static BigDecimal penaltyFor(TaxAssessment a) {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < penaltyCount; i++)
            if (penalties[i].getObligation().getObligationId()
                    .equalsIgnoreCase(a.getDeclaration().getObligation().getObligationId()))
                total = total.add(penalties[i].getPenaltyAmount());
        return total;
    }

    private static BigDecimal outstandingFor(TaxAssessment a) {
        return a.total().add(penaltyFor(a)).subtract(paidFor(a));
    }

    private static boolean hasOverdueObligations(RegisteredTaxpayer tp) {
        LocalDate today = LocalDate.now();
        for (int i = 0; i < obligationCount; i++) {
            TaxObligation ob = obligations[i];
            if (!ob.getTaxpayer().getTin().equals(tp.getTin())) continue;
            if (ob.getDueDate().isBefore(today)) {
                // If any assessment for this obligation still has a balance, it is overdue
                for (int j = 0; j < assessmentCount; j++) {
                    TaxAssessment a = assessments[j];
                    if (!a.getDeclaration().getObligation().getObligationId()
                            .equalsIgnoreCase(ob.getObligationId())) continue;
                    if (outstandingFor(a).signum() > 0) return true;
                }
            }
        }
        return false;
    }

    private static boolean hasUnresolvedDeclarations(RegisteredTaxpayer tp) {
        for (int i = 0; i < declarationCount; i++) {
            TaxDeclaration d = declarations[i];
            if (!d.getObligation().getTaxpayer().getTin().equals(tp.getTin())) continue;
            if (!"ASSESSED".equalsIgnoreCase(d.getStatus())
                    && !"FILED".equalsIgnoreCase(d.getStatus())
                    && !"LATE".equalsIgnoreCase(d.getStatus())) continue;
            // No assessment exists for it
            boolean assessed = false;
            for (int j = 0; j < assessmentCount; j++)
                if (assessments[j].getDeclaration().getDeclarationId()
                        .equalsIgnoreCase(d.getDeclarationId())) { assessed = true; break; }
            if (!assessed) return true;
        }
        return false;
    }

    // ============================================================
    // Uniqueness helpers
    // ============================================================
    private static void ensureUniqueTin(String tin) throws DuplicateRecordException {
        for (int i = 0; i < individualCount; i++)
            if (individuals[i].getTin().equals(tin)) throw new DuplicateRecordException("TIN", tin);
        for (int i = 0; i < corporateCount; i++)
            if (corporates[i].getTin().equals(tin)) throw new DuplicateRecordException("TIN", tin);
    }
    private static void ensureUniqueNationalId(String nid) throws DuplicateRecordException {
        for (int i = 0; i < individualCount; i++)
            if (individuals[i].getNationalId().equals(nid))
                throw new DuplicateRecordException("national ID", nid);
    }
    private static void ensureUniqueCompanyNo(String no) throws DuplicateRecordException {
        for (int i = 0; i < corporateCount; i++)
            if (corporates[i].getCompanyRegistrationNo().equalsIgnoreCase(no))
                throw new DuplicateRecordException("company registration number", no);
    }
    private static void ensureUniquePartyId(String id) throws DuplicateRecordException {
        for (int i = 0; i < individualCount; i++)
            if (individuals[i].getId().equalsIgnoreCase(id)) throw new DuplicateRecordException("party ID", id);
        for (int i = 0; i < corporateCount; i++)
            if (corporates[i].getId().equalsIgnoreCase(id)) throw new DuplicateRecordException("party ID", id);
        for (int i = 0; i < officerCount; i++)
            if (officers[i].getId().equalsIgnoreCase(id)) throw new DuplicateRecordException("party ID", id);
    }
    private static void ensureUniqueStaffNumber(String no) throws DuplicateRecordException {
        for (int i = 0; i < officerCount; i++)
            if (officers[i].getStaffNumber().equalsIgnoreCase(no))
                throw new DuplicateRecordException("staff number", no);
    }
    private static void ensureUniqueTaxCode(String code) throws DuplicateRecordException {
        for (int i = 0; i < taxTypeCount; i++)
            if (taxTypes[i].getTaxCode().equalsIgnoreCase(code))
                throw new DuplicateRecordException("tax code", code);
    }
}