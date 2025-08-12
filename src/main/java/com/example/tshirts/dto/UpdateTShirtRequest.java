package com.example.tshirts.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;

@Getter
@Setter
public class UpdateTShirtRequest {
    @NotBlank
    private String color;
    @NotNull @Min(0) @Max(100)
    private Integer cottonPart;
    @NotNull @Min(0)
    private Integer quantity;
}
