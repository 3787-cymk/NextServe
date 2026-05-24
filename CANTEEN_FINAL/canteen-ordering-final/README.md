# Canteen Management System (Final)

Features:
- User registration & login
- Menu with attractive cards and images
- Add to cart and place order
- Orders saved in MySQL with 4 statuses: PLACED, CONFIRMED, BAKING, READY
- Users can edit or cancel orders only while status is PLACED

How to run:
1. Install JDK 17+, Maven, MySQL.
2. Create DB: `CREATE DATABASE canteen_db;`
3. Update `src/main/resources/application.properties` with your MySQL username & password.
4. Optionally run `src/main/resources/schema-and-data.sql` to seed menu items.
5. Run: `mvn clean package` then `mvn spring-boot:run`
6. Open: http://localhost:8080/register -> create account, then login and use the app.
