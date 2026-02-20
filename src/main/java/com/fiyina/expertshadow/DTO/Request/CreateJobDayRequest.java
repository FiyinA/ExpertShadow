package com.fiyina.expertshadow.DTO.Request;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CreateJobDayRequest {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Available spots is required")
    @Min(value = 1, message = "Must have at least 1 spot")
    private Integer availableSpots;

    @NotNull(message = "Price is required")
    private BigDecimal price;
}