import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    void save(Product product);
    void update(Product product);
    Optional<Product> findByCode(String code);
    List<Product> findAll();
    boolean existsByCode(String code);
    void deleteByCode(String code);
    void clear();
}