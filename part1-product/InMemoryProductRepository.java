import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> storage = new LinkedHashMap<>();

    @Override
    public void save(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        if (storage.containsKey(product.getCode())) {
            throw new IllegalArgumentException("Duplicate product code: " + product.getCode());
        }
        storage.put(product.getCode(), product);
    }

    @Override
    public void update(Product product) {
        Objects.requireNonNull(product, "Product must not be null");
        if (!storage.containsKey(product.getCode())) {
            throw new IllegalArgumentException("Product not found: " + product.getCode());
        }
        storage.put(product.getCode(), product);
    }

    @Override
    public Optional<Product> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(code.trim()));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(storage.values());
    }

    @Override
    public boolean existsByCode(String code) {
        return code != null && storage.containsKey(code.trim());
    }

    @Override
    public void deleteByCode(String code) {
        if (code == null || !storage.containsKey(code.trim())) {
            throw new IllegalArgumentException("Product not found: " + code);
        }
        storage.remove(code.trim());
    }

    @Override
    public void clear() {
        storage.clear();
    }
}