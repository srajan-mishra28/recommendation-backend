package com.cardekho.recommendation.service;

import com.cardekho.recommendation.dto.CarRecommendationResponse;
import com.cardekho.recommendation.dto.CarRecommendationResponse.RecommendedCar;
import com.cardekho.recommendation.dto.CarSearchResponse;
import com.cardekho.recommendation.dto.UserPreferenceRequest;
import com.cardekho.recommendation.loader.CarDataLoader;
import com.cardekho.recommendation.model.Car;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RecommendationService {

    private final CarDataLoader carDataLoader;

    public RecommendationService(CarDataLoader carDataLoader) {
        this.carDataLoader = carDataLoader;
    }

    public List<Car> getAllCars() {
        return carDataLoader.getCars();
    }

    public CarSearchResponse getCars(
            int page,
            int size,
            String brand,
            Double minPrice,
            Double maxPrice,
            Double minMileage,
            Double maxMileage,
            Integer seatingCapacity,
            String transmission,
            Double minSafetyRating
    ) {
        validatePagination(page, size);

        List<Car> filteredCars = carDataLoader.getCars().stream()
                .filter(car -> !StringUtils.hasText(brand) || car.getBrand().equalsIgnoreCase(brand))
                .filter(car -> minPrice == null || car.getPrices() >= minPrice)
                .filter(car -> maxPrice == null || car.getPrices() <= maxPrice)
                .filter(car -> minMileage == null || car.getMileage() >= minMileage)
                .filter(car -> maxMileage == null || car.getMileage() <= maxMileage)
                .filter(car -> seatingCapacity == null || car.getSeatingCapacity() >= seatingCapacity)
                .filter(car -> !StringUtils.hasText(transmission)
                        || car.getTransmission().equalsIgnoreCase(transmission))
                .filter(car -> minSafetyRating == null || car.getSafetyRating() >= minSafetyRating)
                .toList();

        int totalCars = filteredCars.size();
        int fromIndex = Math.min(page * size, totalCars);
        int toIndex = Math.min(fromIndex + size, totalCars);

        return CarSearchResponse.builder()
                .page(page)
                .size(size)
                .totalCars(totalCars)
                .totalPages(calculateTotalPages(totalCars, size))
                .cars(filteredCars.subList(fromIndex, toIndex))
                .build();
    }

    public Car getCarById(String carId) {
        if (!StringUtils.hasText(carId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "carId is required");
        }

        return carDataLoader.getCars().stream()
                .filter(car -> car.getId().equalsIgnoreCase(carId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
    }

    public CarRecommendationResponse recommendCars(UserPreferenceRequest request) {
        validateRecommendationRequest(request);

        List<RecommendedCar> recommendations = carDataLoader.getCars().stream()
                .map(car -> scoreCar(car, request))
                .filter(recommendation -> recommendation.getScore() > 0)
                .sorted(Comparator.comparing(RecommendedCar::getScore).reversed())
                .limit(5)
                .toList();

        return CarRecommendationResponse.builder()
                .totalCarsConsidered(carDataLoader.getCars().size())
                .totalRecommendations(recommendations.size())
                .message(buildMessage(recommendations))
                .recommendations(recommendations)
                .build();
    }

    private RecommendedCar scoreCar(Car car, UserPreferenceRequest request) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        List<String> tradeoffs = new ArrayList<>();

        score += scoreBudget(car, request, reasons, tradeoffs);
        score += scoreMileage(car, request, reasons, tradeoffs);
        score += scoreSafety(car, request, reasons, tradeoffs);
        score += scoreTransmission(car, request, reasons, tradeoffs);
        score += scoreBodyType(car, request, reasons, tradeoffs);
        score += scoreSeatingCapacity(car, request, reasons, tradeoffs);

        return RecommendedCar.builder()
                .car(car)
                .score(score)
                .matchReasons(reasons)
                .tradeoffs(tradeoffs)
                .build();
    }

    private int scoreBudget(
            Car car,
            UserPreferenceRequest request,
            List<String> reasons,
            List<String> tradeoffs
    ) {
        if (request.getMaxBudget() == null) {
            reasons.add("No budget constraint applied");
            return RecommendationWeight.BUDGET.score();
        }

        double budgetDifferencePercentage = percentageDifference(request.getMaxBudget(), car.getPrices());
        if (car.getPrices() <= request.getMaxBudget()) {
            reasons.add("Fits within budget");
            return RecommendationWeight.BUDGET.score();
        }

        if (budgetDifferencePercentage <= 10) {
            tradeoffs.add("Slightly above budget");
            return 15;
        }

        if (budgetDifferencePercentage <= 20) {
            tradeoffs.add("Noticeably above budget");
            return 5;
        }

        tradeoffs.add("Way above budget");
        return 0;
    }

    private int scoreMileage(
            Car car,
            UserPreferenceRequest request,
            List<String> reasons,
            List<String> tradeoffs
    ) {
        if (request.getMinMileage() == null) {
            reasons.add("No mileage constraint applied");
            return RecommendationWeight.MILEAGE.score();
        }

        if (car.getMileage() >= request.getMinMileage()) {
            reasons.add("Meets mileage preference");
            return RecommendationWeight.MILEAGE.score();
        }

        double mileageGapPercentage = percentageDifference(request.getMinMileage(), car.getMileage());
        if (mileageGapPercentage <= 10) {
            tradeoffs.add("Mileage is slightly below preference");
            return 10;
        }

        tradeoffs.add("Mileage is below preference");
        return 0;
    }

    private int scoreSafety(
            Car car,
            UserPreferenceRequest request,
            List<String> reasons,
            List<String> tradeoffs
    ) {
        if (request.getMinSafetyRating() == null) {
            reasons.add("No safety rating constraint applied");
            return RecommendationWeight.SAFETY.score();
        }

        if (car.getSafetyRating() >= request.getMinSafetyRating()) {
            reasons.add("Meets safety preference");
            return RecommendationWeight.SAFETY.score();
        }

        if (request.getMinSafetyRating() - car.getSafetyRating() <= 1) {
            tradeoffs.add("Safety rating is slightly below preference");
            return 10;
        }

        tradeoffs.add("Safety rating is below preference");
        return 0;
    }

    private int scoreTransmission(
            Car car,
            UserPreferenceRequest request,
            List<String> reasons,
            List<String> tradeoffs
    ) {
        if (!StringUtils.hasText(request.getTransmission())) {
            reasons.add("No transmission constraint applied");
            return RecommendationWeight.TRANSMISSION.score();
        }

        if (car.getTransmission().equalsIgnoreCase(request.getTransmission())) {
            reasons.add("Matches transmission preference");
            return RecommendationWeight.TRANSMISSION.score();
        }

        tradeoffs.add("Transmission does not match your preference");
        return 0;
    }

    private int scoreBodyType(
            Car car,
            UserPreferenceRequest request,
            List<String> reasons,
            List<String> tradeoffs
    ) {
        if (CollectionUtils.isEmpty(request.getBodyTypes())) {
            reasons.add("No body type constraint applied");
            return RecommendationWeight.BODY_TYPE.score();
        }

        boolean matchesBodyType = request.getBodyTypes().stream()
                .anyMatch(bodyType -> bodyType.equalsIgnoreCase(car.getBodyType()));
        if (matchesBodyType) {
            reasons.add("Matches body type preference");
            return RecommendationWeight.BODY_TYPE.score();
        }

        tradeoffs.add("Body type is different from your preferred options");
        return 0;
    }

    private int scoreSeatingCapacity(
            Car car,
            UserPreferenceRequest request,
            List<String> reasons,
            List<String> tradeoffs
    ) {
        if (request.getSeatingCapacity() == null) {
            reasons.add("No seating capacity constraint applied");
            return RecommendationWeight.SEATING_CAPACITY.score();
        }

        if (car.getSeatingCapacity() >= request.getSeatingCapacity()) {
            reasons.add("Has required seating capacity");
            return RecommendationWeight.SEATING_CAPACITY.score();
        }

        tradeoffs.add("Seating capacity is lower than requested");
        return 0;
    }

    private double percentageDifference(double expectedValue, double actualValue) {
        return Math.abs(expectedValue - actualValue) * 100 / expectedValue;
    }

    private void validateRecommendationRequest(UserPreferenceRequest request) {
        if (request == null || request.getMaxBudget() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "maxBudget is required");
        }

        if (request.getMaxBudget() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "maxBudget must be greater than 0");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be 0 or greater");
        }

        if (size <= 0 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size must be between 1 and 100");
        }
    }

    private int calculateTotalPages(int totalCars, int size) {
        if (totalCars == 0) {
            return 0;
        }
        return (int) Math.ceil((double) totalCars / size);
    }

    private String buildMessage(List<RecommendedCar> recommendations) {
        if (recommendations.isEmpty()) {
            return "No strong matches found. Try increasing budget or relaxing one preference.";
        }
        return "Here are the best matches based on your preferences.";
    }
}
