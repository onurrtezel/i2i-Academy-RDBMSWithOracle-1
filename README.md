# i2i Academy - RDBMS with Oracle (i2i-Academy-RDBMSWithOracle-1)

## Project Purpose and Scope
This project is developed as part of the i2i Academy training program. The primary objective is to demonstrate the fundamentals of Relational Databases by orchestrating an **Oracle Database XE (21c)** via Docker and implementing a **Spring Boot Java REST API** client. 

The scope of this project includes:
- **Local Environment:** Docker-compose setup for Oracle XE and Spring Boot.
- **Database Migration:** Automated schema and package creation using **Liquibase**.
- **PL/SQL Implementation:** Advanced PL/SQL package (`BOOK_OPERATIONS`) for parsing raw strings into XML/JSON, enforcing business validations, exception handling, inserting data into normalized tables (`AUTHORS`, `PUBLISHERS`, `BOOKS`), and triggering row-level audit logs (`AUDIT_LOGS`).
- **Java Implementation:** Exposing RESTful endpoints (`POST /api/books/import` and `GET /api/books`) to execute the PL/SQL procedures and fetch the normalized data as a JSON array using Oracle JDBC driver.

## How to Run

1. Ensure you have Docker and Docker Compose installed on your system.
2. Clone the repository and navigate to the project directory.
3. Start the application and the Oracle database using Docker Compose:
   ```bash
   docker compose up --build -d
   ```
4. The Oracle Database (XEPDB1) will start on port `1521` and the Spring Boot application will start on port `8080`. Note that the Spring Boot application will wait for the database to be healthy before starting. Liquibase will automatically create the tables and PL/SQL packages.

## How to Test

You can test the application using the following cURL commands.

**1. Import Data (POST Request):**
```bash
curl -X POST http://localhost:8080/api/books/import \
-H "Content-Type: text/plain" \
-d "Yuzuklerin Efendisi;J.R.R. Tolkien;Allen and Unwin|1984;George Orwell;Secker and Warburg|Simyaci;Paulo Coelho;Can Yayinlari"
```

**2. Fetch Data (GET Request):**
```bash
curl -s http://localhost:8080/api/books
```

---

## 3.1.1. Theoretical Knowledge

### 1. What are the major differences between Relational and Non-Relational databases?
Relational databases (RDBMS) store data in structured tables with predefined schemas and rely on relationships, enforcing strong ACID consistency. Non-relational databases (NoSQL) store unstructured or semi-structured data in formats like documents, key-value pairs, or graphs, prioritizing schema flexibility and horizontal scalability.

### 2. Why do we still need traditional relational databases instead of storing all our data in In-Memory Data Grids like Apache Ignite? What are the architectural tradeoffs?
While In-Memory Data Grids (IMDGs) offer ultra-fast read/write operations by keeping data in RAM, traditional relational databases are still needed for permanent, cost-effective storage on disk and complex relational queries. The main tradeoffs are speed and volatile memory costs in IMDGs versus durability, complex join capabilities, and strict relational integrity in traditional RDBMS.

### 3. What is PL/SQL, and how does it differ from standard SQL?
PL/SQL (Procedural Language/SQL) is Oracle's procedural extension of standard SQL. Unlike standard SQL, which is declarative and executes queries individually, PL/SQL allows developers to use procedural logic such as loops, variables, conditional statements, and robust exception handling.

### 4. What are the main advantages of using PL/SQL Stored Procedures and Packages in database applications?
PL/SQL stored procedures and packages improve performance by executing logic directly on the database server, which minimizes network roundtrips. They also enhance security through controlled data access and improve code maintenance by grouping related subprograms into reusable packages.

### 5. Why do production applications use Database Connection Pools (like HikariCP) instead of opening a new connection for every request?
Opening a new database connection for every request is highly resource-intensive and introduces significant latency due to network handshakes and authentication. Connection pools solve this by maintaining a cache of open, reusable connections, thereby maximizing throughput and reducing application response times.

### 6. What is the purpose of using a database migration tool like Flyway or Liquibase in a software development lifecycle?
Database migration tools track, manage, and apply schema changes in a version-controlled manner. This ensures that database structures remain consistent, reproducible, and easily deployable across all environments (development, testing, and production) within the software development lifecycle.
