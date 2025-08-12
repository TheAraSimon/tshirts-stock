package com.example.tshirts.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.*;

@Entity
@Getter
@Setter
@Table(name = "tshirts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_color_cotton", columnNames = {"color", "cotton_part"})
})
public class TShirt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String color;

    @Min(0) @Max(100)
    @Column(name = "cotton_part", nullable = false)
    private Integer cottonPart;

    @Min(0)
    @Column(nullable = false)
    private Integer quantity;

    public TShirt() {}

    public TShirt(String color, Integer cottonPart, Integer quantity) {
        this.color = color.toLowerCase().trim();
        this.cottonPart = cottonPart;
        this.quantity = quantity;
    }
}
