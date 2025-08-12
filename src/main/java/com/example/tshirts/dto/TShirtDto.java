package com.example.tshirts.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TShirtDto {
    private Long id;
    private String color;
    private Integer cottonPart;
    private Integer quantity;
}
