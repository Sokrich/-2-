import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Path DEFAULT_CSV = Path.of("data", "products.csv");

    public static void main(String[] args) {
        ProductRepository repository = new InMemoryProductRepository();
        ProductService service = new ProductService(repository);
        seedDemoData(service);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> handleAdd(scanner, service);
                        case "2" -> handleListAll(service);
                        case "3" -> handleSortedList(service);
                        case "4" -> handleFind(scanner, service);
                        case "5" -> handleChangePrice(scanner, service);
                        case "6" -> handleChangeStock(scanner, service);
                        case "7" -> handleReport(service);
                        case "8" -> handleSave(service);
                        case "9" -> handleLoad(service);
                        case "0" -> running = false;
                        default -> System.out.println("Неизвестная команда. Выберите пункт 0–9.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка данных: " + e.getMessage());
                } catch (IOException e) {
                    System.out.println("Ошибка работы с файлом: " + e.getMessage());
                }
            }
        }
        System.out.println("Работа программы завершена.");
    }

    private static void seedDemoData(ProductService service) {
        service.addProduct(new Product("P01", "Чай зелёный", "Напитки", 1200, 15));
        service.addProduct(new Product("P02", "Кофе зерновой", "Напитки", 4500, 8));
        service.addProduct(new Product("P03", "Шоколад тёмный", "Сладости", 950, 0));
    }

    private static void printMenu() {
        System.out.println("""
                
                === КАТАЛОГ ТОВАРОВ ===
                1. Добавить товар
                2. Показать все товары
                3. Показать отсортированный каталог (категория / цена / код)
                4. Найти товар по коду
                5. Изменить цену товара
                6. Изменить остаток товара
                7. Отчёт по складу (Stream API)
                8. Сохранить в CSV
                9. Загрузить из CSV
                0. Выход
                Выберите действие:""");
    }

    private static void handleAdd(Scanner scanner, ProductService service) {
        System.out.print("Код: ");
        String code = scanner.nextLine();
        System.out.print("Название: ");
        String name = scanner.nextLine();
        System.out.print("Категория: ");
        String category = scanner.nextLine();
        System.out.print("Цена: ");
        double price = parseDouble(scanner.nextLine());
        System.out.print("Остаток: ");
        int stock = parseInt(scanner.nextLine());

        service.addProduct(new Product(code, name, category, price, stock));
        System.out.println("Товар успешно добавлен.");
    }

    private static void handleListAll(ProductService service) {
        List<Product> products = service.getAll();
        if (products.isEmpty()) {
            System.out.println("Каталог пуст.");
            return;
        }
        products.forEach(System.out::println);
    }

    private static void handleSortedList(ProductService service) {
        List<Product> sorted = service.getSortedCatalog();
        if (sorted.isEmpty()) {
            System.out.println("Каталог пуст.");
            return;
        }
        sorted.forEach(System.out::println);
    }

    private static void handleFind(Scanner scanner, ProductService service) {
        System.out.print("Введите код товара: ");
        String code = scanner.nextLine();
        System.out.println(service.getByCode(code));
    }

    private static void handleChangePrice(Scanner scanner, ProductService service) {
        System.out.print("Код товара: ");
        String code = scanner.nextLine();
        System.out.print("Новая цена: ");
        double newPrice = parseDouble(scanner.nextLine());
        service.changePrice(code, newPrice);
        System.out.println("Цена обновлена.");
    }

    private static void handleChangeStock(Scanner scanner, ProductService service) {
        System.out.print("Код товара: ");
        String code = scanner.nextLine();
        System.out.print("Новый остаток: ");
        int newStock = parseInt(scanner.nextLine());
        service.changeStock(code, newStock);
        System.out.println("Остаток обновлён.");
    }

    private static void handleReport(ProductService service) {
        System.out.printf("Общая стоимость склада: %.2f тг%n", service.calculateTotalInventoryValue());
        System.out.println("Товары в наличии: " + service.getInStockProductNames());
        Map<String, Long> byCategory = service.countByCategory();
        System.out.println("Количество товаров по категориям: " + byCategory);
    }

    private static void handleSave(ProductService service) throws IOException {
        service.saveToCsv(DEFAULT_CSV);
        System.out.println("Данные сохранены в " + DEFAULT_CSV);
    }

    private static void handleLoad(ProductService service) throws IOException {
        service.loadFromCsv(DEFAULT_CSV);
        System.out.println("Данные загружены из " + DEFAULT_CSV);
    }

    private static double parseDouble(String raw) {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ожидалось дробное число, получено: '" + raw + "'");
        }
    }

    private static int parseInt(String raw) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ожидалось целое число, получено: '" + raw + "'");
        }
    }
}