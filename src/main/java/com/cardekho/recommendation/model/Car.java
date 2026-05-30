package com.cardekho.recommendation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    private String id;
    private String name;
    private String brand;
    private Double prices;
    private Double mileage;
    private Double safetyRating;
    private String transmission;
    private String bodyType;
    private Integer seatingCapacity;
    private Integer enginePower;
}
