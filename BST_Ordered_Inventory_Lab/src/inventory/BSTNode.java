package inventory;

/**
 * One node in a binary search tree.
 *
 * <p>A node owns a non-null comparable key, a value, and references to its
 * left and right children. The key is mutable only because the two-child
 * delete operation copies the in-order successor's key/value pair into the
 * node being removed before unlinking the successor.
 *
 * @param <K> comparable key type
 * @param <V> value type stored with the key
 */
public class BSTNode<K extends Comparable<? super K>, V> {
    private K key;
    private V value;
    private BSTNode<K, V> left;
    private BSTNode<K, V> right;

    public BSTNode(K key, V value) {
        this(key, value, null, null);
    }

    public BSTNode(K key, V value, BSTNode<K, V> left, BSTNode<K, V> right) {
        if (key == null) {
            throw new NullPointerException("key must not be null");
        }
        this.key = key;
        this.value = value;
        this.left = left;
        this.right = right;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public BSTNode<K, V> getLeft() {
        return left;
    }

    public BSTNode<K, V> getRight() {
        return right;
    }

    public void setKey(K key) {
        if (key == null) {
            throw new NullPointerException("key must not be null");
        }
        this.key = key;
    }

    public void setValue(V value) {
        this.value = value;
    }

    public void setLeft(BSTNode<K, V> left) {
        this.left = left;
    }

    public void setRight(BSTNode<K, V> right) {
        this.right = right;
    }

    @Override
    public String toString() {
        return String.valueOf(key) + "=" + value;
    }
}
