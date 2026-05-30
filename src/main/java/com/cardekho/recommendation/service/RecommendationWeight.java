package com.cardekho.recommendation.service;

public enum RecommendationWeight {

    BUDGET(25),
    MILEAGE(20),
    SAFETY(20),
    TRANSMISSION(15),
    BODY_TYPE(10),
    SEATING_CAPACITY(10);

    private final int score;

    RecommendationWeight(int score) {
        this.score = score;
    }

    public int score() {
        return score;
    }
}
