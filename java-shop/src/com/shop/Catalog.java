package com.shop;

import java.util.List;

/** Sample product data. Replace with a database or file later. */
public final class Catalog {
    private Catalog() { }

    public static final List<Product> PRODUCTS = List.of(
        new Product(1, "Morning mug", "Mugs", 24),
        new Product(2, "Speckle mug", "Mugs", 26),
        new Product(3, "Tall latte mug", "Mugs", 29),
        new Product(4, "Noodle bowl", "Bowls", 34),
        new Product(5, "Cereal bowl", "Bowls", 28),
        new Product(6, "Serving bowl", "Bowls", 58),
        new Product(7, "Dinner plate", "Plates", 32),
        new Product(8, "Side plate", "Plates", 22),
        new Product(9, "Platter", "Plates", 64),
        new Product(10, "Bud vase", "Vases", 38),
        new Product(11, "Round vase", "Vases", 72),
        new Product(12, "Tall floor vase", "Vases", 128)
    );
}
