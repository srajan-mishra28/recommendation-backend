package com.cardekho.recommendation.dto;

import com.cardekho.recommendation.model.Car;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarRecommendationResponse {

    private Integer totalCarsConsidered;
    private Integer totalRecommendations;
    private String message;
    private List<RecommendedCar> recommendations;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendedCar {

        private Car car;
        private Integer score;
        private List<String> matchReasons;
        private List<String> tradeoffs;
    }
}
