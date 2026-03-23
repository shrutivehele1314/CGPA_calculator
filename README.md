# CGPA Calculator

A console-based CGPA (Cumulative Grade Point Average) calculator built with **Java** and **MySQL**.

---

## Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Database Setup](#database-setup)
- [Configuration](#configuration)
- [Building the Project](#building-the-project)
- [Running the Application](#running-the-application)
- [Grading Scale](#grading-scale)
- [Troubleshooting](#troubleshooting)

---

## Features

- Add, view, and delete students
- Add, view, and delete courses
- Record / update grades (accepts letter grades **A, B+, C-** or numeric points **0.0–4.0**)
- Calculate CGPA using the standard weighted-average formula
- Detailed student report with letter-grade mapping and classification
- CGPA classification: Distinction, First Class, Second Class Upper/Lower, Pass, Fail

---

## Project Structure

```
CGPA_Calculator/
├── src/
│   └── com/cgpa/
│       ├── Main.java                  ← Application entry point
│       ├── model/
│       │   ├── Student.java
│       │   ├── Course.java
│       │   └── Grade.java
│       ├── dao/
│       │   ├── DatabaseConnection.java
│       │   ├── StudentDAO.java
│       │   ├── CourseDAO.java
│       │   └── GradeDAO.java
│       ├── service/
│       │   ├── CGPAService.java
│       │   └── ServiceException.java
│       └── ui/
│           └── ConsoleUI.java
├── sql/
│   ├── schema.sql                     ← Creates database and tables
│   └── sample_data.sql                ← Optional seed data for testing
├── lib/
│   └── mysql-connector-j-*.jar        ← Place MySQL JDBC driver here
├── dist/                              ← Generated JAR file (after build)
├── bin/                               ← Compiled .class files (after build)
├── pom.xml                            ← Maven build descriptor
├── build.xml                          ← Ant build descriptor
├── build_and_zip.sh                   ← Linux/macOS build & zip script
├── build_and_zip.bat                  ← Windows build & zip script
└── README.md
```

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java Development Kit (JDK) | 11 or higher |
| MySQL Server | 5.7 or higher (or MariaDB 10.3+) |
| MySQL Connector/J | 8.x |

---

## Database Setup

### 1. Start MySQL

Ensure your MySQL server is running.

### 2. Run the schema script

```bash
mysql -u root -p < sql/schema.sql
```

This creates the `cgpa_db` database and the three tables: `students`, `courses`, `grades`.

### 3. (Optional) Load sample data

```bash
mysql -u root -p cgpa_db < sql/sample_data.sql
```

---

## Configuration

Open `src/com/cgpa/dao/DatabaseConnection.java` and update the three constants near the top of the file:

```java
private static final String DB_URL      = "jdbc:mysql://localhost:3306/cgpa_db?useSSL=false&...";
private static final String DB_USER     = "root";           // ← your MySQL username
private static final String DB_PASSWORD = "your_password";  // ← your MySQL password
```

---

## Building the Project

### Option A — Maven (recommended)

```bash
mvn clean package
```

This produces `target/cgpa-calculator.jar` (a fat-jar with the MySQL driver bundled inside).

### Option B — Ant

Place the MySQL Connector/J JAR inside the `lib/` folder first, then:

```bash
ant jar          # compile + build JAR
ant zip          # compile + build JAR + create CGPA_Calculator_Project.zip
```

### Option C — Shell / Batch script

**Linux / macOS**
```bash
chmod +x build_and_zip.sh
./build_and_zip.sh
```

**Windows**
```
build_and_zip.bat
```

The script compiles all sources, creates a fat-jar in `dist/`, and produces `CGPA_Calculator_Project.zip`.

---

## Running the Application

### Using the fat-jar (Maven)
```bash
java -jar target/cgpa-calculator.jar
```

### Using the fat-jar (Ant / script)
```bash
java -jar dist/cgpa-calculator.jar
```

### From compiled classes (no fat-jar)
```bash
java -cp "bin:lib/mysql-connector-j-8.3.0.jar" com.cgpa.Main
# Windows:
java -cp "bin;lib\mysql-connector-j-8.3.0.jar" com.cgpa.Main
```

---

## Grading Scale

| Letter Grade | Grade Points |
|---|---|
| A / A+       | 4.00 |
| A-           | 3.70 |
| B+           | 3.30 |
| B            | 3.00 |
| B-           | 2.70 |
| C+           | 2.30 |
| C            | 2.00 |
| C-           | 1.70 |
| D+           | 1.30 |
| D            | 1.00 |
| F            | 0.00 |

**Formula:**

```
CGPA = Σ (grade_points × credit_hours) / Σ credit_hours
```

---

## Troubleshooting

| Problem | Solution |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | Ensure `mysql-connector-j-*.jar` is in `lib/` and on the classpath. |
| `Access denied for user 'root'@'localhost'` | Verify `DB_USER` and `DB_PASSWORD` in `DatabaseConnection.java`. |
| `Unknown database 'cgpa_db'` | Run `sql/schema.sql` first. |
| `Communications link failure` | Ensure MySQL server is running (`sudo systemctl start mysql`). |
| Compilation fails with text-block error | Use JDK 15+ (text blocks) or replace multi-line strings with concatenation. |

---

## License

This project is provided for educational purposes.
