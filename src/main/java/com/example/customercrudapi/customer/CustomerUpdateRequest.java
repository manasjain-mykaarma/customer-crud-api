package com.example.customercrudapi.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CustomerUpdateRequest(
        @NotNull(message = "Customer id is required")
        @Positive(message = "Customer id must be positive")
        Long id,

        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must be 50 characters or fewer")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must be 50 characters or fewer")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 120, message = "Email must be 120 characters or fewer")
        String email,

        @Size(max = 30, message = "Phone number must be 30 characters or fewer")
        String phoneNumber,

        @Size(max = 255, message = "Address must be 255 characters or fewer")
        String address
) {
}
