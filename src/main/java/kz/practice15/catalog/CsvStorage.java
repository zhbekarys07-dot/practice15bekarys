package kz.practice15.catalog;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Тапсырмадағы жеңілдетілген UTF-8, ';' арқылы бөлінген CSV сақтау орны. */
public final class CsvStorage {
    public static final String HEADER = "code;name;category;price;stock";

    public record LoadResult(List<Product> products, List<String> warnings) {
        public LoadResult {
            products = List.copyOf(products);
            warnings = List.copyOf(warnings);
        }
    }

    public LoadResult load(Path path) throws IOException {
        if (Files.notExists(path)) {
            return new LoadResult(List.of(), List.of());
        }
        ProductService loaded = new ProductService();
        List<String> warnings = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank() || (lineNumber == 1 && HEADER.equals(line.strip()))) {
                    continue;
                }
                try {
                    String[] parts = line.split(";", -1);
                    if (parts.length != 5) {
                        throw new IllegalArgumentException("5 өріс қажет: code;name;category;price;stock");
                    }
                    double price;
                    int stock;
                    try {
                        price = Double.parseDouble(parts[3].strip());
                        stock = Integer.parseInt(parts[4].strip());
                    } catch (NumberFormatException exception) {
                        throw new IllegalArgumentException("Баға немесе қалдық сан пішімінде емес.");
                    }
                    loaded.addProduct(new Product(parts[0], parts[1], parts[2], price, stock));
                } catch (IllegalArgumentException exception) {
                    warnings.add("CSV жол " + lineNumber + ": " + exception.getMessage());
                }
            }
        }
        return new LoadResult(loaded.listAll(), warnings);
    }

    public void save(Path path, Collection<Product> products) throws IOException {
        Path destination = path.toAbsolutePath().normalize();
        Path directory = destination.getParent();
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, ".products-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Product product : products) {
                    writer.write(product.getCode() + ";" + product.getName() + ";"
                            + product.getCategory() + ";" + Double.toString(product.getPrice())
                            + ";" + product.getStock());
                    writer.newLine();
                }
            }
            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
