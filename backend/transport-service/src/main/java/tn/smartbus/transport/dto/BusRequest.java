package tn.smartbus.transport.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BusRequest(
    @NotBlank(message = "Registration number is required")
    @Size(max = 30, message = "Registration number must not exceed 30 characters")
    String registrationNumber,

    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 200, message = "Capacity must not exceed 200")
    int capacity
) {
}