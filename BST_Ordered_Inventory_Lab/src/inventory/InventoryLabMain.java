package inventory;

import java.util.List;

/**
 * Small demonstration of the ordered inventory index.
 */
public final class InventoryLabMain {
    private InventoryLabMain() {
    }

    public static void main(String[] args) {
        InventoryIndex inventory = new InventoryIndex();
        inventory.add(new Product("SKU-4000", "Desk Lamp", 4000));
        inventory.add(new Product("SKU-2000", "Notebook", 2000));
        inventory.add(new Product("SKU-7000", "Backpack", 7000));
        inventory.add(new Product("SKU-1000", "Pen", 1000));
        inventory.add(new Product("SKU-3000", "Marker", 3000));
        inventory.add(new Product("SKU-5500", "USB Cable", 5500));
        inventory.add(new Product("SKU-8500", "Headphones", 8500));
        inventory.add(new Product("SKU-6000", "Mouse", 6000));

        System.out.println("Ordered inventory demo");
        System.out.println("Size: " + inventory.size());
        System.out.println("Height: " + inventory.height());
        System.out.println("Valid BST: " + inventory.isValid());
        System.out.println();
        System.out.println("Products in ascending price order:");
        for (Product product : inventory.productsInOrder()) {
            System.out.println("  " + product);
        }

        long min = 2500;
        long max = 6000;
        System.out.println();
        System.out.println("Inclusive range " + money(min) + " .. " + money(max) + ":");
        List<Product> matches = inventory.inPriceRange(min, max);
        for (Product product : matches) {
            System.out.println("  " + product);
        }

        System.out.println();
        System.out.println("Delete price " + money(4000) + ": " + inventory.discontinue(4000));
        System.out.println("After deletion, in-order:");
        for (Product product : inventory.productsInOrder()) {
            System.out.println("  " + product);
        }
        System.out.println("Size: " + inventory.size() + ", height: " + inventory.height()
                + ", valid BST: " + inventory.isValid());
    }

    private static String money(long cents) {
        return String.format(java.util.Locale.US, "$%.2f", cents / 100.0);
    }
}
