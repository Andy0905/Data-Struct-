import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Practice Problem 2: library book tracker.
 * Key = exact book title, Value = number of copies currently available.
 */
public class Library {
    private final Map<String, Integer> copies = new HashMap<>();

    /**
     * Adds a new title.
     *
     * @return true when added; false when the title already exists
     * @throws IllegalArgumentException when the title is blank or copies is negative
     */
    public boolean addBook(String title, int count) {
        String key = requireTitle(title);
        requireCount(count);
        if (copies.containsKey(key)) {
            return false;
        }
        copies.put(key, count);
        return true;
    }

    /**
     * Removes a title and all of its copies.
     *
     * @return true when removed; false when the title was not found
     */
    public boolean removeBook(String title) {
        String key = normalize(title);
        return !key.isEmpty() && copies.remove(key) != null;
    }

    /**
     * Borrows one copy when at least one is available.
     *
     * @return true when borrowed; false when the title is missing or all copies are out
     */
    public boolean borrow(String title) {
        String key = normalize(title);
        Integer available = key.isEmpty() ? null : copies.get(key);
        if (available == null || available == 0) {
            return false;
        }
        copies.put(key, available - 1);
        return true;
    }

    /**
     * Returns one copy to the shelf.
     *
     * @return true when the title exists; false otherwise
     */
    public boolean returnCopy(String title) {
        String key = normalize(title);
        if (key.isEmpty()) {
            return false;
        }
        Integer available = copies.get(key);
        if (available == null) {
            return false;
        }
        copies.put(key, available + 1);
        return true;
    }

    /** @return available copies, or null when the title is not tracked */
    public Integer copiesOf(String title) {
        String key = normalize(title);
        return key.isEmpty() ? null : copies.get(key);
    }

    /** @return read-only copy sorted by title */
    public Map<String, Integer> snapshot() {
        List<String> titles = new ArrayList<>(copies.keySet());
        Collections.sort(titles);
        Map<String, Integer> copy = new LinkedHashMap<>();
        for (String title : titles) {
            copy.put(title, copies.get(title));
        }
        return Collections.unmodifiableMap(copy);
    }

    private static String requireTitle(String title) {
        String key = normalize(title);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank.");
        }
        return key;
    }

    private static void requireCount(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Copy count cannot be negative.");
        }
    }

    private static String normalize(String title) {
        return title == null ? "" : title.trim();
    }
}
