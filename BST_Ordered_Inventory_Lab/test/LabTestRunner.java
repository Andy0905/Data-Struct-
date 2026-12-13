package test;

import inventory.BSTNode;
import inventory.BinarySearchTree;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Dependency-free acceptance tests for the BST inventory lab.
 * Run with: java -cp out test.LabTestRunner
 */
public final class LabTestRunner {
    private LabTestRunner() {
    }

    public static void main(String[] args) {
        TestReporter reporter = new TestReporter();

        reporter.run("empty tree: size, height, misses, delete, traversals, range", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            TestSupport.assertEquals(0, tree.size(), "empty size");
            TestSupport.assertTrue(tree.isEmpty(), "empty tree should report isEmpty");
            TestSupport.assertEquals(-1, tree.height(), "empty height convention");
            TestSupport.assertNull(tree.get(10), "missing get returns null");
            TestSupport.assertFalse(tree.delete(10), "delete missing returns false");
            TestSupport.assertEquals(List.of(), tree.inOrder(), "empty in-order");
            TestSupport.assertEquals(List.of(), tree.preOrder(), "empty pre-order");
            TestSupport.assertEquals(List.of(), tree.postOrder(), "empty post-order");
            TestSupport.assertEquals(List.of(), tree.levelOrder(), "empty level-order");
            TestSupport.assertEquals(List.of(), tree.rangeSearch(1, 99), "empty range");
            TestSupport.assertTrue(tree.isValidBst(), "empty tree is a valid BST");
        });

        reporter.run("null keys and values are rejected", () -> {
            BinarySearchTree<Integer, String> tree = new BinarySearchTree<>();
            TestSupport.assertThrows(NullPointerException.class, () -> tree.put(null, "x"), "put null key");
            TestSupport.assertThrows(NullPointerException.class, () -> tree.put(1, null), "put null value");
            TestSupport.assertThrows(NullPointerException.class, () -> tree.get(null), "get null key");
            TestSupport.assertThrows(NullPointerException.class, () -> tree.delete(null), "delete null key");
            TestSupport.assertThrows(NullPointerException.class, () -> tree.rangeSearch(null, 5), "range null min");
            TestSupport.assertThrows(NullPointerException.class, () -> tree.rangeSearch(1, null), "range null max");
            TestSupport.assertThrows(NullPointerException.class,
                    () -> new BSTNode<Integer, String>(null, "x"), "node null key");
            TestSupport.assertEquals(0, tree.size(), "rejected puts must not change size");
        });

        reporter.run("ordering: pre/in/post/level traversals and height", () -> {
            BinarySearchTree<Integer, Integer> tree = sampleTree();
            TestSupport.assertEquals(8, tree.size(), "sample size");
            TestSupport.assertEquals(List.of(40, 20, 10, 30, 70, 55, 60, 85), tree.preOrder(), "pre-order");
            TestSupport.assertEquals(List.of(10, 20, 30, 40, 55, 60, 70, 85), tree.inOrder(), "in-order");
            TestSupport.assertEquals(List.of(10, 30, 20, 60, 55, 85, 70, 40), tree.postOrder(), "post-order");
            TestSupport.assertEquals(List.of(40, 20, 70, 10, 30, 55, 85, 60), tree.levelOrder(), "level-order");
            TestSupport.assertEquals(3, tree.height(), "sample height");
            TestSupport.assertEquals(10, tree.minKey(), "min key");
            TestSupport.assertEquals(85, tree.maxKey(), "max key");
            TestSupport.assertTrue(tree.isValidBst(), "sample tree invariant");
        });

        reporter.run("duplicate key replaces value and does not increase size", () -> {
            BinarySearchTree<Integer, String> tree = new BinarySearchTree<>();
            tree.put(40, "original");
            tree.put(20, "left");
            tree.put(40, "replacement");
            TestSupport.assertEquals(2, tree.size(), "duplicate put must not grow size");
            TestSupport.assertEquals("replacement", tree.get(40), "duplicate value replaced");
            TestSupport.assertEquals(List.of("left", "replacement"), tree.inOrder(), "in-order after replacement");
            TestSupport.assertEquals(1, tree.height(), "height after replacement");
            TestSupport.assertTrue(tree.isValidBst(), "tree valid after replacement");
        });

        reporter.run("range search is inclusive and ascending", () -> {
            BinarySearchTree<Integer, Integer> tree = sampleTree();
            TestSupport.assertEquals(List.of(30, 40, 55, 60), tree.rangeSearch(25, 60), "25..60");
            TestSupport.assertEquals(List.of(20, 30, 40), tree.rangeSearch(20, 40), "both endpoints included");
            TestSupport.assertEquals(List.of(40), tree.rangeSearch(40, 40), "single exact endpoint");
            TestSupport.assertEquals(List.of(30, 40), tree.rangeSearch(26, 54), "interior bounds");
            TestSupport.assertEquals(List.of(85), tree.rangeSearch(85, 85), "max endpoint included");
            TestSupport.assertEquals(tree.inOrder(), tree.rangeSearch(0, 100), "full range equals in-order");
        });

        reporter.run("range search: inverted, empty, and outside ranges", () -> {
            BinarySearchTree<Integer, Integer> tree = sampleTree();
            TestSupport.assertEquals(List.of(), tree.rangeSearch(60, 25), "inverted range");
            TestSupport.assertEquals(List.of(), tree.rangeSearch(41, 41), "missing exact key");
            TestSupport.assertEquals(List.of(), tree.rangeSearch(86, 100), "above maximum");
            TestSupport.assertEquals(List.of(), tree.rangeSearch(0, 9), "below minimum");
            TestSupport.assertEquals(List.of(), tree.rangeSearch(56, 59), "gap range");
        });

        reporter.run("delete leaf", () -> {
            BinarySearchTree<Integer, Integer> tree = sampleTree();
            TestSupport.assertTrue(tree.delete(10), "leaf delete should return true");
            TestSupport.assertEquals(7, tree.size(), "size after leaf delete");
            TestSupport.assertEquals(List.of(20, 30, 40, 55, 60, 70, 85), tree.inOrder(), "in-order after leaf delete");
            TestSupport.assertNull(tree.get(10), "deleted leaf is gone");
            TestSupport.assertTrue(tree.isValidBst(), "tree valid after leaf delete");
        });

        reporter.run("delete node with one child", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            for (int key : new int[]{50, 30, 70, 20}) {
                tree.put(key, key);
            }
            TestSupport.assertTrue(tree.delete(30), "one-child delete should return true");
            TestSupport.assertEquals(3, tree.size(), "size after one-child delete");
            TestSupport.assertEquals(List.of(20, 50, 70), tree.inOrder(), "in-order after one-child delete");
            TestSupport.assertTrue(tree.isValidBst(), "tree valid after one-child delete");
        });

        reporter.run("delete root with two children (successor case)", () -> {
            BinarySearchTree<Integer, Integer> tree = sampleTree();
            TestSupport.assertTrue(tree.delete(40), "two-child root delete should return true");
            TestSupport.assertEquals(7, tree.size(), "size after two-child delete");
            TestSupport.assertEquals(List.of(10, 20, 30, 55, 60, 70, 85), tree.inOrder(),
                    "in-order after promoting successor 55");
            TestSupport.assertNull(tree.get(40), "old root key is gone");
            TestSupport.assertEquals(55, tree.get(55), "successor remains present");
            TestSupport.assertEquals(60, tree.get(60), "successor's right child remains present");
            TestSupport.assertTrue(tree.isValidBst(), "tree valid after two-child delete");
        });

        reporter.run("delete root whose successor has a right child", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            for (int key : new int[]{40, 60, 50, 55}) {
                tree.put(key, key);
            }
            TestSupport.assertTrue(tree.delete(40), "successor-right delete should return true");
            TestSupport.assertEquals(List.of(50, 55, 60), tree.inOrder(),
                    "successor's right child must be reattached");
            TestSupport.assertEquals(3, tree.size(), "size after successor-right delete");
            TestSupport.assertEquals(2, tree.height(), "height after successor-right delete");
            TestSupport.assertTrue(tree.isValidBst(), "tree valid after successor-right delete");
        });

        reporter.run("delete root with one child and delete only node", () -> {
            BinarySearchTree<Integer, Integer> rootWithChild = new BinarySearchTree<>();
            for (int key : new int[]{40, 60, 70}) {
                rootWithChild.put(key, key);
            }
            TestSupport.assertTrue(rootWithChild.delete(40), "root one-child delete");
            TestSupport.assertEquals(List.of(60, 70), rootWithChild.inOrder(), "child becomes root");
            TestSupport.assertTrue(rootWithChild.isValidBst(), "valid after root one-child delete");

            BinarySearchTree<Integer, Integer> onlyNode = new BinarySearchTree<>();
            onlyNode.put(5, 5);
            TestSupport.assertTrue(onlyNode.delete(5), "only-node delete");
            TestSupport.assertEquals(0, onlyNode.size(), "only-node size");
            TestSupport.assertEquals(-1, onlyNode.height(), "only-node empty height");
        });

        reporter.run("delete missing key leaves tree unchanged", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            for (int key : new int[]{5, 3, 8}) {
                tree.put(key, key);
            }
            TestSupport.assertFalse(tree.delete(4), "missing delete returns false");
            TestSupport.assertEquals(3, tree.size(), "missing delete keeps size");
            TestSupport.assertEquals(List.of(3, 5, 8), tree.inOrder(), "missing delete keeps contents");
            TestSupport.assertTrue(tree.isValidBst(), "tree valid after missing delete");
        });

        reporter.run("degenerate sorted insertion produces a chain", () -> {
            BinarySearchTree<Integer, Integer> ascending = new BinarySearchTree<>();
            for (int key = 1; key <= 10; key++) {
                ascending.put(key, key);
            }
            TestSupport.assertEquals(10, ascending.size(), "ascending size");
            TestSupport.assertEquals(9, ascending.height(), "ascending height n-1");
            TestSupport.assertEquals(10, ascending.get(10), "ascending deepest lookup");
            TestSupport.assertEquals(range(1, 10), ascending.inOrder(), "ascending in-order");
            TestSupport.assertTrue(ascending.isValidBst(), "ascending tree valid");

            BinarySearchTree<Integer, Integer> descending = new BinarySearchTree<>();
            for (int key = 10; key >= 1; key--) {
                descending.put(key, key);
            }
            TestSupport.assertEquals(9, descending.height(), "descending height n-1");
            TestSupport.assertTrue(descending.isValidBst(), "descending tree valid");
        });

        reporter.run("generic string keys and clear()", () -> {
            BinarySearchTree<String, Integer> tree = new BinarySearchTree<>();
            tree.put("banana", 2);
            tree.put("apple", 1);
            tree.put("cherry", 3);
            TestSupport.assertEquals(List.of(1, 2, 3), tree.inOrder(), "string-key in-order");
            TestSupport.assertEquals(2, tree.get("banana"), "string-key get");
            tree.clear();
            TestSupport.assertEquals(0, tree.size(), "clear size");
            TestSupport.assertEquals(-1, tree.height(), "clear height");
            TestSupport.assertEquals(List.of(), tree.inOrder(), "clear contents");
            TestSupport.assertThrows(NoSuchElementException.class, tree::minKey, "minKey on empty");
            TestSupport.assertThrows(NoSuchElementException.class, tree::maxKey, "maxKey on empty");
        });

        System.exit(reporter.finish("Acceptance tests"));
    }

    private static BinarySearchTree<Integer, Integer> sampleTree() {
        BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
        for (int key : new int[]{40, 20, 70, 10, 30, 55, 85, 60}) {
            tree.put(key, key);
        }
        return tree;
    }

    private static List<Integer> range(int first, int last) {
        List<Integer> values = new ArrayList<>();
        for (int value = first; value <= last; value++) {
            values.add(value);
        }
        return values;
    }
}
