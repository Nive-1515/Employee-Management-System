package com.example.employeemanagement;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public final class EmployeeManagementApp {
    private final Scanner scanner = new Scanner(System.in);
    private final EmployeeRepository repository = new EmployeeRepository(
            Path.of("data", "employees.dat"));

    public static void main(String[] args) {
        new EmployeeManagementApp().run();
    }

    private void run() {
        try {
            repository.load();
        } catch (IOException exception) {
            System.err.println("Could not load employee records: " + exception.getMessage());
            return;
        }

        System.out.println("Employee Management System");
        while (true) {
            printMenu();
            Integer choice = readInteger("Choose an option: ");
            if (choice == null) {
                System.out.println("Input closed. Exiting.");
                return;
            }
            try {
                switch (choice) {
                    case 1 -> addEmployee();
                    case 2 -> viewAllEmployees();
                    case 3 -> searchEmployee();
                    case 4 -> updateEmployee();
                    case 5 -> deleteEmployee();
                    case 6 -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Choose a number from 1 to 6.");
                }
            } catch (IOException exception) {
                System.out.println("Could not save employee records: " + exception.getMessage());
            } catch (IllegalArgumentException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n1. Add Employee");
        System.out.println("2. View All Employees");
        System.out.println("3. Search Employee by ID");
        System.out.println("4. Update Employee");
        System.out.println("5. Delete Employee");
        System.out.println("6. Exit");
    }

    private void addEmployee() throws IOException {
        int id = readPositiveId("Employee ID: ");
        if (repository.findById(id) != null) {
            System.out.println("An employee with that ID already exists.");
            return;
        }
        String name = readText("Name: ");
        String department = readText("Department: ");
        BigDecimal salary = readSalary("Salary: ");
        repository.add(new Employee(id, name, department, salary));
        System.out.println("Employee added.");
    }

    private void viewAllEmployees() {
        List<Employee> employees = repository.findAll();
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        employees.forEach(System.out::println);
    }

    private void searchEmployee() {
        int id = readPositiveId("Employee ID to search: ");
        Employee employee = repository.findById(id);
        System.out.println(employee == null ? "Employee not found." : employee);
    }

    private void updateEmployee() throws IOException {
        int id = readPositiveId("Employee ID to update: ");
        Employee current = repository.findById(id);
        if (current == null) {
            System.out.println("Employee not found.");
            return;
        }
        System.out.println("Press Enter to keep the current value.");
        String name = readOptionalText("Name [" + current.getName() + "]: ", current.getName());
        String department = readOptionalText("Department [" + current.getDepartment() + "]: ",
                current.getDepartment());
        BigDecimal salary = readOptionalSalary("Salary [" + current.getSalary().toPlainString() + "]: ",
                current.getSalary());
        repository.update(new Employee(id, name, department, salary));
        System.out.println("Employee updated.");
    }

    private void deleteEmployee() throws IOException {
        int id = readPositiveId("Employee ID to delete: ");
        if (repository.findById(id) == null) {
            System.out.println("Employee not found.");
            return;
        }
        repository.delete(id);
        System.out.println("Employee deleted.");
    }

    private int readPositiveId(String prompt) {
        while (true) {
            Integer value = readInteger(prompt);
            if (value == null) {
                throw new IllegalArgumentException("Input closed before the operation completed.");
            }
            if (value > 0) {
                return value;
            }
            System.out.println("Enter a positive whole number.");
        }
    }

    private Integer readInteger(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                return null;
            }
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private String readText(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                throw new IllegalArgumentException("Input closed before the operation completed.");
            }
            String normalized = value.trim();
            if (!normalized.isEmpty() && normalized.length() <= 100) {
                return normalized;
            }
            System.out.println("Enter 1 to 100 non-blank characters.");
        }
    }

    private String readOptionalText(String prompt, String currentValue) {
        while (true) {
            String value = readLine(prompt);
            if (value == null || value.isBlank()) {
                return currentValue;
            }
            if (value.trim().length() <= 100) {
                return value.trim();
            }
            System.out.println("Enter no more than 100 characters.");
        }
    }

    private BigDecimal readSalary(String prompt) {
        while (true) {
            String value = readLine(prompt);
            if (value == null) {
                throw new IllegalArgumentException("Input closed before the operation completed.");
            }
            try {
                BigDecimal salary = new BigDecimal(value.trim());
                if (salary.signum() >= 0 && salary.scale() <= 2) {
                    return salary;
                }
            } catch (NumberFormatException exception) {
                // Re-prompt below for malformed input.
            }
            System.out.println("Enter a non-negative salary with up to two decimal places.");
        }
    }

    private BigDecimal readOptionalSalary(String prompt, BigDecimal currentValue) {
        while (true) {
            String value = readLine(prompt);
            if (value == null || value.isBlank()) {
                return currentValue;
            }
            try {
                BigDecimal salary = new BigDecimal(value.trim());
                if (salary.signum() >= 0 && salary.scale() <= 2) {
                    return salary;
                }
            } catch (NumberFormatException exception) {
                // Re-prompt below for malformed input.
            }
            System.out.println("Enter a non-negative salary with up to two decimal places.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}