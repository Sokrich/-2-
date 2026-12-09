import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {
    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(new InMemoryProductRepository());
    }

    @ParameterizedTest
    @ValueSource(doubles = {-100.0, -0.01, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidPriceOnCreationAndChange(double invalidPrice) {
        assertThrows(IllegalArgumentException.class,
                () -> new Product("P1", "Tea", "Drinks", invalidPrice, 5));

        Product valid = new Product("P1", "Tea", "Drinks", 100.0, 5);
        assertThrows(IllegalArgumentException.class,
                () -> valid.changePrice(invalidPrice));
    }

    @Test
    void rejectsNegativeStock() {
        service.addProduct(new Product("P1", "Tea", "Drinks", 100.0, 5));

        assertThrows(IllegalArgumentException.class, () -> service.changeStock("P1", -1));
        assertThrows(IllegalArgumentException.class, () -> service.adjustStock("P1", -6));
    }

    @Test
    void rejectsDuplicateProductCode() {
        service.addProduct(new Product("P1", "Tea", "Drinks", 100.0, 5));

        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct(new Product("P1", "Coffee", "Drinks", 200.0, 3)));
    }

    @Test
    void sortsByCategoryThenPriceDescThenCode() {
        service.addProduct(new Product("B2", "Item 2", "Food", 500, 1));
        service.addProduct(new Product("B1", "Item 1", "Food", 500, 1));
        service.addProduct(new Product("A1", "Drink Cheap", "Drinks", 100, 1));
        service.addProduct(new Product("A2", "Drink Expensive", "Drinks", 300, 1));

        List<String> codes = service.getSortedCatalog().stream()
                .map(Product::getCode)
                .toList();

        assertEquals(List.of("A2", "A1", "B1", "B2"), codes);
    }

    @Test
    void calculatesAnalyticsCorrectly() {
        service.addProduct(new Product("P1", "Tea", "Drinks", 100, 2));
        service.addProduct(new Product("P2", "Coffee", "Drinks", 300, 1));
        service.addProduct(new Product("P3", "Cake", "Food", 500, 0));

        assertEquals(500.0, service.calculateTotalInventoryValue(), 1e-6);
        assertEquals(List.of("Coffee", "Tea"), service.getInStockProductNames());
        assertEquals(Map.of("Drinks", 2L, "Food", 1L), service.countByCategory());
    }

    @Test
    void savesAndLoadsCsvUsingTempDir(@TempDir Path tempDir) throws IOException {
        Path csv = tempDir.resolve("catalog.csv");
        service.addProduct(new Product("P1", "Tea", "Drinks", 150.5, 4));
        service.addProduct(new Product("P2", "Bread", "Food", 80.0, 10));

        service.saveToCsv(csv);

        ProductService loadedService = new ProductService(new InMemoryProductRepository());
        loadedService.loadFromCsv(csv);

        assertEquals(2, loadedService.getAll().size());
        assertEquals(150.5, loadedService.getByCode("P1").getPrice(), 1e-6);
        assertEquals(10, loadedService.getByCode("P2").getStock());
    }

    @Test
    void throwsDetailedErrorOnMalformedCsvLine(@TempDir Path tempDir) throws IOException {
        Path badCsv = tempDir.resolve("bad.csv");
        Files.writeString(badCsv, """
                code;name;category;price;stock
                P1;Tea;Drinks;not_a_number;5
                """, StandardCharsets.UTF_8);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.loadFromCsv(badCsv));
        assertTrue(ex.getMessage().contains("line 2"));
    }
}