package com.fiyina.expertshadow.DTO.Request;


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApplyAsExpertRequest {

    @NotBlank(message = "Profession is required")
    private String profession;

    private String bio;
}