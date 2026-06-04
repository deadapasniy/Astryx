package com.example.astryx.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ComponentRequest {

    @NotBlank(message = "Назва обов'язкова")
    private String name;

    @NotBlank(message = "Категорія обов'язкова")
    private String category;

    @NotBlank(message = "Бренд обов'язковий")
    private String brand;

    @NotNull(message = "Ціна обов'язкова")
    @Positive(message = "Ціна має бути більше нуля")
    private BigDecimal price;

    private Integer stockQuantity;
    private String socketType;
    private String ramType;
    private Integer powerConsumptionW;
    private Integer powerCapacityW;
    private String imageUrl;
    private String description;
}
