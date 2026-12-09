import java.util.Objects;

public final class Product {
    private final String code;
    private String name;
    private String category;
    private double price;
    private int stock;

    public Product(String code, String name, String category, double price, int stock) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code must not be blank");
        }
        this.code = code.trim();
        setName(name);
        setCategory(category);
        changePrice(price);
        changeStock(stock);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        this.category = category.trim();
    }

    public double getPrice() {
        return price;
    }

    public void changePrice(double newPrice) {
        if (!Double.isFinite(newPrice) || newPrice < 0) {
            throw new IllegalArgumentException("Price must be finite and >= 0");
        }
        this.price = newPrice;
    }

    public int getStock() {
        return stock;
    }

    public void changeStock(int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock must be >= 0");
        }
        this.stock = newStock;
    }

    public void adjustStock(int delta) {
        int updated = this.stock + delta;
        if (updated < 0) {
            throw new IllegalArgumentException("Resulting stock cannot be negative");
        }
        this.stock = updated;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return Objects.equals(code, product.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) — %.2f тг | остаток: %d",
                code, name, category, price, stock);
    }
}