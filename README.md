# SuperGest

Supermarket inventory and sales management system, written in Java with a MySQL database.
Project 4 of the course Java Programming II, Institut Saint Jean, 2026/2027.

This version contains the common architecture and **Module 2: Products, Suppliers and Purchasing**.

| Module | State |
|---|---|
| 1. Users, security and administration | Login, sessions, roles and audit records only; user management to be added |
| 2. Products, suppliers and purchasing | Complete |
| 3. Inventory and stock transfers | Stock increase on delivery only; the rest to be added |
| 4. Point of sale, customers and sales reports | To be added |

## Requirements

- JDK 17 or later
- MySQL Server 8.0.16 or later
- Maven 3.8 or later (already included in IntelliJ IDEA)

## Installation

1. **Choose a password** for the application's MySQL account and write it in
   `database/00_create_database.sql` in place of `CHANGE_ME`. Do not commit that change.

2. **Create the database.** In MySQL Workbench, connected as root, open and execute these files in order:
   1. `database/00_create_database.sql`
   2. `database/01_schema.sql`
   3. `database/02_sample_data.sql`

   If Workbench says "No database selected", double-click `supergest` in the list of schemas first.

3. **Configure the application.** Copy `config/database.properties.example` to
   `config/database.properties` and write the same password in it. Git ignores this file.

4. **Start the application**, from the project folder:

   ```
   mvn javafx:run
   ```

   In IntelliJ IDEA, you can also run the class `cm.isj.supergest.Launcher`.

## Demo accounts

| Username | Password | Role |
|---|---|---|
| manager | Manager@2026 | Manager |
| officer | Officer@2026 | Purchasing officer |
| store | Store@2026 | Storekeeper |
| cashier | Cashier@2026 | Cashier |
| admin | Admin@2026 | Administrator |

## Tests

`mvn test` runs the unit tests. The integration tests also need a second database:

```sql
CREATE DATABASE supergest_test;
GRANT ALL ON supergest_test.* TO 'supergest_app'@'localhost';
```

Then copy `config/test-database.properties.example` to `config/test-database.properties`.
Without this file, the integration tests are skipped. They erase the test database each time.

## Documentation

- [Architecture](docs/ARCHITECTURE.md): layers, packages, connection, transactions, security
- [Module 2](docs/MODULE_2.md): use cases, business rules, tables, tests
- [UML diagrams](docs/uml): PlantUML sources and images

## Common problems

| Message | Solution |
|---|---|
| Configuration file not found | Do step 3. Run the application from the project folder. |
| The database server cannot be reached | Start the MySQL service; check the user and password in the configuration file. |
| JavaFX runtime components are missing | Run `Launcher` instead of `SuperGestApp`, or use `mvn javafx:run`. |
