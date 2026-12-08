package kz.practice15.catalog;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        PrintStream output = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        int exitCode = run(args, System.in, output);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    static int run(String[] args, InputStream input, PrintStream output) {
        if (args.length > 1) {
            output.println("Қолдану: java -jar product-catalog.jar [products.csv]");
            return 1;
        }
        Path path;
        try {
            path = Path.of(args.length == 0 ? "products.csv" : args[0]);
        } catch (InvalidPathException exception) {
            output.println("Файл жолы қате: " + exception.getMessage());
            return 1;
        }
        ProductService service = new ProductService();
        CsvStorage storage = new CsvStorage();
        output.println("ТАУАРЛАР КАТАЛОГІ — №15 практикалық жұмыс");
        try {
            CsvStorage.LoadResult result = storage.load(path);
            result.products().forEach(service::addProduct);
            output.println("Жүктелді: " + result.products().size() + " тауар.");
            result.warnings().forEach(output::println);
            if (!result.warnings().isEmpty()) {
                output.println("Қате жолдар өткізілді. Сақтағанда тек дұрыс тауарлар жазылады.");
            }
        } catch (IOException exception) {
            output.println("Файлды оқу қатесі: " + exception.getMessage());
            output.println("Бағдарлама тоқтады. Файлды тексеріп, қайта іске қосыңыз.");
            return 1;
        }
        Scanner scanner = new Scanner(input, StandardCharsets.UTF_8);
        while (true) {
            printMenu(output);
            String choice;
            try {
                choice = prompt(scanner, output, "Таңдау: ");
                switch (choice) {
                    case "1" -> printProducts(service.listAll(), output);
                    case "2" -> addProduct(scanner, output, service);
                    case "3" -> {
                        String code = prompt(scanner, output, "Ізделетін код: ");
                        service.findByCode(code).ifPresentOrElse(
                                product -> printProducts(List.of(product), output),
                                () -> output.println("Тауар табылмады: " + code));
                    }
                    case "4" -> printProducts(service.listByPriceDescending(), output);
                    case "5" -> printProducts(service.listByNameAscending(), output);
                    case "6" -> printProducts(service.listInStockByPriceAscending(), output);
                    case "7" -> output.printf(Locale.ROOT, "Қалдықтардың жалпы құны: %.2f тг%n",
                            service.totalStockValue());
                    case "8" -> {
                        if (service.countByCategory().isEmpty()) {
                            output.println("Каталог бос.");
                        } else {
                            service.countByCategory().forEach((category, count) ->
                                    output.println(category + ": " + count + " тауар түрі"));
                        }
                    }
                    case "9" -> save(storage, path, service, output);
                    case "0" -> {
                        if (save(storage, path, service, output)) {
                            output.println("Жұмыс аяқталды.");
                            return 0;
                        }
                        output.println("Сақтау орындалмады. Қатені түзетіп, қайта сақтаңыз.");
                    }
                    default -> output.println("Қате таңдау. 0–9 аралығындағы мәзір нөмірін енгізіңіз.");
                }
            } catch (NoSuchElementException exception) {
                output.println("Енгізу аяқталды.");
                return save(storage, path, service, output) ? 0 : 1;
            } catch (IllegalArgumentException exception) {
                output.println("Қате: " + exception.getMessage());
            }
        }
    }

    private static void printMenu(PrintStream output) {
        output.println();
        output.println("1 — Барлық тауарлар");
        output.println("2 — Тауар қосу");
        output.println("3 — Код бойынша іздеу");
        output.println("4 — Баға: кему ретімен");
        output.println("5 — Атау: өсу ретімен");
        output.println("6 — Қоймадағы тауарлар: баға өсу ретімен");
        output.println("7 — Қалдықтардың жалпы құны");
        output.println("8 — Санаттар бойынша тауар саны");
        output.println("9 — CSV файлына сақтау");
        output.println("0 — Сақтау және шығу");
    }

    private static String prompt(Scanner scanner, PrintStream output, String message) {
        output.print(message);
        output.flush();
        return scanner.nextLine().strip();
    }

    private static void addProduct(Scanner scanner, PrintStream output, ProductService service) {
        String code = prompt(scanner, output, "Код: ");
        String name = prompt(scanner, output, "Атау: ");
        String category = prompt(scanner, output, "Санат: ");
        double price;
        int stock;
        try {
            // Консольде 150.50 және 150,50 енгізуге болады; CSV-де нүкте сақталады.
            price = Double.parseDouble(prompt(scanner, output, "Баға (тг): ").replace(',', '.'));
            stock = Integer.parseInt(prompt(scanner, output, "Қалдық (бүтін сан): "));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Бағаны санмен, қалдықты бүтін санмен енгізіңіз.");
        }
        service.addProduct(new Product(code, name, category, price, stock));
        output.println("Тауар қосылды: " + code);
    }

    private static void printProducts(List<Product> products, PrintStream output) {
        if (products.isEmpty()) {
            output.println("Тізім бос.");
            return;
        }
        output.printf("%-10s %-24s %-18s %12s %8s%n", "Код", "Атау", "Санат", "Баға, тг", "Қалдық");
        for (Product product : products) {
            output.printf(Locale.ROOT, "%-10s %-24s %-18s %12.2f %8d%n", product.getCode(),
                    product.getName(), product.getCategory(), product.getPrice(), product.getStock());
        }
        output.println("Барлығы: " + products.size());
    }

    private static boolean save(CsvStorage storage, Path path, ProductService service, PrintStream output) {
        try {
            storage.save(path, service.listAll());
            output.println("Сақталды: " + path.getFileName() + ", " + service.listAll().size() + " тауар.");
            return true;
        } catch (IOException exception) {
            output.println("Файлды сақтау қатесі: " + exception.getMessage());
            return false;
        }
    }
}
