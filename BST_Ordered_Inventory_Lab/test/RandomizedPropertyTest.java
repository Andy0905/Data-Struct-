package test;

import inventory.BinarySearchTree;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

/**
 * Randomized property check against java.util.TreeMap.
 * Run with: java -cp out test.RandomizedPropertyTest
 */
public final class RandomizedPropertyTest {
    private RandomizedPropertyTest() {
    }

    public static void main(String[] args) {
        Random random = new Random(211);
        BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
        TreeMap<Integer, Integer> reference = new TreeMap<>();

        for (int step = 1; step <= 20_000; step++) {
            int operation = random.nextInt(4);
            int key = random.nextInt(100);

            if (operation == 0) {
                int value = step;
                tree.put(key, value);
                reference.put(key, value);
            } else if (operation == 1) {
                boolean expected = reference.remove(key) != null;
                boolean actual = tree.delete(key);
                TestSupport.assertEquals(expected, actual, "delete(" + key + ") at step " + step);
            } else if (operation == 2) {
                TestSupport.assertEquals(reference.get(key), tree.get(key),
                        "get(" + key + ") at step " + step);
            } else {
                int min = random.nextInt(120) - 10;
                int max = random.nextInt(120) - 10;
                List<Integer> expected;
                if (min > max) {
                    expected = List.of();
                } else {
                    expected = new ArrayList<>(reference.subMap(min, true, max, true).values());
                }
                TestSupport.assertEquals(expected, tree.rangeSearch(min, max),
                        "range(" + min + "," + max + ") at step " + step);
            }

            if (step % 100 == 0) {
                TestSupport.assertEquals(reference.size(), tree.size(), "size at step " + step);
                TestSupport.assertEquals(new ArrayList<>(reference.values()), tree.inOrder(),
                        "in-order at step " + step);
                TestSupport.assertTrue(tree.isValidBst(), "BST invariant at step " + step);
            }
        }

        System.out.println("Randomized check: 20,000 operations passed.");
        System.out.println("Final size: " + tree.size() + ", height: " + tree.height()
                + ", invariant valid: " + tree.isValidBst());
    }
}
