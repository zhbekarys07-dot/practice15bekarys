package kz.practice15.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService();
    }

    @Test
    void addsProductSuccessfully() {
        Product tea = new Product("P1", "Tea", "Food", 150, 10);
        service.addProduct(tea);
        assertEquals(1, service.listAll().size());
        assertSame(tea, service.findByCode("P1").orElseThrow());
    }

    @Test
    void rejectsDuplicateCodeAndKeepsOriginal() {
        Product tea = new Product("P1", "Tea", "Food", 150, 10);
        service.addProduct(tea);
        assertThrows(IllegalArgumentException.class, () ->
                service.addProduct(new Product("P1", "Milk", "Food", 450, 5)));
        assertEquals(1, service.listAll().size());
        assertSame(tea, service.findByCode("P1").orElseThrow());
    }

    @Test
    void rejectsNegativePrice() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Tea", "Food", -1, 10));
        assertTrue(service.listAll().isEmpty());
    }

    @Test
    void sortsPriceDescendingAndNameAscendingIndependently() {
        addSortingFixture();
        assertEquals(List.of("P3", "P2", "P1"), codes(service.listByPriceDescending()));
        assertEquals(List.of("P3", "P1", "P2"), codes(service.listByNameAscending()));
        // Сұрыптау Map ішіндегі қосылу ретін өзгертпейді.
        assertEquals(List.of("P1", "P3", "P2"), codes(service.listAll()));
    }

    @Test
    void filtersOutZeroStockAndSortsRemainingPriceAscending() {
        addSortingFixture();
        assertEquals(List.of("P1", "P2"), codes(service.listInStockByPriceAscending()));
    }

    @Test
    void calculatesTotalValueAndGroupsProductTypes() {
        addSortingFixture();
        assertEquals(150 * 10 + 450 * 5, service.totalStockValue(), 0.000001);
        assertEquals(Map.of("Food", 2L, "Office", 1L), service.countByCategory());
    }

    @Test
    void handlesEmptyCatalogAndUnknownCode() {
        assertTrue(service.findByCode("unknown").isEmpty());
        assertTrue(service.findByCode(null).isEmpty());
        assertTrue(service.listInStockByPriceAscending().isEmpty());
        assertTrue(service.countByCategory().isEmpty());
        assertEquals(0, service.totalStockValue());
    }

    @Test
    void normalizesCodesAndRejectsNullProduct() {
        service.addProduct(new Product(" P1 ", "Tea", "Food", 1, 1));
        assertTrue(service.findByCode(" P1 ").isPresent());
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(null));
        assertThrows(IllegalArgumentException.class, () ->
                service.addProduct(new Product("P1", "Milk", "Food", 1, 1)));
    }

    @Test
    void returnedListCannotModifyServiceAndIsSnapshot() {
        List<Product> snapshot = service.listAll();
        assertThrows(UnsupportedOperationException.class, () ->
                snapshot.add(new Product("P1", "Tea", "Food", 1, 1)));
        service.addProduct(new Product("P1", "Tea", "Food", 1, 1));
        assertTrue(snapshot.isEmpty());
        assertEquals(1, service.listAll().size());
    }

    private void addSortingFixture() {
        service.addProduct(new Product("P1", "Tea", "Food", 150, 10));
        service.addProduct(new Product("P3", "Notebook", "Office", 450, 0));
        service.addProduct(new Product("P2", "Yogurt", "Food", 450, 5));
    }

    private static List<String> codes(List<Product> products) {
        return products.stream().map(Product::getCode).toList();
    }
}
