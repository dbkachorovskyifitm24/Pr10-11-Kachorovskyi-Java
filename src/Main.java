import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// ---------------------------------------------------------
// Доменний клас (Дані)
// ---------------------------------------------------------
class Product {
    private int id;
    private String name;
    private String category;
    private double price;

    public Product(int id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', cat='%s', price=%.2f}", id, name, category, price);
    }

    // Важливо для коректної роботи Set та Map
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

public class Main {

    // Генератор випадкових даних
    private static List<Product> generateProducts(int count) {
        Random random = new Random();
        String[] categories = {"Electronics", "Food", "Books", "Clothing", "Tools"};
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            products.add(new Product(
                    i,
                    "Product_" + i,
                    categories[random.nextInt(categories.length)],
                    10.0 + (1000.0 - 10.0) * random.nextDouble() // Ціна від 10 до 1000
            ));
        }
        return products;
    }

    public static void main(String[] args) {
        // =============================================================
        // ЗАВДАННЯ 1: Завантажити >= 1000 записів у List, Set, Map
        // =============================================================
        System.out.println("=== ЗАВДАННЯ 1: Ініціалізація колекцій ===");

        List<Product> productList = generateProducts(5000); // 5000 записів для наочності

        // Set - для зберігання унікальних елементів (за ID)
        Set<Product> productSet = new HashSet<>(productList);

        // Map - для швидкого пошуку за ID
        Map<Integer, Product> productMap = productList.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        System.out.println("List size: " + productList.size());
        System.out.println("Set size: " + productSet.size());
        System.out.println("Map size: " + productMap.size());
        System.out.println("--------------------------------------------------\n");


        // =============================================================
        // ЗАВДАННЯ 2: Streams API
        // =============================================================
        System.out.println("=== ЗАВДАННЯ 2: Streams API ===");

        // 1. Фільтрація (ціна > 500)
        long expensiveCount = productList.stream()
                .filter(p -> p.getPrice() > 500)
                .count();
        System.out.println("Кількість товарів дорожче 500: " + expensiveCount);

        // 2. Мапінг (отримати список назв перших 5 товарів)
        List<String> names = productList.stream()
                .limit(5)
                .map(Product::getName)
                .collect(Collectors.toList());
        System.out.println("Назви перших 5 товарів: " + names);

        // 3. Групування (за категорією)
        Map<String, List<Product>> byCategory = productList.stream()
                .collect(Collectors.groupingBy(Product::getCategory));
        System.out.println("Категорії: " + byCategory.keySet());

        // 4. Агрегування (середня ціна по категорії 'Electronics')
        double avgElectronicsPrice = productList.stream()
                .filter(p -> p.getCategory().equals("Electronics"))
                .mapToDouble(Product::getPrice)
                .average()
                .orElse(0.0);
        System.out.printf("Середня ціна Electronics: %.2f\n", avgElectronicsPrice);

        // Використання складнішого колектора (IntSummaryStatistics)
        DoubleSummaryStatistics stats = productList.stream()
                .collect(Collectors.summarizingDouble(Product::getPrice));
        System.out.println("Статистика цін: " + stats);
        System.out.println("--------------------------------------------------\n");


        // =============================================================
        // ЗАВДАННЯ 3: Optional
        // =============================================================
        System.out.println("=== ЗАВДАННЯ 3: Optional ===");

        int searchId = 99999; // ID, якого не існує (всього 5000)
        Optional<Product> foundProduct = findProductById(productList, searchId);

        // Безпечна робота
        foundProduct.ifPresentOrElse(
                p -> System.out.println("Знайдено: " + p),
                () -> System.out.println("Товар з ID " + searchId + " не знайдено (Optional спрацював коректно).")
        );
        System.out.println("--------------------------------------------------\n");


        // =============================================================
        // ЗАВДАННЯ 4 та 5: Бенчмарки та Висновки
        // =============================================================
        System.out.println("=== ЗАВДАННЯ 4: Бенчмарки ===");
        runBenchmarks();
    }

    // Метод для повернення Optional
    private static Optional<Product> findProductById(List<Product> list, int id) {
        return list.stream().filter(p -> p.getId() == id).findFirst();
    }

    private static void runBenchmarks() {
        int N = 100_000; // Кількість елементів для тесту

        System.out.printf("%-20s | %-15s | %-15s | %-10s%n", "Operation", "Structure 1", "Structure 2", "Winner");
        System.out.println("-----------------------------------------------------------------------");

        // --- ArrayList vs LinkedList ---
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();

        // 1. Add (End)
        long t1 = measure(() -> IntStream.range(0, N).forEach(arrayList::add));
        long t2 = measure(() -> IntStream.range(0, N).forEach(linkedList::add));
        printResult("Add (End)", "ArrayList", t1, "LinkedList", t2);

        // 2. Get (Middle) - Random Access
        int mid = N / 2;
        t1 = measure(() -> arrayList.get(mid));
        t2 = measure(() -> linkedList.get(mid));
        printResult("Get (Middle)", "ArrayList", t1, "LinkedList", t2);

        // 3. Remove (Beginning) - Worst case for ArrayList
        // Зменшимо N для цього тесту, бо він дуже повільний для ArrayList
        int smallN = 10000;
        List<Integer> alSmall = new ArrayList<>(IntStream.range(0, smallN).boxed().collect(Collectors.toList()));
        List<Integer> llSmall = new LinkedList<>(IntStream.range(0, smallN).boxed().collect(Collectors.toList()));

        t1 = measure(() -> { while(!alSmall.isEmpty()) alSmall.remove(0); });
        t2 = measure(() -> { while(!llSmall.isEmpty()) llSmall.remove(0); });
        printResult("Remove (Start)", "ArrayList", t1, "LinkedList", t2);

        System.out.println("-----------------------------------------------------------------------");

        // --- HashMap vs TreeMap ---
        Map<Integer, Integer> hashMap = new HashMap<>();
        Map<Integer, Integer> treeMap = new TreeMap<>();
        Random r = new Random();

        // 1. Put
        t1 = measure(() -> IntStream.range(0, N).forEach(i -> hashMap.put(i, i)));
        t2 = measure(() -> IntStream.range(0, N).forEach(i -> treeMap.put(i, i)));
        printResult("Put (Insert)", "HashMap", t1, "TreeMap", t2);

        // 2. Get
        t1 = measure(() -> IntStream.range(0, N).forEach(i -> hashMap.get(r.nextInt(N))));
        t2 = measure(() -> IntStream.range(0, N).forEach(i -> treeMap.get(r.nextInt(N))));
        printResult("Get (Search)", "HashMap", t1, "TreeMap", t2);
    }

    private static long measure(Runnable action) {
        long start = System.nanoTime();
        action.run();
        return (System.nanoTime() - start) / 1000; // microseconds
    }

    private static void printResult(String op, String n1, long t1, String n2, long t2) {
        String winner = (t1 < t2) ? n1 : n2;
        System.out.printf("%-20s | %-15s | %-15s | %-10s%n",
                op,
                t1 + " us",
                t2 + " us",
                winner);
    }
}
