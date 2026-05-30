package com.cardekho.recommendation.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferenceRequest {

    private Double maxBudget;
    private Double minMileage;
    private Double minSafetyRating;
    private String transmission;
    private List<String> bodyTypes;
    private Integer seatingCapacity;
}
