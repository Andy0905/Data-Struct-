import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 07 measurement harness.
 *
 * Measures (1) HashMap.get vs ArrayList linear search, (2) HashMap
 * put/get/remove, (3) character frequency counting, and (4) the effect of a
 * deliberately terrible hash function.
 *
 * Each reported number is the median of several trials to reduce scheduler
 * noise; only the measured operation is inside the timed region, and every
 * result is consumed so the JIT cannot delete the work.
 *
 * Compile: javac -d out src/*.java
 * Run:     java -cp out Benchmark
 */
public class Benchmark {
    private static final int LOOKUPS = 2_000;
    private static final int TRIALS = 5;
    private static final int WARMUP = 5;
    private static volatile Object sink;

    public static void main(String[] args) {
        System.out.println("Lab 07 - HashMap complexity measurements");
        System.out.println("JVM: Java " + System.getProperty("java.version")
                + " (" + System.getProperty("java.vendor") + ")");
        System.out.println("Timer: System.nanoTime(); median of " + TRIALS
                + " trials after " + WARMUP + " warm-up rounds");
        System.out.println();

        lookupBenchmark();
        mutationBenchmark();
        snapshotBenchmark();
        frequencyBenchmark();
        collisionBenchmark();

        System.out.println();
        System.out.println("Notes:");
        System.out.println("- HashMap get is average O(1); ArrayList.indexOf scans to the target");
        System.out.println("  position, which averages n/2 comparisons for hits (all targets exist).");
        System.out.println("- put includes occasional table resizing, so it is amortised O(1).");
        System.out.println("- The colliding-key probe uses smaller n because building it is O(n^2).");
        System.out.println("- Java 8+ treeifies long buckets. Tree search is O(log n) when full hash");
        System.out.println("  codes or Comparable keys give a direction. In this probe every full hash");
        System.out.println("  is equal and the keys are non-Comparable, so TreeNode.find searches");
        System.out.println("  both subtrees and lookup stays O(n).");
        System.out.println("- The frequency O(n^2) worst case is theoretical for Character keys");
        System.out.println("  (Character is Comparable with well-spread hashes), so it is not measured.");
    }

    private static void lookupBenchmark() {
        System.out.println("1) Single-key lookup: HashMap.get vs ArrayList.indexOf");
        System.out.printf("%-10s %16s %18s %14s%n", "n", "HashMap ns/op", "ArrayList ns/op", "speed-up");
        System.out.println("----------  ----------------  ------------------  -------------");

        int[] sizes = {1_000, 10_000, 100_000};
        for (int size : sizes) {
            Map<String, Integer> map = new HashMap<>();
            List<String> list = new ArrayList<>(size);
            String[] keys = new String[size];
            for (int i = 0; i < size; i++) {
                keys[i] = "KEY-" + i;
                map.put(keys[i], i);
                list.add(keys[i]);
            }

            String[] targets = new String[LOOKUPS];
            for (int i = 0; i < LOOKUPS; i++) {
                targets[i] = keys[(i * 37) % size];
            }

            for (int i = 0; i < WARMUP; i++) {
                touchMap(map, targets);
                touchList(list, targets);
            }

            double mapNs = medianMapGet(map, targets) / (double) LOOKUPS;
            double listNs = medianListIndexOf(list, targets) / (double) LOOKUPS;

            System.out.printf("%-10d %16.1f %18.1f %13.1fx%n",
                    size, mapNs, listNs, listNs / mapNs);
        }
        System.out.println();
    }

    private static void mutationBenchmark() {
        System.out.println("2) HashMap put/get/remove (unique String keys)");
        System.out.printf("%-10s %14s %14s %16s%n", "n", "put ns/op", "get ns/op", "remove ns/op");
        System.out.println("----------  --------------  --------------  ----------------");

        int[] sizes = {10_000, 100_000};
        for (int size : sizes) {
            String[] keys = new String[size];
            for (int i = 0; i < size; i++) {
                keys[i] = "KEY-" + i;
            }

            Map<String, Integer> warmMap = buildMap(keys);
            for (int i = 0; i < WARMUP; i++) {
                touchNormal(warmMap, keys);
            }

            double putNs = medianPut(keys) / (double) size;
            double getNs = medianGet(warmMap, keys) / (double) size;
            double removeNs = medianRemove(keys) / (double) size;

            System.out.printf("%-10d %14.1f %14.1f %16.1f%n", size, putNs, getNs, removeNs);
        }
        System.out.println();
    }

    private static void snapshotBenchmark() {
        System.out.println("3) StudentDirectory.snapshot() copy cost (O(n))");
        System.out.printf("%-10s %16s %14s%n", "n", "ms/snapshot", "ns/entry");
        System.out.println("----------  ----------------  --------------");

        int[] sizes = {10_000, 100_000};
        for (int size : sizes) {
            StudentDirectory directory = new StudentDirectory();
            for (int i = 0; i < size; i++) {
                directory.addStudent(new Student("S-" + i, "Student " + i, i % 101));
            }

            for (int i = 0; i < WARMUP; i++) {
                sink = directory.snapshot().size();
            }

            long[] times = new long[TRIALS];
            for (int trial = 0; trial < TRIALS; trial++) {
                long start = System.nanoTime();
                Map<String, Student> copy = directory.snapshot();
                times[trial] = System.nanoTime() - start;
                sink = copy.size();
            }
            long median = median(times);
            System.out.printf("%-10d %16.3f %14.1f%n",
                    size, median / 1_000_000.0, median / (double) size);
        }
        System.out.println();
    }

    private static void frequencyBenchmark() {
        System.out.println("4) Character frequency counting (FrequencyCounter.letterFrequency)");
        System.out.printf("%-12s %14s %14s%n", "letters", "ms/pass", "ns/char");
        System.out.println("------------  --------------  --------------");

        int[] lengths = {1_000, 10_000, 100_000};
        for (int length : lengths) {
            String text = repeatedAlphabet(length);
            int passes = Math.max(20, 2_000_000 / length);

            for (int i = 0; i < 20; i++) {
                sink = sumCounts(FrequencyCounter.letterFrequency(text));
            }

            long best = medianFrequency(text, passes);
            double msPerPass = best / 1_000_000.0 / passes;
            double nsPerChar = (double) best / passes / length;
            System.out.printf("%-12d %14.4f %14.1f%n", length, msPerPass, nsPerChar);
        }
        System.out.println();
    }

    private static void collisionBenchmark() {
        System.out.println("5) Pathological hashing: every key hashes to bucket 0");
        System.out.printf("%-10s %18s %20s%n", "n", "String-key ns/op", "Colliding-key ns/op");
        System.out.println("----------  ------------------  --------------------");

        int[] sizes = {1_000, 4_000, 16_000};
        for (int size : sizes) {
            Map<String, Integer> normal = new HashMap<>();
            Map<CollidingKey, Integer> colliding = new HashMap<>();
            String[] stringKeys = new String[size];
            CollidingKey[] collidingKeys = new CollidingKey[size];

            for (int i = 0; i < size; i++) {
                stringKeys[i] = "KEY-" + i;
                collidingKeys[i] = new CollidingKey(i);
                normal.put(stringKeys[i], i);
                colliding.put(collidingKeys[i], i);
            }

            for (int i = 0; i < WARMUP; i++) {
                touchNormal(normal, stringKeys);
                touchColliding(colliding, collidingKeys);
            }

            double normalNs = medianNormalGet(normal, stringKeys) / (double) size;
            double collidingNs = medianCollidingGet(colliding, collidingKeys) / (double) size;

            System.out.printf("%-10d %18.1f %20.1f%n", size, normalNs, collidingNs);
        }
    }

    private static Map<String, Integer> buildMap(String[] keys) {
        Map<String, Integer> map = new HashMap<>();
        for (int i = 0; i < keys.length; i++) {
            map.put(keys[i], i);
        }
        return map;
    }

    private static String repeatedAlphabet(int length) {
        StringBuilder text = new StringBuilder(length);
        while (text.length() < length) {
            text.append("abcdefghijklmnopqrstuvwxyz");
        }
        return text.substring(0, length);
    }

    private static int sumCounts(Map<Character, Integer> counts) {
        int total = 0;
        for (int value : counts.values()) {
            total += value;
        }
        return total;
    }

    private static long medianFrequency(String text, int passes) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            long start = System.nanoTime();
            int checksum = 0;
            for (int pass = 0; pass < passes; pass++) {
                checksum += sumCounts(FrequencyCounter.letterFrequency(text));
            }
            times[trial] = System.nanoTime() - start;
            sink = checksum;
        }
        return median(times);
    }

    private static long medianPut(String[] keys) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            Map<String, Integer> map = new HashMap<>();
            long start = System.nanoTime();
            for (int i = 0; i < keys.length; i++) {
                map.put(keys[i], i);
            }
            times[trial] = System.nanoTime() - start;
            sink = map.size();
        }
        return median(times);
    }

    private static long medianGet(Map<String, Integer> map, String[] keys) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            long start = System.nanoTime();
            int sum = 0;
            for (String key : keys) {
                sum += map.get(key);
            }
            times[trial] = System.nanoTime() - start;
            sink = sum;
        }
        return median(times);
    }

    private static long medianRemove(String[] keys) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            Map<String, Integer> map = buildMap(keys);
            long start = System.nanoTime();
            for (String key : keys) {
                map.remove(key);
            }
            times[trial] = System.nanoTime() - start;
            sink = map.size();
        }
        return median(times);
    }

    private static void touchMap(Map<String, Integer> map, String[] targets) {
        int sum = 0;
        for (String target : targets) {
            sum += map.get(target);
        }
        sink = sum;
    }

    private static void touchList(List<String> list, String[] targets) {
        int sum = 0;
        for (String target : targets) {
            sum += list.indexOf(target);
        }
        sink = sum;
    }

    private static void touchNormal(Map<String, Integer> map, String[] keys) {
        int sum = 0;
        for (String key : keys) {
            sum += map.get(key);
        }
        sink = sum;
    }

    private static void touchColliding(Map<CollidingKey, Integer> map, CollidingKey[] keys) {
        int sum = 0;
        for (CollidingKey key : keys) {
            sum += map.get(key);
        }
        sink = sum;
    }

    private static long medianMapGet(Map<String, Integer> map, String[] targets) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            long start = System.nanoTime();
            int sum = 0;
            for (String target : targets) {
                sum += map.get(target);
            }
            times[trial] = System.nanoTime() - start;
            sink = sum;
        }
        return median(times);
    }

    private static long medianListIndexOf(List<String> list, String[] targets) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            long start = System.nanoTime();
            int sum = 0;
            for (String target : targets) {
                sum += list.indexOf(target);
            }
            times[trial] = System.nanoTime() - start;
            sink = sum;
        }
        return median(times);
    }

    private static long medianNormalGet(Map<String, Integer> map, String[] keys) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            long start = System.nanoTime();
            int sum = 0;
            for (String key : keys) {
                sum += map.get(key);
            }
            times[trial] = System.nanoTime() - start;
            sink = sum;
        }
        return median(times);
    }

    private static long medianCollidingGet(Map<CollidingKey, Integer> map, CollidingKey[] keys) {
        long[] times = new long[TRIALS];
        for (int trial = 0; trial < TRIALS; trial++) {
            long start = System.nanoTime();
            int sum = 0;
            for (CollidingKey key : keys) {
                sum += map.get(key);
            }
            times[trial] = System.nanoTime() - start;
            sink = sum;
        }
        return median(times);
    }

    private static long median(long[] values) {
        long[] sorted = Arrays.copyOf(values, values.length);
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    /** A key whose hashCode() is always 0, to force every entry into one bucket. */
    private static final class CollidingKey {
        private final int value;

        private CollidingKey(int value) {
            this.value = value;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof CollidingKey && ((CollidingKey) other).value == value;
        }
    }
}
