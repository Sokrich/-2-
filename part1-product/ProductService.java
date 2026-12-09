import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Repository must not be null");
    }

    public void addProduct(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        if (repository.existsByCode(product.getCode())) {
            throw new IllegalArgumentException("Product with code already exists: " + product.getCode());
        }
        repository.save(product);
    }

    public Product getByCode(String code) {
        return repository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Unknown product code: " + code));
    }

    public void changePrice(String code, double newPrice) {
        Product product = getByCode(code);
        product.changePrice(newPrice);
        repository.update(product);
    }

    public void changeStock(String code, int newStock) {
        Product product = getByCode(code);
        product.changeStock(newStock);
        repository.update(product);
    }

    public void adjustStock(String code, int delta) {
        Product product = getByCode(code);
        product.adjustStock(delta);
        repository.update(product);
    }

    public void removeProduct(String code) {
        repository.deleteByCode(code);
    }

    public List<Product> getAll() {
        return repository.findAll();
    }

    // Сортировка: категория -> цена по убыванию -> код
    public List<Product> getSortedCatalog() {
        Comparator<Product> order = Comparator.comparing(Product::getCategory)
                .thenComparing(Comparator.comparingDouble(Product::getPrice).reversed())
                .thenComparing(Product::getCode);

        return repository.findAll().stream()
                .sorted(order)
                .toList();
    }

    // Stream API: имена товаров в наличии
    public List<String> getInStockProductNames() {
        return repository.findAll().stream()
                .filter(p -> p.getStock() > 0)
                .map(Product::getName)
                .sorted()
                .toList();
    }

    // Stream API: общая стоимость всего склада
    public double calculateTotalInventoryValue() {
        return repository.findAll().stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    // Stream API: количество позиций по категориям
    public Map<String, Long> countByCategory() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        Collectors.counting()
                ));
    }

    // Сохранение в CSV (UTF-8, try-with-resources)
    public void saveToCsv(Path path) throws IOException {
        Objects.requireNonNull(path, "Path must not be null");
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("code;name;category;price;stock");
            writer.newLine();
            for (Product p : repository.findAll()) {
                String row = String.join(";",
                        p.getCode(),
                        p.getName(),
                        p.getCategory(),
                        Double.toString(p.getPrice()),
                        Integer.toString(p.getStock()));
                writer.write(row);
                writer.newLine();
            }
        }
    }

    // Загрузка из CSV со строгой проверкой схемы и номера строки
    public void loadFromCsv(Path path) throws IOException {
        Objects.requireNonNull(path, "Path must not be null");
        List<Product> parsedProducts = new java.util.ArrayList<>();
        java.util.Set<String> seenCodes = new java.util.HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                if (lineNumber == 1 && line.trim().equalsIgnoreCase("code;name;category;price;stock")) {
                    continue;
                }

                String[] parts = line.split(";", -1);
                if (parts.length != 5) {
                    throw new IllegalArgumentException(
                            "CSV error at line " + lineNumber + ": expected 5 columns, got " + parts.length);
                }

                String code = parts[0].trim();
                String name = parts[1].trim();
                String category = parts[2].trim();

                double price;
                int stock;
                try {
                    price = Double.parseDouble(parts[3].trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "CSV error at line " + lineNumber + ": invalid price '" + parts[3] + "'", e);
                }

                try {
                    stock = Integer.parseInt(parts[4].trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "CSV error at line " + lineNumber + ": invalid stock '" + parts[4] + "'", e);
                }

                if (!seenCodes.add(code)) {
                    throw new IllegalArgumentException(
                            "CSV error at line " + lineNumber + ": duplicate code '" + code + "'");
                }

                try {
                    parsedProducts.add(new Product(code, name, category, price, stock));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "CSV error at line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }

        repository.clear();
        for (Product p : parsedProducts) {
            repository.save(p);
        }
    }
}