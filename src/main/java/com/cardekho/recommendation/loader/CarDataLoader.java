package com.cardekho.recommendation.loader;

import com.cardekho.recommendation.model.Car;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class CarDataLoader {

    private final List<Car> cars;

    public CarDataLoader(ObjectMapper objectMapper) {
        this.cars = loadCars(objectMapper);
    }

    public List<Car> getCars() {
        return cars;
    }

    private List<Car> loadCars(ObjectMapper objectMapper) {
        try (InputStream inputStream = new ClassPathResource("cars.json").getInputStream()) {
            return objectMapper.readValue(inputStream, new TypeReference<>() {});
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load cars.json", exception);
        }
    }
}
