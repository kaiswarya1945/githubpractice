@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\com\shop\*.java && java -cp out com.shop.ShopApp
pause
