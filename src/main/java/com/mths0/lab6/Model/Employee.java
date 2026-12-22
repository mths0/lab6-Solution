package com.mths0.lab6.Model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Data
@AllArgsConstructor
public class Employee {

    public final static String supervisor = "supervisor";
    public final static String coordinator = "coordinator";

    @NotBlank(message = "id is required")
    @Length(min = 2, message = "id length should be at least 2")
    private String id;

    @NotBlank(message = "name is required")
    @Length(min = 4, message = "name length should be at least 4")
    @Pattern(regexp = "^[a-zA-Z]*$", message = "name should only contain letters")
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "email is not valid")
    private String email;

    @NotBlank(message = "phone number is required")
    @Pattern(regexp = "^05[0-9]{8}$", message = "phone number should start with 05 and contains exactly 10 digits")
    private String phoneNumber;

    //? how to make sure input is int
    @NotNull(message = "age is required")
    @Min(value = 26, message = "age must be over 26")
    @Positive(message = "age should be positive")
    private int age;

    @NotBlank(message = "position is required")
    @Pattern(regexp = "supervisor|coordinator", message = "position should eather supervisor or coordinator")
    private String position;

    @NotNull(message = "on leave is required")
    private boolean onLeave;

    @NotNull(message = "hire date is required")
    @PastOrPresent(message = "hire date should be on past or present")
    private LocalDate hireDate;


    @NotNull(message = "annual leave is required")
    @PositiveOrZero(message = "annual leave should be a positive number")
    private int annualLeave;

}
