package com.example.demo.controller;

import com.example.demo.model.Employee;
import com.example.demo.model.Person;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Demonstrates Flexible Constructor Bodies (JEP 513)
 * Shows validation before super() calls
 */
@RestController
public class ConstructorController {

    @GetMapping("/constructor")
    public Mono<String> flexibleConstructor(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "age", required = false, defaultValue = "0") int age,
            @RequestParam(name = "email", required = false) String email) {
        
        try {
            Person person = new Person(
                name != null ? name : "John Doe",
                age,
                email != null ? email : "john@example.com"
            );
            return Mono.just("Created: " + person);
        } catch (IllegalArgumentException e) {
            return Mono.just("Validation error: " + e.getMessage());
        }
    }

    @GetMapping("/constructor/employee")
    public Mono<String> employeeConstructor(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "age", required = false, defaultValue = "30") int age,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "empId", required = false) String empId,
            @RequestParam(name = "dept", required = false) String dept) {
        
        try {
            Employee emp = new Employee(
                name != null ? name : "Jane Smith",
                age,
                email != null ? email : "jane@example.com",
                empId != null ? empId : "EMP001",
                dept != null ? dept : "Engineering"
            );
            return Mono.just("Created: " + emp);
        } catch (IllegalArgumentException e) {
            return Mono.just("Validation error: " + e.getMessage());
        }
    }
}

