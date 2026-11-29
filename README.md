# Green University Cafeteria Management System

A Java-based desktop application designed to manage cafeteria operations at Green University. The system provides an integrated solution for inventory management, sales processing, and employee management through a graphical user interface.

Built with **Java Swing** and **MySQL**, the application demonstrates desktop application development, database connectivity, and CRUD operations in a practical business scenario.

---

## Overview

The Green University Cafeteria Management System helps simplify daily cafeteria operations by bringing essential management activities into one application.

Administrators can manage products, process customer purchases, monitor inventory quantities, maintain employee records, and calculate employee salaries based on attendance.

## Key Features

### Authentication
- Admin login interface.
- Database-based username and password verification.
- Dashboard access after successful authentication.

### Inventory Management
- Add new products with name, category, price, and quantity.
- Update existing product information.
- Delete products from the inventory.
- Search products by name or category.
- Display product information in a tabular interface.

### Sales Management
- Load available products from the database.
- Add products to a shopping cart.
- Check stock availability before adding items.
- Calculate individual item totals and the grand total.
- Save completed sales to the database.
- Automatically decrease inventory quantities after a sale.
- Generate and print customer receipts.

### Employee Management
- Add employee records.
- Update employee information.
- Delete employee records.
- Search employees using employee ID.
- Display employee information.
- Calculate salary based on attendance days.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Desktop graphical user interface |
| MySQL | Relational database management |
| JDBC | Database connectivity |
| JDK 23 | Java development environment |
| NetBeans | Development IDE |

---

## Application Structure

The project follows a simple package-based structure to separate database connectivity from the graphical user interface.

```text
db/
└── Source Packages/
    ├── db/
    │   └── DBConnection.java
    │
    └── ui/
        ├── AdminLogin.java
        ├── MainDashboard.java
        ├── InventoryFrame.java
        ├── SalesFrame.java
        ├── EmployeeFrame.java
        └── logo.png
```

### Package Responsibilities

**`db`**
- `DBConnection.java` handles the connection between the Java application and MySQL database.

**`ui`**
- `AdminLogin.java` provides the administrator login interface.
- `MainDashboard.java` provides navigation to the application modules.
- `InventoryFrame.java` handles product and inventory operations.
- `SalesFrame.java` manages sales transactions and receipt generation.
- `EmployeeFrame.java` handles employee records and salary calculations.

---

## Database Configuration

The application uses **MySQL** as its database management system.

**Database name:**

```sql
inventory_db
```

The application currently uses the following database tables:

| Table | Purpose |
|---|---|
| `admin` | Stores administrator login information |
| `products` | Stores product and inventory information |
| `employees` | Stores employee records and salary information |
| `sales` | Stores completed sales information |

### Database Setup

1. Install and start MySQL Server.
2. Create the database:

   ```sql
   CREATE DATABASE inventory_db;
   ```

3. Create the required tables and columns according to the SQL queries used in the Java source files.
4. Configure your database credentials in `DBConnection.java`.
5. Add the MySQL Connector/J library to the project.

**Note:** The complete database schema is not included in this repository yet. A database setup script can be added to make installation easier.

---

## Getting Started

Follow these steps to run the application locally.

### Prerequisites

Make sure you have installed:

- JDK 23 or a compatible JDK.
- NetBeans IDE.
- MySQL Server.
- MySQL Connector/J.

### Installation

**1. Clone the repository**

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPOSITORY_NAME.git
```

**2. Open the project**

Open the cloned project in NetBeans IDE.

**3. Configure the database**

- Start your MySQL server.
- Create the `inventory_db` database.
- Create the required tables.
- Configure your local database username and password in `DBConnection.java`.

**4. Add MySQL Connector/J**

Add the MySQL JDBC driver to the project's libraries.

**5. Run the application**

Execute:

```text
ui.AdminLogin
```

The administrator login window will appear. After successful authentication, the main dashboard will open.

---

## Application Workflow

```text
          Admin Login
               |
               v
         Main Dashboard
               |
       +-------+-------+
       |       |       |
       v       v       v
   Inventory  Sales  Employee
   Management Management Management
       |       |       |
       +-------+-------+
               |
               v
          MySQL Database
```

---

## Learning Objectives

This project provides practical experience with:

- Object-Oriented Programming in Java.
- Desktop GUI development using Java Swing.
- JDBC-based database connectivity.
- MySQL relational database operations.
- CRUD operations using SQL.
- Event handling and user interaction.
- Basic inventory and sales processing.
- Separating database connectivity from UI components.

---

## Future Improvements

Potential improvements for future versions include:

- Role-based authentication and secure password hashing.
- A dedicated database schema and initialization script.
- Improved input validation and error handling.
- Transaction management for reliable sales processing.
- Sales history and reporting.
- Low-stock notifications.
- Improved application architecture with separate service and repository layers.

---

## Project Status

**Development:** Academic / Learning Project

The application currently implements the core authentication, inventory, sales, and employee management modules. Further improvements may be introduced as development continues.

---

## Author

**Farhad Bhuiyan**

GitHub: [Farhad-Bhuiyan](https://github.com/Farhad-Bhuiyan)

---

*Developed as a practical Java application project for Green University Cafeteria Management.*
