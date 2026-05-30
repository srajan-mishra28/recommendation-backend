package com.cardekho.recommendation.controller;

import com.cardekho.recommendation.dto.CarRecommendationResponse;
import com.cardekho.recommendation.dto.CarSearchResponse;
import com.cardekho.recommendation.dto.UserPreferenceRequest;
import com.cardekho.recommendation.model.Car;
import com.cardekho.recommendation.service.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/cars")
    public CarSearchResponse getCars(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minMileage,
            @RequestParam(required = false) Double maxMileage,
            @RequestParam(required = false) Integer seatingCapacity,
            @RequestParam(required = false) String transmission,
            @RequestParam(required = false) Double minSafetyRating
    ) {
        return recommendationService.getCars(
                page,
                size,
                brand,
                minPrice,
                maxPrice,
                minMileage,
                maxMileage,
                seatingCapacity,
                transmission,
                minSafetyRating
        );
    }

    @PostMapping("/recommendation")
    public CarRecommendationResponse getRecommendations(@RequestBody UserPreferenceRequest request) {
        return recommendationService.recommendCars(request);
    }

    @GetMapping("/car")
    public Car getCar(@RequestParam String carId) {
        return recommendationService.getCarById(carId);
    }
}
