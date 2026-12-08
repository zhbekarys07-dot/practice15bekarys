package kz.practice15.catalog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvStorageTest {
    @TempDir
    Path directory;

    private final CsvStorage storage = new CsvStorage();

    @Test
    void roundTripsUtf8DataIntoNewService() throws IOException {
        Path file = directory.resolve("data/products.csv");
        ProductService before = new ProductService();
        before.addProduct(new Product("P1", "Шай", "Азық-түлік", 150.5, 10));
        before.addProduct(new Product("P2", "Дәптер", "Кеңсе", 250, 0));
        storage.save(file, before.listAll());
        CsvStorage.LoadResult loaded = storage.load(file);
        ProductService after = new ProductService();
        loaded.products().forEach(after::addProduct);
        assertTrue(loaded.warnings().isEmpty());
        assertEquals(2, after.listAll().size());
        Product tea = after.findByCode("P1").orElseThrow();
        assertEquals("Шай", tea.getName());
        assertEquals("Азық-түлік", tea.getCategory());
        assertEquals(150.5, tea.getPrice());
        assertEquals(10, tea.getStock());
        assertEquals(1505, after.totalStockValue());
        assertTrue(Files.readString(file, StandardCharsets.UTF_8).contains("Шай"));
    }

    @Test
    void skipsBadRowsReportsLineNumbersAndKeepsFirstDuplicate() throws IOException {
        Path file = directory.resolve("bad.csv");
        Files.writeString(file, CsvStorage.HEADER + "\n"
                + "P1;Tea;Food;150;10\n"
                + "P2;Bad;Food;abc;5\n"
                + "P1;Duplicate;Food;200;1\n"
                + "P3;Negative;Food;-1;2\n"
                + "P4;Wrong;Food;1\n"
                + "P5;Notebook;Office;250;20\n", StandardCharsets.UTF_8);
        CsvStorage.LoadResult loaded = storage.load(file);
        assertEquals(List.of("P1", "P5"), loaded.products().stream().map(Product::getCode).toList());
        assertEquals("Tea", loaded.products().get(0).getName());
        assertEquals(4, loaded.warnings().size());
        for (int i = 0; i < 4; i++) {
            assertTrue(loaded.warnings().get(i).startsWith("CSV жол " + (i + 3) + ":"));
        }
    }

    @Test
    void missingFileStartsEmpty() throws IOException {
        CsvStorage.LoadResult loaded = storage.load(directory.resolve("missing.csv"));
        assertTrue(loaded.products().isEmpty());
        assertTrue(loaded.warnings().isEmpty());
    }

    @Test
    void acceptsHeaderlessDataAndUtf8Bom() throws IOException {
        Path file = directory.resolve("bom.csv");
        Files.writeString(file, "\uFEFFP1;Шай;Food;150;10\n\n", StandardCharsets.UTF_8);
        CsvStorage.LoadResult loaded = storage.load(file);
        assertEquals(1, loaded.products().size());
        assertEquals("P1", loaded.products().get(0).getCode());
        assertTrue(loaded.warnings().isEmpty());
    }

    @Test
    void rejectsEmptyFieldsNanAndFractionalStockButContinues() throws IOException {
        Path file = directory.resolve("invalid.csv");
        Files.writeString(file, "P1;;Food;1;1\nP2;Tea;Food;NaN;1\n"
                + "P3;Tea;Food;1;1.5\nP4;Tea;Food;1;-1\nP5;Tea;Food;1;\n"
                + "P6;Tea;Food;0;0\n", StandardCharsets.UTF_8);
        CsvStorage.LoadResult loaded = storage.load(file);
        assertEquals(5, loaded.warnings().size());
        assertEquals("P6", loaded.products().get(0).getCode());
        assertEquals(1, loaded.products().size());
    }

    @Test
    void propagatesReadAndWriteIoErrors() throws IOException {
        assertThrows(IOException.class, () -> storage.load(directory));
        Path parentFile = directory.resolve("not-a-directory");
        Files.writeString(parentFile, "original", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> storage.save(parentFile.resolve("products.csv"), List.of()));
        assertEquals("original", Files.readString(parentFile));
    }

    @Test
    void replacesOldContentsAndSupportsEmptyCatalog() throws IOException {
        Path file = directory.resolve("products.csv");
        storage.save(file, List.of(new Product("P1", "Tea", "Food", 150, 10)));
        storage.save(file, List.of());
        assertTrue(storage.load(file).products().isEmpty());
        try (var entries = Files.list(directory)) {
            assertEquals(1, entries.count(), "Уақытша файлдар қалмауы керек");
        }
    }
}
