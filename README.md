Bank Management System

A Java-based Bank Management System with a graphical user interface using Java Swing and MySQL database.

Features

- Create New Account
- Deposit Money
- Withdraw Money
- Check Account Balance
- Search Account
- View All Accounts
- Transfer Money
- View Transaction History
- Dashboard with Total Accounts and Bank Balance
- MySQL Database Connectivity

Technologies Used

- Java
- Java Swing
- MySQL
- JDBC
- Visual Studio Code

Project Structure

BankManagementSystem/
├── lib/
│   └── mysql-connector-j.jar
├── sql/
│   └── bankmanagement.sql
├── BankGUI.java
├── BankManagementSystem.java
├── .gitignore
└── README.md

Database Setup

1. Open MySQL Workbench.
2. Create or select the "bankmanagement" database.
3. Import the SQL file from the "sql" folder.
4. Update the database username and password in the Java code.

How to Run

Open the project folder in VS Code.

Compile:

javac -cp ".;lib/*" BankGUI.java

Run:

java -cp ".;lib/*" BankGUI

Author

Java Developer

Project

Bank Management System