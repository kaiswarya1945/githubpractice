#!/bin/sh
cd "$(dirname "$0")"
mkdir -p out
javac -d out src/com/shop/*.java && java -cp out com.shop.ShopApp
