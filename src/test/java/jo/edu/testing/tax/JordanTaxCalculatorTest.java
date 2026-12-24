package jo.edu.testing.tax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("Jordan Personal Income Tax Calculator - EP & BVA Suite")
class JordanTaxCalculatorTest {

    private JordanTaxCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new JordanTaxCalculator();
    }

    @ParameterizedTest(name = "Gross={0}, Family={1}, Children={2}, Receipts={3} -> Expected Tax={4}")
    @DisplayName("Should calculate progressive tax and national contribution accurately across all brackets")
    @CsvSource({
        // Gross,     Family, Children, Receipts, ExpectedTax
        "0.0,         false,  0,        0.0,      0.0",
        "9000.0,      false,  0,        0.0,      0.0",       // Exact single exemption boundary
        "12000.0,     false,  0,        0.0,      150.0",     // Bracket 1 (5% on 3,000)
        "14000.0,     false,  0,        0.0,      250.0",     // Top of Bracket 1 (5,000)
        "19000.0,     false,  0,        0.0,      750.0",     // Top of Bracket 2 (10,000)
        "24000.0,     false,  0,        0.0,      1500.0",    // Top of Bracket 3 (15,000)
        "29000.0,     false,  0,        0.0,      2500.0",    // Top of Bracket 4 (20,000)
        "24000.0,     true,   0,        0.0,      350.0",     // Family base 18,000 -> taxable 6,000
        "24000.0,     true,   3,        6000.0,   50.0",      // Family capped at 23,000 -> taxable 1,000
        "24000.0,     true,   5,        8000.0,   50.0",      // Extra children still capped at 23,000
        "300000.0,    true,   3,        5000.0,   67520.0",   // Bracket 5 + 1% National Contribution
        "1019000.0,   false,  0,        0.0,      258600.0"   // Bracket 6 (30%) + National Contribution
    })
    void testProgressiveBracketsAndExemptions(double grossIncome, boolean supportsFamily,
                                              int children, double receipts, double expectedTax) {
        double actual = calculator.calculateAnnualTax(grossIncome, supportsFamily, children, receipts);
        assertEquals(expectedTax, actual, 0.01);
    }

    @Test
    @DisplayName("Should cap single documented receipts at 1,000 JOD")
    void testSingleReceiptCap() {
        assertEquals(10_000.0, calculator.calculateExemption(false, 0, 2_500.0), 0.01);
    }

    @Test
    @DisplayName("Should throw exception for negative gross income!")
    void testNegativeIncomeThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateAnnualTax(-1.0, false, 0, 0.0));
    }

    @Test
    @DisplayName("Should throw exception for negative children count")
    void testNegativeChildrenThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateExemption(true, -1, 0.0));
    }

    @Test
    @DisplayName("Should throw exception for negative documented receipts")
    void testNegativeReceiptsThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> calculator.calculateExemption(true, 1, -50.0));
    }
}

