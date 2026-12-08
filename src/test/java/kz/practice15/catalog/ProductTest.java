package kz.practice15.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "Bad;Field", "Bad\nField", "Bad\rField", "Bad\u2028Field"})
    void rejectsInvalidTextInEveryField(String text) {
        assertThrows(IllegalArgumentException.class, () -> new Product(text, "Tea", "Food", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("P1", text, "Food", 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("P1", "Tea", text, 1, 1));
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsNegativeAndNonFinitePrice(double price) {
        assertThrows(IllegalArgumentException.class, () -> new Product("P1", "Tea", "Food", price, 1));
    }

    @Test
    void rejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class, () -> new Product("P1", "Tea", "Food", 1, -1));
    }

    @Test
    void acceptsZeroAndTrimsSurroundingWhitespace() {
        Product product = new Product(" P1 ", " Шай ", " Азық-түлік ", 0, 0);
        assertAll(() -> assertEquals("P1", product.getCode()),
                () -> assertEquals("Шай", product.getName()),
                () -> assertEquals("Азық-түлік", product.getCategory()),
                () -> assertEquals(0, product.getPrice()),
                () -> assertEquals(0, product.getStock()));
    }
}
