package edu.yeditepe.comp301.vehicle.dto;

import jakarta.validation.constraints.*;

public record CustomerRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotBlank String phone
) {}