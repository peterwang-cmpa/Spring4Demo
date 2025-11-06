package com.example.demo.model;

/**
 * Extends Person to demonstrate Flexible Constructor Bodies with inheritance
 */
public class Employee extends Person {
    private final String employeeId;
    private final String department;

    public Employee(String name, int age, String email, String employeeId, String department) {
        // JEP 513: Validate employee-specific fields before calling super()
        if (employeeId == null || employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID is required");
        }
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("Department is required");
        }
        
        // Now call super() with validated inputs
        super(name, age, email);
        
        this.employeeId = employeeId.trim();
        this.department = department.trim();
    }

    public String getEmployeeId() { return employeeId; }
    public String getDepartment() { return department; }

    @Override
    public String toString() {
        return String.format("Employee{name='%s', age=%d, id='%s', dept='%s'}", 
            getName(), getAge(), employeeId, department);
    }
}

