# Employee Management System

A local command-line employee manager built with Java 21 and the standard library. Records are held in an `ArrayList` and saved to `data/employees.dat`; no database or third-party dependency is required.

## Requirements

- JDK 21 or later

## Run on Windows

Open this folder in a terminal and run:

```bat
run.bat
```

The script compiles the source with the Java 21 API target and starts the application. To compile and run manually from the project root:

```bat
javac --release 21 -d out src\main\java\com\example\employeemanagement\*.java
java -cp out com.example.employeemanagement.EmployeeManagementApp
```

## Menu

1. Add Employee
2. View All Employees
3. Search Employee by ID
4. Update Employee
5. Delete Employee
6. Exit

Employee IDs must be positive and unique. Names and departments must contain 1 to 100 characters. Salary must be non-negative with up to two decimal places. During an update, press Enter to keep a field unchanged.

The data file is created automatically on the first successful add. Each change is written to a temporary file before replacing the saved records, so failed writes do not partially update the stored data.