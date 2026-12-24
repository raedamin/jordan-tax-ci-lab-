package jo.edu.testing.tax;

public class JordanTaxCalculator {

    private static final double SINGLE_BASE_EXEMPTION = 9_000.0;
    private static final double FAMILY_BASE_EXEMPTION = 18_000.0;
    private static final double RECEIPT_ALLOWANCE_PER_PERSON = 1_000.0;
    private static final int MAX_ELIGIBLE_CHILDREN = 3;
    private static final double MAX_FAMILY_EXEMPTION_CAP = 22_000.0;
    private static final double NATIONAL_CONTRIBUTION_THRESHOLD = 200_000.0;

    public double calculateExemption(boolean supportsFamily, int childrenCount, double documentedReceipts) {
        if (childrenCount < 0) {
            throw new IllegalArgumentException("Number of children cannot be negative.");
        }
        if (documentedReceipts < 0) {
            throw new IllegalArgumentException("Documented receipts cannot be negative.");
        }

        if (!supportsFamily) {
            double allowedReceipts = Math.min(documentedReceipts, RECEIPT_ALLOWANCE_PER_PERSON);
            return SINGLE_BASE_EXEMPTION + allowedReceipts;
        }

        int eligibleChildren = Math.min(childrenCount, MAX_ELIGIBLE_CHILDREN);
        double maxReceiptAllowance = (2 + eligibleChildren) * RECEIPT_ALLOWANCE_PER_PERSON;
        double allowedReceipts = Math.min(documentedReceipts, maxReceiptAllowance);

        return Math.min(FAMILY_BASE_EXEMPTION + allowedReceipts, MAX_FAMILY_EXEMPTION_CAP);
    }

    public double calculateAnnualTax(double annualGrossIncome, boolean supportsFamily,
                                     int childrenCount, double documentedReceipts) {
        if (annualGrossIncome < 0) {
            throw new IllegalArgumentException("Annual gross income cannot be negative.");
        }

        double exemption = calculateExemption(supportsFamily, childrenCount, documentedReceipts);
        double taxableIncome = annualGrossIncome - exemption;

        if (taxableIncome <= 0) {
            return 0.0;
        }

        double tax = 0.0;

        if (taxableIncome > 1_000_000.0) {
            tax += (taxableIncome - 1_000_000.0) * 0.30;
            taxableIncome = 1_000_000.0;
        }
        if (taxableIncome > 20_000.0) {
            tax += (taxableIncome - 20_000.0) * 0.25;
            taxableIncome = 20_000.0;
        }
        if (taxableIncome > 15_000.0) {
            tax += (taxableIncome - 15_000.0) * 0.20;
            taxableIncome = 15_000.0;
        }
        if (taxableIncome > 10_000.0) {
            tax += (taxableIncome - 10_000.0) * 0.15;
            taxableIncome = 10_000.0;
        }
        if (taxableIncome > 5_000.0) {
            tax += (taxableIncome - 5_000.0) * 0.10;
            taxableIncome = 5_000.0;
        }
        tax += taxableIncome * 0.05;

        double netTaxable = annualGrossIncome - exemption;
        double nationalContribution = 0.0;
        if (netTaxable > NATIONAL_CONTRIBUTION_THRESHOLD) {
            nationalContribution = (netTaxable - NATIONAL_CONTRIBUTION_THRESHOLD) * 0.01;
        }

        return Math.round((tax + nationalContribution) * 100.0) / 100.0;
    }
}
