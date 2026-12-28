package edu.course.booking;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator();

    @ParameterizedTest
    @CsvSource({ "NEW, 5, true, 7",
            "NEW, 5, false, 5",
            "REGULAR, 5, true, 10",
            "REGULAR, 10, false, 13",
            "PREMIUM, 10, true, 15",
            "PREMIUM, 5, false, 10"})
    void calculateDiscountTest(CustomerType customerType,int orderCount,boolean newsletter,int expected)
    {
        assertEquals(expected,calculator.calculateDiscount(customerType,orderCount,newsletter));
    }
    @Test
    void shouldThrowExceptionWhenCustomerTypeIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(null, 5, false));
    }
    @Test
    void shouldThrowExceptionWhenOrderCountIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(CustomerType.REGULAR, -1, false));
    }

    @Test
    void shouldThrowExceptionWhenOrderCountIsTenOrMoreAndCustomerTypeIsNew() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(CustomerType.NEW, 10, true));
    }

}
