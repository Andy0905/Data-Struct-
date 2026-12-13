import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Character-frequency utilities backed by HashMap<Character, Integer>.
 *
 * Counting is case-insensitive: 'a' and 'A' share one bucket. Non-letters are
 * ignored, which matches the workbook's letter-frequency examples.
 */
public final class FrequencyCounter {
    private FrequencyCounter() {
        // utility class
    }

    /**
     * Counts each letter in text, ignoring case and non-letter characters.
     *
     * @return a new mutable HashMap of upper-case letter -> occurrences
     * @throws IllegalArgumentException when text is null
     */
    public static Map<Character, Integer> letterFrequency(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null.");
        }
        Map<Character, Integer> counts = new HashMap<>();
        for (int i = 0; i < text.length(); i++) {
            char letter = text.charAt(i);
            if (!Character.isLetter(letter)) {
                continue;
            }
            char key = Character.toUpperCase(letter);
            counts.merge(key, 1, Integer::sum);
        }
        return counts;
    }

    /**
     * Returns entries ordered by count high-to-low, then letter A-Z.
     * The list is a read-only copy and does not reorder the map.
     */
    public static List<Map.Entry<Character, Integer>> sortedByCount(Map<Character, Integer> counts) {
        if (counts == null) {
            throw new IllegalArgumentException("Counts cannot be null.");
        }
        List<Map.Entry<Character, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Comparator
                .comparingInt((Map.Entry<Character, Integer> entry) -> entry.getValue())
                .reversed()
                .thenComparing(Map.Entry::getKey));
        return Collections.unmodifiableList(entries);
    }

    /** Formats counts in alphabetical order, for example "A=2, B=1, C=3". */
    public static String formatAlphabetical(Map<Character, Integer> counts) {
        if (counts == null) {
            throw new IllegalArgumentException("Counts cannot be null.");
        }
        List<Character> keys = new ArrayList<>(counts.keySet());
        Collections.sort(keys);
        StringBuilder text = new StringBuilder();
        for (Character key : keys) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(key).append('=').append(counts.get(key));
        }
        return text.toString();
    }

    /** Formats entries from sortedByCount(), for example "C=4, B=3, A=2". */
    public static String formatByCount(Map<Character, Integer> counts) {
        StringBuilder text = new StringBuilder();
        for (Map.Entry<Character, Integer> entry : sortedByCount(counts)) {
            if (text.length() > 0) {
                text.append(", ");
            }
            text.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return text.toString();
    }
}
