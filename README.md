# Car Recommendation Backend

A simple Spring Boot backend for a car research and recommendation platform.

The goal of this project is to help a buyer move from "I don't know what to buy" to a confident shortlist by matching their preferences against a curated car dataset.
The beauty of this app comes from the fact that it was built using AI with minimum human intervention- ready and shipped in about an hour.

## Overview

This backend exposes REST APIs to:

- Browse available cars
- Filter and paginate cars
- Fetch a single car by id
- Generate a ranked shortlist based on buyer preferences

The application intentionally keeps the architecture simple for a take-home assignment:

- No database
- `cars.json` as the primary data source
- Java 21
- Spring Boot
- Lombok
- REST APIs
- Docker support
- AI
- Codex
- Claude

## Tech Stack

- Java 21
- Spring Boot 4
- Maven
- Lombok
- Jackson
- Docker

## Project Structure

```text
src/main/java/com/cardekho/recommendation
├── config
│   └── CorsConfig.java
├── controller
│   └── RecommendationController.java
├── dto
│   ├── CarRecommendationResponse.java
│   ├── CarSearchResponse.java
│   └── UserPreferenceRequest.java
├── loader
│   └── CarDataLoader.java
├── model
│   └── Car.java
├── service
│   ├── RecommendationService.java
│   └── RecommendationWeight.java
└── RecommendationApplication.java
```

## Data Source

Cars are loaded from:

```text
src/main/resources/cars.json
```

Each car contains:

- `id`
- `name`
- `brand`
- `prices`
- `mileage`
- `safetyRating`
- `transmission`
- `bodyType`
- `seatingCapacity`
- `enginePower`

Prices are represented in lakhs.

## Recommendation Approach

The recommendation logic uses a transparent weighted scoring model.

Each car is scored across:

- Budget
- Mileage
- Safety rating
- Transmission
- Body type
- Seating capacity

The API returns:

- Matching cars
- Score for each car
- Positive match reasons
- Tradeoffs explaining why a car may not be perfect

Budget, mileage, and safety are not treated as hard filters. For example, a car slightly above budget can still appear in the shortlist with a lower score and a tradeoff.

## APIs

### Health Check

Spring Boot default startup verifies application health through the running service.

### Get Cars

```http
GET /cars
```

Supports pagination and filters.

Query parameters:

| Parameter | Type | Description |
| --- | --- | --- |
| `page` | integer | Page number, starts from `0`. Default: `0` |
| `size` | integer | Page size. Default: `10`, max: `100` |
| `brand` | string | Filter by brand |
| `minPrice` | double | Minimum price in lakhs |
| `maxPrice` | double | Maximum price in lakhs |
| `minMileage` | double | Minimum mileage |
| `maxMileage` | double | Maximum mileage |
| `seatingCapacity` | integer | Minimum seating capacity |
| `transmission` | string | Transmission type |
| `minSafetyRating` | double | Minimum safety rating |

Example:

```http
GET /cars?page=0&size=5&brand=Tata&maxPrice=15&minSafetyRating=4
```

Sample response:

```json
{
  "page": 0,
  "size": 5,
  "totalCars": 3,
  "totalPages": 1,
  "cars": [
    {
      "id": "car-005",
      "name": "Punch Creative",
      "brand": "Tata",
      "prices": 9.52,
      "mileage": 20.09,
      "safetyRating": 5.0,
      "transmission": "Manual",
      "bodyType": "SUV",
      "seatingCapacity": 5,
      "enginePower": 87
    }
  ]
}
```

### Get Car By Id

```http
GET /car?carId=car-001
```

Sample response:

```json
{
  "id": "car-001",
  "name": "Swift ZXI",
  "brand": "Maruti Suzuki",
  "prices": 8.29,
  "mileage": 22.38,
  "safetyRating": 3.0,
  "transmission": "Manual",
  "bodyType": "Hatchback",
  "seatingCapacity": 5,
  "enginePower": 89
}
```

### Get Recommendations

```http
POST /recommendation
```

`maxBudget` is mandatory. Other fields are optional.

Sample request:

```json
{
  "maxBudget": 12,
  "minMileage": 18,
  "minSafetyRating": 4,
  "transmission": "Manual",
  "bodyTypes": ["SUV", "Hatchback"],
  "seatingCapacity": 5
}
```

Sample response:

```json
{
  "totalCarsConsidered": 20,
  "totalRecommendations": 5,
  "message": "Here are the best matches based on your preferences.",
  "recommendations": [
    {
      "car": {
        "id": "car-005",
        "name": "Punch Creative",
        "brand": "Tata",
        "prices": 9.52,
        "mileage": 20.09,
        "safetyRating": 5.0,
        "transmission": "Manual",
        "bodyType": "SUV",
        "seatingCapacity": 5,
        "enginePower": 87
      },
      "score": 100,
      "matchReasons": [
        "Fits within budget",
        "Meets mileage preference",
        "Meets safety preference",
        "Matches transmission preference",
        "Matches body type preference",
        "Has required seating capacity"
      ],
      "tradeoffs": []
    }
  ]
}
```

## Running Locally

### Prerequisites

- Java 21
- Maven, or use the included Maven wrapper

### Start The Application

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

The service starts on:

```text
http://localhost:8080
```

## CORS Configuration

Allowed frontend domains are configured using the `ALLOWED_DOMAIN` environment variable.

Single domain:

```bash
ALLOWED_DOMAIN=http://localhost:3000
```

Multiple domains:

```bash
ALLOWED_DOMAIN=http://localhost:3000,https://your-frontend.com
```

If not provided, the app defaults to:

```text
http://localhost:3000
```

## Running Tests

```bash
./mvnw test
```

On Windows:

```bash
mvnw.cmd test
```

## Docker

Build the image:

```bash
docker build -t recommendation-backend .
```

Run the container:

```bash
docker run -p 8080:8080 -e ALLOWED_DOMAIN=http://localhost:3000 recommendation-backend
```

## Example Curl Commands

Get cars:

```bash
curl "http://localhost:8080/cars?page=0&size=5"
```

Filter cars:

```bash
curl "http://localhost:8080/cars?brand=Tata&maxPrice=15&minSafetyRating=4"
```

Get one car:

```bash
curl "http://localhost:8080/car?carId=car-001"
```

Get recommendations:

```bash
curl -X POST "http://localhost:8080/recommendation" \
  -H "Content-Type: application/json" \
  -d '{
    "maxBudget": 12,
    "minMileage": 18,
    "minSafetyRating": 4,
    "transmission": "Manual",
    "bodyTypes": ["SUV", "Hatchback"],
    "seatingCapacity": 5
  }'
```

## Assumptions

- Prices are represented in lakhs.
- `seatingCapacity` filter means minimum required seating capacity.
- Recommendation output is capped to the top 5 cars.
- This assignment intentionally avoids a database to keep the system lightweight and easy to review.

## Possible Future Improvements

- Add unit tests for scoring logic
- Add validation annotations on request DTOs
- Add OpenAPI/Swagger documentation
- Add richer buyer intent fields such as city use, highway use, family size, and performance preference
- Make scoring weights configurable
- Add authentication
- Add a nosql db for database
- Session management - store user activity in cookies
