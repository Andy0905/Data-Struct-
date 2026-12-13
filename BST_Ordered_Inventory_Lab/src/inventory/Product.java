package inventory;

import java.util.Locale;

/**
 * A product record stored as the value in the inventory BST.
 * Money is represented in integer cents so comparisons and ranges are exact.
 */
public record Product(String sku, String name, long priceCents) {
    public Product {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (priceCents < 0) {
            throw new IllegalArgumentException("priceCents must be non-negative");
        }
    }

    public String priceText() {
        return String.format(Locale.US, "$%.2f", priceCents / 100.0);
    }

    @Override
    public String toString() {
        return sku + " " + name + " " + priceText();
    }
}
