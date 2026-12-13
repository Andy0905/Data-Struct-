package inventory;

import java.util.List;

/**
 * Inventory index keyed by price in cents.
 *
 * <p>The lab contract gives the BST a comparable price key and a product value.
 * Equal prices therefore replace the previous product at that exact price.
 */
public final class InventoryIndex {
    private final BinarySearchTree<Long, Product> byPrice = new BinarySearchTree<>();

    public void add(Product product) {
        if (product == null) {
            throw new NullPointerException("product must not be null");
        }
        byPrice.put(product.priceCents(), product);
    }

    public Product findByPrice(long priceCents) {
        return byPrice.get(priceCents);
    }

    public List<Product> inPriceRange(long minCents, long maxCents) {
        return byPrice.rangeSearch(minCents, maxCents);
    }

    public List<Product> productsInOrder() {
        return byPrice.inOrder();
    }

    public boolean discontinue(long priceCents) {
        return byPrice.delete(priceCents);
    }

    public int size() {
        return byPrice.size();
    }

    public int height() {
        return byPrice.height();
    }

    public boolean isValid() {
        return byPrice.isValidBst();
    }
}
