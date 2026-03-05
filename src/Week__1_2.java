import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Week__1_2 {
    // productId -> stockCount (thread-safe)
    private Map<String, AtomicInteger> stockMap = new ConcurrentHashMap<>();
    // productId -> waiting list (FIFO)
    private Map<String, Queue<Integer>> waitingList = new ConcurrentHashMap<>();

    // Initialize product with stock
    public void addProduct(String productId, int stockCount) {
        stockMap.put(productId, new AtomicInteger(stockCount));
        waitingList.put(productId, new LinkedList<>());
    }

    // Check stock availability
    public String checkStock(String productId) {
        AtomicInteger stock = stockMap.get(productId);
        if (stock == null) return "Product not found";
        return stock.get() + " units available";
    }

    // Purchase item (thread-safe)
    public synchronized String purchaseItem(String productId, int userId) {
        AtomicInteger stock = stockMap.get(productId);
        if (stock == null) return "Product not found";

        if (stock.get() > 0) {
            stock.decrementAndGet();
            return "Success, " + stock.get() + " units remaining";
        } else {
            Queue<Integer> queue = waitingList.get(productId);
            queue.add(userId);
            return "Added to waiting list, position #" + queue.size();
        }
    }

    // Get waiting list for a product
    public List<Integer> getWaitingList(String productId) {
        Queue<Integer> queue = waitingList.get(productId);
        if (queue == null) return Collections.emptyList();
        return new ArrayList<>(queue);
    }

    // Demo
    public static void main(String[] args) {
        Week__1_2 system = new Week__1_2();

        // Add product with 100 units
        system.addProduct("IPHONE15_256GB", 100);

        // Check stock
        System.out.println(system.checkStock("IPHONE15_256GB"));
        // 100 units available

        // Simulate purchases
        System.out.println(system.purchaseItem("IPHONE15_256GB", 12345));
        // Success, 99 units remaining
        System.out.println(system.purchaseItem("IPHONE15_256GB", 67890));
        // Success, 98 units remaining

        // Exhaust stock
        for (int i = 0; i < 98; i++) {
            system.purchaseItem("IPHONE15_256GB", i);
        }

        // Stock exhausted, next user goes to waiting list
        System.out.println(system.purchaseItem("IPHONE15_256GB", 99999));
        // Added to waiting list, position #1
    }
}
