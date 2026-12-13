package inventory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Generic binary search tree keyed by a comparable key.
 *
 * <p>Contract summary:
 * <ul>
 *   <li>keys and values are non-null;</li>
 *   <li>an equal key replaces the value without increasing size;</li>
 *   <li>range search is inclusive and returns values in ascending key order;</li>
 *   <li>delete returns true only when the key was present;</li>
 *   <li>height is -1 for an empty tree and 0 for a leaf.</li>
 * </ul>
 *
 * <p>Every subtree satisfies: all keys in the left subtree are strictly less
 * than the node key, and all keys in the right subtree are strictly greater.
 *
 * @param <K> comparable key type
 * @param <V> value type
 */
public class BinarySearchTree<K extends Comparable<? super K>, V> {
    private BSTNode<K, V> root;
    private int size;

    public BinarySearchTree() {
        root = null;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    /**
     * Inserts a new key or replaces the value at an equal key.
     * Replacing does not increase {@link #size()}.
     */
    public void put(K key, V value) {
        requireKey(key);
        if (value == null) {
            throw new NullPointerException("value must not be null");
        }
        root = put(root, key, value);
    }

    private BSTNode<K, V> put(BSTNode<K, V> node, K key, V value) {
        if (node == null) {
            size++;
            return new BSTNode<>(key, value);
        }

        int comparison = key.compareTo(node.getKey());
        if (comparison < 0) {
            node.setLeft(put(node.getLeft(), key, value));
        } else if (comparison > 0) {
            node.setRight(put(node.getRight(), key, value));
        } else {
            node.setValue(value);
        }
        return node;
    }

    /**
     * Returns the value stored at {@code key}, or null when the key is absent.
     */
    public V get(K key) {
        requireKey(key);
        return get(root, key);
    }

    private V get(BSTNode<K, V> node, K key) {
        if (node == null) {
            return null;
        }

        int comparison = key.compareTo(node.getKey());
        if (comparison < 0) {
            return get(node.getLeft(), key);
        }
        if (comparison > 0) {
            return get(node.getRight(), key);
        }
        return node.getValue();
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    /**
     * Returns values whose keys are in {@code [min, max]}, in ascending key
     * order. An inverted range returns an empty list instead of throwing.
     */
    public List<V> rangeSearch(K min, K max) {
        requireKey(min);
        requireKey(max);

        List<V> result = new ArrayList<>();
        if (min.compareTo(max) > 0) {
            return result;
        }
        rangeSearch(root, min, max, result);
        return result;
    }

    private void rangeSearch(BSTNode<K, V> node, K min, K max, List<V> result) {
        if (node == null) {
            return;
        }

        K key = node.getKey();

        // If min < key, the left subtree may still contain keys >= min.
        if (min.compareTo(key) < 0) {
            rangeSearch(node.getLeft(), min, max, result);
        }

        if (min.compareTo(key) <= 0 && key.compareTo(max) <= 0) {
            result.add(node.getValue());
        }

        // If key < max, the right subtree may still contain keys <= max.
        if (key.compareTo(max) < 0) {
            rangeSearch(node.getRight(), min, max, result);
        }
    }

    /**
     * Deletes {@code key} if present. Returns whether a node was removed.
     *
     * <p>Three structural cases are handled: leaf, one child, and two children.
     * In the two-child case the in-order successor (minimum of the right
     * subtree) replaces the removed node. Removing that successor is the
     * one-child/leaf case; its right child is reattached to the successor's
     * parent.
     */
    public boolean delete(K key) {
        requireKey(key);
        int before = size;
        root = delete(root, key);
        return size < before;
    }

    private BSTNode<K, V> delete(BSTNode<K, V> node, K key) {
        if (node == null) {
            return null;
        }

        int comparison = key.compareTo(node.getKey());
        if (comparison < 0) {
            node.setLeft(delete(node.getLeft(), key));
        } else if (comparison > 0) {
            node.setRight(delete(node.getRight(), key));
        } else {
            // Case 1: no left child. The right child (possibly null) moves up.
            if (node.getLeft() == null) {
                size--;
                return node.getRight();
            }
            // Case 2: no right child. The left child moves up.
            if (node.getRight() == null) {
                size--;
                return node.getLeft();
            }
            // Case 3: two children. Copy the successor's entry, then unlink
            // the successor from the right subtree.
            BSTNode<K, V> successor = minNode(node.getRight());
            node.setKey(successor.getKey());
            node.setValue(successor.getValue());
            node.setRight(deleteMin(node.getRight()));
        }
        return node;
    }

    /**
     * Removes the minimum node of a non-null subtree and returns the new
     * subtree root. The minimum has no left child; its right child (if any)
     * is reattached at the position the minimum occupied.
     */
    private BSTNode<K, V> deleteMin(BSTNode<K, V> node) {
        if (node.getLeft() == null) {
            size--;
            return node.getRight();
        }
        node.setLeft(deleteMin(node.getLeft()));
        return node;
    }

    private BSTNode<K, V> minNode(BSTNode<K, V> node) {
        BSTNode<K, V> current = node;
        while (current.getLeft() != null) {
            current = current.getLeft();
        }
        return current;
    }

    public List<V> preOrder() {
        List<V> result = new ArrayList<>(size);
        preOrder(root, result);
        return result;
    }

    private void preOrder(BSTNode<K, V> node, List<V> result) {
        if (node == null) {
            return;
        }
        result.add(node.getValue());
        preOrder(node.getLeft(), result);
        preOrder(node.getRight(), result);
    }

    public List<V> inOrder() {
        List<V> result = new ArrayList<>(size);
        inOrder(root, result);
        return result;
    }

    private void inOrder(BSTNode<K, V> node, List<V> result) {
        if (node == null) {
            return;
        }
        inOrder(node.getLeft(), result);
        result.add(node.getValue());
        inOrder(node.getRight(), result);
    }

    public List<V> postOrder() {
        List<V> result = new ArrayList<>(size);
        postOrder(root, result);
        return result;
    }

    private void postOrder(BSTNode<K, V> node, List<V> result) {
        if (node == null) {
            return;
        }
        postOrder(node.getLeft(), result);
        postOrder(node.getRight(), result);
        result.add(node.getValue());
    }

    public List<V> levelOrder() {
        List<V> result = new ArrayList<>(size);
        if (root == null) {
            return result;
        }

        ArrayDeque<BSTNode<K, V>> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            BSTNode<K, V> node = queue.remove();
            result.add(node.getValue());
            if (node.getLeft() != null) {
                queue.add(node.getLeft());
            }
            if (node.getRight() != null) {
                queue.add(node.getRight());
            }
        }
        return result;
    }

    /**
     * Height in edges: -1 for an empty tree, 0 for a leaf.
     */
    public int height() {
        return height(root);
    }

    private int height(BSTNode<K, V> node) {
        if (node == null) {
            return -1;
        }
        return 1 + Math.max(height(node.getLeft()), height(node.getRight()));
    }

    public K minKey() {
        if (root == null) {
            throw new NoSuchElementException("tree is empty");
        }
        return minNode(root).getKey();
    }

    public K maxKey() {
        if (root == null) {
            throw new NoSuchElementException("tree is empty");
        }
        BSTNode<K, V> current = root;
        while (current.getRight() != null) {
            current = current.getRight();
        }
        return current.getKey();
    }

    /**
     * Checks the strict BST ordering invariant for every subtree.
     */
    public boolean isValidBst() {
        return isValidBst(root, null, null);
    }

    private boolean isValidBst(BSTNode<K, V> node, K low, K high) {
        if (node == null) {
            return true;
        }
        K key = node.getKey();
        if (low != null && key.compareTo(low) <= 0) {
            return false;
        }
        if (high != null && key.compareTo(high) >= 0) {
            return false;
        }
        return isValidBst(node.getLeft(), low, key)
                && isValidBst(node.getRight(), key, high);
    }

    private static void requireKey(Object key) {
        if (key == null) {
            throw new NullPointerException("key must not be null");
        }
    }
}
