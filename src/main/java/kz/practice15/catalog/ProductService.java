package kz.practice15.catalog;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class ProductService {
    private final Map<String, Product> byCode = new LinkedHashMap<>();

    private static final Comparator<Product> BY_NAME =
            Comparator.comparing(Product::getName).thenComparing(Product::getCode);
    private static final Comparator<Product> BY_PRICE_DESC =
            Comparator.comparingDouble(Product::getPrice).reversed().thenComparing(BY_NAME);
    private static final Comparator<Product> BY_PRICE_ASC =
            Comparator.comparingDouble(Product::getPrice).thenComparing(BY_NAME);

    public void addProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Тауар null болмауы керек.");
        }
        if (byCode.putIfAbsent(product.getCode(), product) != null) {
            throw new IllegalArgumentException("Код қайталанады: " + product.getCode());
        }
    }

    public Optional<Product> findByCode(String code) {
        return code == null ? Optional.empty() : Optional.ofNullable(byCode.get(code.strip()));
    }

    /** Ішкі Map-ты өзгертпейтін, қосылу ретімен берілетін көшірме. */
    public List<Product> listAll() {
        return List.copyOf(byCode.values());
    }

    public List<Product> listByPriceDescending() {
        return byCode.values().stream().sorted(BY_PRICE_DESC).toList();
    }

    public List<Product> listByNameAscending() {
        return byCode.values().stream().sorted(BY_NAME).toList();
    }

    public List<Product> listInStockByPriceAscending() {
        return byCode.values().stream()
                .filter(product -> product.getStock() > 0)
                .sorted(BY_PRICE_ASC)
                .toList();
    }

    public double totalStockValue() {
        return byCode.values().stream()
                .mapToDouble(product -> product.getPrice() * product.getStock())
                .sum();
    }

    /** Әр санаттағы тауар түрлерінің саны; stock бірліктерінің қосындысы емес. */
    public Map<String, Long> countByCategory() {
        return byCode.values().stream().collect(Collectors.groupingBy(
                Product::getCategory, TreeMap::new, Collectors.counting()));
    }
}
