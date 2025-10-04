# Currency Conversion API

A REST API for converting currencies using real-time exchange rates from external APIs.

## Features

- **Currency Conversion**: Convert amounts between different currencies using real-time exchange rates
- **Multiple Endpoints**: Support for both JSON POST requests and query parameter GET requests
- **Error Handling**: Comprehensive error handling for invalid currencies, network issues, and validation errors
- **API Documentation**: Interactive Swagger UI documentation
- **Validation**: Input validation for currency codes and amounts
- **Clean Architecture**: Following SOLID principles with service interfaces and proper separation of concerns

## Tech Stack

- **Spring Boot 3.5.6** - Main framework
- **Spring WebFlux** - For reactive HTTP client calls to external APIs
- **Spring Validation** - For request validation
- **Swagger/OpenAPI 3** - API documentation
- **Lombok** - Reduce boilerplate code
- **JUnit 5** - Unit and integration testing
- **Mockito** - Mocking framework for tests

## API Endpoints

### Convert Currency (POST)
```
POST /api/v1/currency/convert
Content-Type: application/json

{
    "sourceCurrency": "USD",
    "targetCurrency": "EUR", 
    "amount": 100.50
}
```

### Convert Currency (GET)
```
GET /api/v1/currency/convert?from=USD&to=EUR&amount=100.50
```

### Response Format
```json
{
    "sourceCurrency": "USD",
    "targetCurrency": "EUR",
    "originalAmount": 100.50,
    "convertedAmount": 85.42,
    "exchangeRate": 0.85,
    "timestamp": "2023-10-15T14:30:00"
}
```

## Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.6 or higher

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd CurrencyConvertion
```

2. **Build the project**
```bash
mvn clean compile
```

3. **Run tests**
```bash
mvn test
```

4. **Start the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

Once the application is running, you can access the interactive API documentation at:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api-docs

## Testing the API

### Using Swagger UI (Recommended)
1. Navigate to http://localhost:8080/swagger-ui.html
2. Expand the "Currency Conversion" section
3. Try the `/api/v1/currency/convert` endpoints
4. Use the example values or customize your own

### Using curl

**POST Request:**
```bash
curl -X POST "http://localhost:8080/api/v1/currency/convert" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceCurrency": "USD",
    "targetCurrency": "EUR",
    "amount": 100.00
  }'
```

**GET Request:**
```bash
curl "http://localhost:8080/api/v1/currency/convert?from=USD&to=EUR&amount=100.00"
```

### Example Responses

**Successful Conversion:**
```json
{
    "sourceCurrency": "USD",
    "targetCurrency": "EUR",
    "originalAmount": 100.00,
    "convertedAmount": 85.00,
    "exchangeRate": 0.85,
    "timestamp": "2023-10-15T14:30:00"
}
```

**Validation Error:**
```json
{
    "status": 400,
    "error": "Validation Error",
    "message": "Invalid input parameters: {amount=Amount must be greater than 0}",
    "timestamp": "2023-10-15T14:30:00"
}
```

**Currency Not Found:**
```json
{
    "status": 404,
    "error": "Currency Not Found",
    "message": "Target currency not found: XYZ",
    "timestamp": "2023-10-15T14:30:00"
}
```

**External Service Error:**
```json
{
    "status": 503,
    "error": "External Service Error", 
    "message": "Exchange rate service is temporarily unavailable",
    "timestamp": "2023-10-15T14:30:00"
}
```

## Supported Currency Codes

The API supports all currency codes available from the external exchange rate API (exchangerate-api.com), including but not limited to:

- USD (US Dollar)
- EUR (Euro)
- GBP (British Pound)
- JPY (Japanese Yen)
- CAD (Canadian Dollar)
- AUD (Australian Dollar)
- CHF (Swiss Franc)
- CNY (Chinese Yuan)
- And many more...

## Configuration

The application can be configured via `application.properties`:

```properties
# Server Configuration
server.port=8080

# External API Configuration
external.api.exchange-rate.base-url=https://api.exchangerate-api.com/v4/latest
external.api.exchange-rate.timeout=10000

# Swagger Configuration
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
```

## Architecture

The application follows a clean architecture pattern:

```
├── controller/          # REST controllers
├── service/            # Business logic interfaces
│   └── impl/          # Service implementations
├── dto/               # Data Transfer Objects
├── exception/         # Custom exceptions and error handling
└── config/           # Configuration classes
```

## Error Handling

The API provides comprehensive error handling:

- **400 Bad Request**: Invalid input parameters or validation errors
- **404 Not Found**: Currency code not supported
- **503 Service Unavailable**: External API unavailable or timeout
- **500 Internal Server Error**: Unexpected server errors

## Testing

The project includes comprehensive tests:

- **Unit Tests**: Test individual components in isolation
- **Integration Tests**: Test the complete request/response flow
- **Controller Tests**: Test REST endpoints with mocked services

Run tests with:
```bash
mvn test
```

## External API

This application uses the free exchangerate-api.com service for real-time exchange rates. No API key is required for basic usage.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License.
