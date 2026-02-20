package com.fiyina.expertshadow.DTO.Request;


import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateBookingRequest {

    @NotNull(message = "Job day id is required")
    private Long jobDayId;

    @NotNull(message = "User id is required")
    private Long userId;

    private String guestNote;
}