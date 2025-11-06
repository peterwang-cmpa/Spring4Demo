package com.example.demo.model;

/**
 * Demo of Flexible Constructor Bodies (JEP 513)
 * Allows statements before super()/this() if no 'this' reference is used
 */
public class Person {
    private final String name;
    private final int age;
    private final String email;

    public Person(String name, int age, String email) {
        // JEP 513: Can validate/process args before super() if no 'this' reference
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150");
        }
        if (email != null && !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        // Now we can safely initialize fields
        this.name = name.trim();
        this.age = age;
        this.email = email;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("Person{name='%s', age=%d, email='%s'}", name, age, email);
    }
}

