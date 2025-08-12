package com.example.tshirts.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;

@Getter
@Setter
public class IncomeOutcomeRequest {
    @NotBlank
    private String color;
    @NotNull @Min(0) @Max(100)
    private Integer cottonPart;
    @NotNull @Min(1)
    private Integer quantity;
}
