package com.example.employeemanagement;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class EmployeeRepository {
    private static final int FILE_MAGIC = 0x454D5359;
    private static final int FILE_VERSION = 1;
    private static final int MAX_EMPLOYEES = 100_000;

    private final Path storageFile;
    private ArrayList<Employee> employees = new ArrayList<>();

    public EmployeeRepository(Path storageFile) {
        this.storageFile = storageFile;
    }

    public void load() throws IOException {
        if (!Files.exists(storageFile)) {
            employees = new ArrayList<>();
            return;
        }

        ArrayList<Employee> loaded = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        try (DataInputStream input = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(storageFile)))) {
            if (input.readInt() != FILE_MAGIC) {
                throw new IOException("Employee data file has an invalid format.");
            }
            int version = input.readInt();
            if (version != FILE_VERSION) {
                throw new IOException("Unsupported employee data file version: " + version);
            }
            int count = input.readInt();
            if (count < 0 || count > MAX_EMPLOYEES) {
                throw new IOException("Employee data file contains an invalid record count.");
            }

            for (int index = 0; index < count; index++) {
                int id = input.readInt();
                String name = input.readUTF();
                String department = input.readUTF();
                BigDecimal salary = new BigDecimal(input.readUTF());
                Employee employee = new Employee(id, name, department, salary);
                if (!ids.add(id)) {
                    throw new IOException("Employee data file contains a duplicate ID: " + id);
                }
                loaded.add(employee);
            }
            if (input.read() != -1) {
                throw new IOException("Employee data file contains unexpected trailing data.");
            }
        } catch (EOFException | IllegalArgumentException exception) {
            throw new IOException("Employee data file is corrupted or incomplete.", exception);
        }
        employees = loaded;
    }

    public List<Employee> findAll() {
        return List.copyOf(employees);
    }

    public Employee findById(int id) {
        return employees.stream().filter(employee -> employee.getId() == id).findFirst().orElse(null);
    }

    public void add(Employee employee) throws IOException {
        if (findById(employee.getId()) != null) {
            throw new IllegalArgumentException("An employee with that ID already exists.");
        }
        ArrayList<Employee> updated = new ArrayList<>(employees);
        updated.add(employee);
        save(updated);
        employees = updated;
    }

    public void update(Employee employee) throws IOException {
        ArrayList<Employee> updated = new ArrayList<>(employees);
        int index = indexOf(employee.getId());
        if (index < 0) {
            throw new IllegalArgumentException("No employee exists with that ID.");
        }
        updated.set(index, employee);
        save(updated);
        employees = updated;
    }

    public void delete(int id) throws IOException {
        ArrayList<Employee> updated = new ArrayList<>(employees);
        int index = indexOf(id);
        if (index < 0) {
            throw new IllegalArgumentException("No employee exists with that ID.");
        }
        updated.remove(index);
        save(updated);
        employees = updated;
    }

    private int indexOf(int id) {
        for (int index = 0; index < employees.size(); index++) {
            if (employees.get(index).getId() == id) {
                return index;
            }
        }
        return -1;
    }

    private void save(ArrayList<Employee> records) throws IOException {
        if (records.size() > MAX_EMPLOYEES) {
            throw new IOException("Employee record limit reached.");
        }
        Path absoluteFile = storageFile.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        Files.createDirectories(parent);
        Path temporaryFile = Files.createTempFile(parent, "employees-", ".tmp");
        try {
            try (DataOutputStream output = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporaryFile)))) {
                output.writeInt(FILE_MAGIC);
                output.writeInt(FILE_VERSION);
                output.writeInt(records.size());
                for (Employee employee : records) {
                    output.writeInt(employee.getId());
                    output.writeUTF(employee.getName());
                    output.writeUTF(employee.getDepartment());
                    output.writeUTF(employee.getSalary().toPlainString());
                }
            }
            try {
                Files.move(temporaryFile, absoluteFile, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}