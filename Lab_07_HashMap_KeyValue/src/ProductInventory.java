import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Task 4 mini application: product code -> stock quantity.
 *
 * Product codes are canonicalised (trimmed, upper-case) before hashing so
 * "p-100" and " P-100 " address the same entry.
 */
public class ProductInventory {
    private final Map<String, Integer> stock = new HashMap<>();

    /**
     * Adds a brand-new product.
     *
     * @return true when added; false when the code already exists
     * @throws IllegalArgumentException when the code is blank or quantity is negative
     */
    public boolean addProduct(String code, int quantity) {
        String key = keyOf(code);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Product code cannot be blank.");
        }
        requireQuantity(quantity);
        if (stock.containsKey(key)) {
            return false;
        }
        stock.put(key, quantity);
        return true;
    }

    /**
     * Replaces the stock level of an existing product.
     *
     * @return true when updated; false when the product does not exist
     */
    public boolean setStock(String code, int quantity) {
        String key = keyOf(code);
        if (key.isEmpty() || !stock.containsKey(key)) {
            return false;
        }
        requireQuantity(quantity);
        stock.put(key, quantity);
        return true;
    }

    /**
     * Adds a signed delta to an existing product's stock.
     * A delta that would drive stock below zero is rejected atomically.
     *
     * @return true when updated; false when the product does not exist
     * @throws IllegalArgumentException when the resulting quantity would be negative
     */
    public boolean adjustStock(String code, int delta) {
        String key = keyOf(code);
        if (key.isEmpty()) {
            return false;
        }
        Integer current = stock.get(key);
        if (current == null) {
            return false;
        }
        long updated = (long) current + delta;
        if (updated < 0) {
            throw new IllegalArgumentException("Stock cannot go below zero.");
        }
        if (updated > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock is too large.");
        }
        stock.put(key, (int) updated);
        return true;
    }

    /**
     * Removes a product entirely (for example, a discontinued item).
     *
     * @return true when removed; false when the code was not found
     */
    public boolean removeProduct(String code) {
        String key = keyOf(code);
        return !key.isEmpty() && stock.remove(key) != null;
    }

    /** @return quantity, or null when the product is not in stock */
    public Integer quantityOf(String code) {
        String key = keyOf(code);
        return key.isEmpty() ? null : stock.get(key);
    }

    /** @return sum of all quantities (demonstrates a full map traversal, O(n)) */
    public int totalUnits() {
        int total = 0;
        for (int quantity : stock.values()) {
            total += quantity;
        }
        return total;
    }

    /** @return read-only copy keyed by canonical code, sorted by code */
    public Map<String, Integer> snapshot() {
        List<String> codes = new ArrayList<>(stock.keySet());
        Collections.sort(codes);
        Map<String, Integer> copy = new LinkedHashMap<>();
        for (String code : codes) {
            copy.put(code, stock.get(code));
        }
        return Collections.unmodifiableMap(copy);
    }

    /** Prints the inventory in product-code order. */
    public void displayAll() {
        if (stock.isEmpty()) {
            System.out.println("(inventory is empty)");
            return;
        }
        System.out.println("Product     Quantity");
        System.out.println("----------  --------");
        for (Map.Entry<String, Integer> entry : snapshot().entrySet()) {
            System.out.printf("%-10s  %8d%n", entry.getKey(), entry.getValue());
        }
    }

    private static String keyOf(String code) {
        return code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }

    private static void requireQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
    }
}
