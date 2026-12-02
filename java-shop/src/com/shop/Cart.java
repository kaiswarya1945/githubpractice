package com.shop;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Holds products and quantities and calculates totals. */
public class Cart {
    private static final double FREE_SHIPPING_OVER = 75.0;
    private static final double SHIPPING_FEE = 6.50;
    private static final double TAX_RATE = 0.08;

    private final Map<Product, Integer> items = new LinkedHashMap<>();

    public void add(Product p) { items.merge(p, 1, Integer::sum); }

    /** Change quantity by delta; the item is removed when it reaches zero. */
    public void change(Product p, int delta) {
        items.computeIfPresent(p, (k, qty) -> qty + delta <= 0 ? null : qty + delta);
    }

    public void remove(Product p) { items.remove(p); }
    public void clear() { items.clear(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public Map<Product, Integer> items() { return Collections.unmodifiableMap(items); }

    public double subtotal() {
        return items.entrySet().stream().mapToDouble(e -> e.getKey().price() * e.getValue()).sum();
    }
    public double shipping() { return isEmpty() || subtotal() >= FREE_SHIPPING_OVER ? 0 : SHIPPING_FEE; }
    public double tax() { return subtotal() * TAX_RATE; }
    public double total() { return subtotal() + shipping() + tax(); }
}
