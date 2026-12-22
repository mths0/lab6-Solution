package com.mths0.lab6.Controller;

import com.mths0.lab6.Api.ApiResponse;
import com.mths0.lab6.Model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    ArrayList<Employee> employees = new ArrayList<>();

    @PostMapping("/create")
    public ResponseEntity<?> createEmployee(@RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
        }

        employee.setOnLeave(false); // to enforce false on new employees
        employees.add(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("Employee was created successfully"));
    }

    @GetMapping("/get")
    public ResponseEntity<?> getEmployees() {
        return ResponseEntity.status(HttpStatus.OK).body(employees);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable String id, @RequestBody @Valid Employee employee, Errors errors) {
        if (errors.hasErrors()) {
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
        }

        for (int i = 0; i < employees.size(); i++) {
            if (employee.getId().equals(id)) {
                employees.set(i, employee);
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Employee was updated successfully"));
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Employee was not found"));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id) {

        for (Employee employee : employees) {
            if (employee.getId().equals(id)) {
                employees.remove(employee);
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body(new ApiResponse("Employee was deleted successfully"));
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Employee was not found"));
    }

    @GetMapping("get-employees-by-position/{position}")
    public ResponseEntity<?> searchEmployeeByPosition(@PathVariable String position) {
        ArrayList<Employee> result = new ArrayList<>();
        if (position.equalsIgnoreCase(Employee.coordinator) || position.equalsIgnoreCase(Employee.supervisor)) {
            for (Employee employee : employees) {
                if (position.equalsIgnoreCase(employee.getPosition())) {
                    result.add(employee);
                }
            }
            return ResponseEntity.status(HttpStatus.OK).body(result);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("position should be eather supervisor or coordinator"));
    }


    @GetMapping("/search-employees-by-age-range/{minAge}/{maxAge}")
    public ResponseEntity<?> searchEmployeesByAgeRange(@PathVariable int minAge, @PathVariable int maxAge) {
        ArrayList<Employee> result = new ArrayList<>();
        if (minAge > maxAge) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Max age should be bigger than min age"));
        }
        if (minAge <= 0) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Age should be a positive number"));
        }

        for (Employee employee : employees) {
            if (employee.getAge() >= minAge && employee.getAge() <= maxAge) {
                result.add(employee);
            }
        }
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }


    @PutMapping("/apply-for-annual-leave/{id}")
    public ResponseEntity<?> applyForAnnualLeave(@PathVariable String id) {

        for (Employee employee : employees) {
            if (employee.getId().equals(id)) {
                if (employee.isOnLeave()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Employee is already on leave"));
                }
                if (employee.getAnnualLeave() < 1) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Employee does not have any annual leaves"));
                }
                employee.setOnLeave(true);
                employee.setAnnualLeave(employee.getAnnualLeave() - 1);
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Employee leave was approved"));
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Employee was not found"));
    }

    @GetMapping("/get-employees-with-no-annual-leave")
    public ResponseEntity<?> getEmployeesWithNoAnnualLeave() {
        ArrayList<Employee> result = new ArrayList<>();

        for (Employee employee : employees) {
            if (employee.getAnnualLeave() == 0) {
                result.add(employee);
            }

        }
        return ResponseEntity.status(HttpStatus.OK).body(result);
    }

    @PutMapping("/promote-to-supervisor/{supervisorId}/{coordinatorId}")
    public ResponseEntity<?> promoteToSupervisor(@PathVariable String supervisorId, @PathVariable String coordinatorId) {
        if (!supervisorId.equalsIgnoreCase(coordinatorId)) {
            for (Employee supervisor : employees) {
                if (supervisor.getId().equals(supervisorId)) {
                    if (!supervisor.getPosition().equals(Employee.supervisor)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse("This action is done only by supervisors"));
                    }
                    for (Employee coordinator : employees) {
                        if (coordinator.getId().equals(coordinatorId)) {
                            if (coordinator.getPosition().equals(Employee.supervisor)) {
                                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Supervisor cannot be promoted to supervisor"));
                            }
                            if (coordinator.getAge() < 30) {
                                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Coordinator age is under 30 years"));
                            }
                            if (coordinator.isOnLeave()) {
                                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Coordinator is on leave"));
                            }
                            coordinator.setPosition(Employee.supervisor);
                            return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Coordinator promotion to supervisor was approved"));
                        }
                    }
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Coordinator was not found"));

                }
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse("Supervisor was not found"));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("Supervisor id should not match coordinator id"));
    }

}
