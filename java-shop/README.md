# Glaze & Grain - Java E-commerce Demo

A desktop shop built with plain Java and Swing. No Maven, no downloads, no internet needed.

## Requirements
JDK 17 or newer (the JDK, not just the JRE). Check with:

    java -version
    javac -version

Get one free from https://adoptium.net if needed.

## Run it

Windows:  double-click `run.bat`  (or run it in Command Prompt)
Mac/Linux: `chmod +x run.sh && ./run.sh`

Or manually:

    mkdir out
    javac -d out src/com/shop/*.java
    java -cp out com.shop.ShopApp

## What it does
- Browse 12 products, search by name, filter by category
- Add to cart, change quantities, remove items
- Subtotal, shipping (free over $75), 8% tax and total
- Checkout form; each order is appended to `orders.txt`

## Project layout
    src/com/shop/Product.java   product data (record)
    src/com/shop/Catalog.java   sample products - edit this to add your own
    src/com/shop/Cart.java      cart and price logic
    src/com/shop/ShopApp.java   Swing user interface and main()

## Ideas to extend
Store products in a database (JDBC + SQLite), add user login, product images,
discount codes, or turn Cart/Catalog into a REST API with Spring Boot.
