package com.example.employeemanagement;

import java.math.BigDecimal;
import java.util.Objects;

public final class Employee {
    private final int id;
    private final String name;
    private final String department;
    private final BigDecimal salary;

    public Employee(int id, String name, String department, BigDecimal salary) {
        if (id <= 0) {
            throw new IllegalArgumentException("Employee ID must be positive.");
        }
        this.id = id;
        this.name = validateText(name, "Name");
        this.department = validateText(department, "Department");
        this.salary = Objects.requireNonNull(salary, "Salary is required.");
        if (salary.signum() < 0) {
            throw new IllegalArgumentException("Salary cannot be negative.");
        }
    }

    private static String validateText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is required.");
        String normalized = value.trim();
        if (normalized.isEmpty() || normalized.length() > 100) {
            throw new IllegalArgumentException(fieldName + " must contain 1 to 100 characters.");
        }
        return normalized;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    @Override
    public String toString() {
        return "ID: " + id + " | Name: " + name + " | Department: " + department
                + " | Salary: " + salary.toPlainString();
    }
}