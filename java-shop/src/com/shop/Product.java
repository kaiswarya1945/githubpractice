package com.shop;

/** An item for sale. Records give us equals/hashCode/toString for free (Java 16+). */
public record Product(int id, String name, String category, double price) { }
