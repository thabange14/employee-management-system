# Employee Management System

A MySQL database with a Java console application for managing employees, departments, jobs, attendance, leave and payroll.

## Features

**Database (MySQL 8)**
- Tables with primary keys, foreign keys, CHECK rules and a generated `net_pay` column
- Employee-to-manager relationship (self-referencing table)
- A view joining employee, job, department and manager details
- Triggers: salary change audit log and salary range validation
- Stored procedures: give raise, terminate employee, generate monthly payroll, approve or reject leave
- Reports: JOINs, GROUP BY, subqueries, attendance and payroll summaries
- Recursive CTE org chart

## Screenshots

**Main menu**

![Main menu](docs/screenshot.png)

**Demo 1**

![Demo 1](docs/demo-1.png)

**Demo 2**

![Demo 2](docs/demo-2.png)

**Demo 3**

![Demo 3](docs/demo-3.png)

**Java console app (JDBC)**
1. List all employees
2. Give a raise
3. Add an employee
4. Department summary
5. Pending leave requests
6. Approve or reject leave
7. Terminate an employee
8. Generate monthly payroll
9. Search by last name

## Project structure
| Path | Purpose |
|------|---------|
| `setup.sh` | Builds the database and creates the app user |
| `sql/01_schema.sql` | Creates the database and tables |
| `sql/02_seed.sql` | Adds sample data |
| `sql/03_queries.sql` | Example reports |
| `sql/04_views.sql` | Employee details view |
| `sql/05_triggers.sql` | Salary audit and validation triggers |
| `sql/06_procedures.sql` | Raise, terminate, payroll and leave procedures |
| `sql/07_org_chart.sql` | Company reporting tree |
| `src/main/java/ems/` | Java application (DB, EmployeeDAO, Main) |
| `pom.xml` | Maven build file |

## Requirements
- MySQL 8
- Java 21 or newer
- Maven

## How to run
Choose a password for the app's database user, then build the database and start the app:
```bash
export DB_PASS=choose_a_password
sudo apt update && sudo apt install -y mysql-server   # only if MySQL is not installed
bash setup.sh
mvn -q compile exec:java
```

To run the SQL reports on their own:
```bash
sudo mysql < sql/03_queries.sql
sudo mysql < sql/07_org_chart.sql
```

## Notes
- The database password is read from the `DB_PASS` environment variable and is not stored in the code.
- The salary range trigger checks new employees only, not salary updates.

## Built with
MySQL 8, Java, Maven and JDBC, developed in GitHub Codespaces.