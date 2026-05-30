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
public class CarSearchResponse {

    private Integer page;
    private Integer size;
    private Integer totalCars;
    private Integer totalPages;
    private List<Car> cars;
}
