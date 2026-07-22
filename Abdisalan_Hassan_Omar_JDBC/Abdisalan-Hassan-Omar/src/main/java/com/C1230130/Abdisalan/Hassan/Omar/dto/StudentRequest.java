package com.C1230130.Abdisalan.Hassan.Omar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(

        @NotBlank(message = "Name is required")
        String name,

        @NotBlank(message = "Email is required")

        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 4, max = 20, message = "Password must be between 4 and 20 characters"
        )
        String password
) {
}
