package test;

import inventory.BinarySearchTree;

import java.util.List;

/**
 * Student-authored test written before the src/ implementation was completed.
 * It covers the inclusive range boundary, the empty-tree range, and the
 * root-deletion successor-with-right-child pointer repair.
 *
 * Run with: java -cp out test.StudentAuthoredTest
 */
public final class StudentAuthoredTest {
    private StudentAuthoredTest() {
    }

    public static void main(String[] args) {
        TestReporter reporter = new TestReporter();

        reporter.run("rangeSearch keeps both inclusive endpoints", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            for (int key : new int[]{10, 20, 30, 40, 50}) {
                tree.put(key, key);
            }
            TestSupport.assertEquals(List.of(20, 30, 40), tree.rangeSearch(20, 40),
                    "range 20..40 must keep 20 and 40");
        });

        reporter.run("rangeSearch on an empty tree is empty", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            TestSupport.assertEquals(List.of(), tree.rangeSearch(25, 60),
                    "empty tree has no values in range");
        });

        reporter.run("root delete promotes successor and keeps successor.right", () -> {
            BinarySearchTree<Integer, Integer> tree = new BinarySearchTree<>();
            for (int key : new int[]{40, 60, 50, 55}) {
                tree.put(key, key);
            }
            TestSupport.assertTrue(tree.delete(40), "root 40 should be deleted");
            TestSupport.assertEquals(List.of(50, 55, 60), tree.inOrder(),
                    "successor 50 replaces 40 and 55 stays in the tree");
            TestSupport.assertEquals(3, tree.size(), "size must shrink by one");
            TestSupport.assertTrue(tree.isValidBst(), "pointer repair must preserve the invariant");
        });

        System.exit(reporter.finish("Student-authored tests (written before Build)"));
    }
}
