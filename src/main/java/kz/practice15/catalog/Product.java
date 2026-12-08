package kz.practice15.catalog;

/** Өзгермейтін тауар. Барлық тексеру бір жерде, конструкторда орындалады. */
public final class Product {
    private final String code;
    private final String name;
    private final String category;
    private final double price;
    private final int stock;

    public Product(String code, String name, String category, double price, int stock) {
        this.code = requireText(code, "Код");
        this.name = requireText(name, "Атау");
        this.category = requireText(category, "Санат");
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Баға шекті сан және 0-ден кем емес болуы керек.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Қалдық 0-ден кем емес бүтін сан болуы керек.");
        }
        this.price = price;
        this.stock = stock;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " бос болмауы керек.");
        }
        if (value.indexOf(';') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0
                || value.indexOf('\u0085') >= 0 || value.indexOf('\u2028') >= 0
                || value.indexOf('\u2029') >= 0) {
            throw new IllegalArgumentException(field + " ішінде ';' немесе жаңа жол болмауы керек.");
        }
        return value.strip();
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
}
