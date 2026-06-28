# Trading Signal Tracking Application

A backend application for creating and tracking trading signals with real-time market data from Binance.

## Tech Stack

- Java 17
- Spring Boot 3.2.5
- Spring MVC
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- Lombok
- Jakarta Validation
- springdoc-openapi (Swagger)

## Folder Structure

```
src/main/java/com/signaltracker/
├── client/          # Binance API client
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data Transfer Objects
├── entity/          # JPA entities and enums
├── exception/       # Exception classes
├── repository/      # JPA repositories
├── service/         # Business logic
└── validation/      # Custom validators
```

## Database Setup

### PostgreSQL Configuration

1. Install PostgreSQL if not already installed
2. Create a database named `signal_tracker`:

```sql
CREATE DATABASE signal_tracker;
```

3. Update the database credentials in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/signal_tracker
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## How to Run

1. Clone the repository
2. Make sure PostgreSQL is running
3. Run the application:

```bash
mvn spring-boot:run
```

Or run the `TradingSignalApplication` class from your IDE.

The application will start on port `8080` by default.

## Swagger URL

Once the application is running, access Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

API documentation (OpenAPI 3.0) is available at:

```
http://localhost:8080/v3/api-docs
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/signals` | Create a new trading signal |
| GET | `/api/signals` | Get all trading signals |
| GET | `/api/signals/{id}` | Get a signal by ID with current market price |
| DELETE | `/api/signals/{id}` | Delete a signal |
| GET | `/api/signals/{id}/status` | Get signal status with refreshed market data |

### Request Body (POST /api/signals)

```json
{
  "symbol": "BTCUSDT",
  "direction": "BUY",
  "entryPrice": 50000.00,
  "stopLoss": 49000.00,
  "targetPrice": 52000.00,
  "entryTime": "2024-01-15T10:00:00",
  "expiryTime": "2024-01-16T10:00:00"
}
```

## Testing Instructions

Run all unit tests:

```bash
mvn test
```

### Test Coverage

The test suite includes:

- **BUY Validation Tests**: Verifies stop loss and target price validation for BUY signals
- **SELL Validation Tests**: Verifies stop loss and target price validation for SELL signals
- **Time Validation Tests**: Verifies expiry time and entry time constraints
- **BUY Target Hit Tests**: Verifies correct status when target is reached
- **BUY Stop Loss Tests**: Verifies correct status when stop loss is hit
- **SELL Target Hit Tests**: Verifies correct status when target is reached
- **SELL Stop Loss Tests**: Verifies correct status when stop loss is hit
- **Expiry Logic Tests**: Verifies signal expiration behavior
- **BUY ROI Tests**: Verifies ROI calculation for BUY signals
- **SELL ROI Tests**: Verifies ROI calculation for SELL signals

## Business Logic Flow

### Signal Creation

1. User creates a signal with symbol, direction, entry price, stop loss, target price, entry time, and expiry time
2. Signal is validated based on direction:
   - BUY: Stop loss must be < entry price, target must be > entry price
   - SELL: Stop loss must be > entry price, target must be < entry price
3. Entry time cannot be more than 24 hours in the past
4. Expiry time must be after entry time

### Status Evaluation

When a signal is fetched (GET /signals/{id} or GET /signals/{id}/status):

1. Current market price is fetched from Binance API
2. Signal status is evaluated:

**BUY Signal:**
- If current price >= target price → Status = TARGET_HIT
- If current price <= stop loss → Status = STOPLOSS_HIT

**SELL Signal:**
- If current price <= target price → Status = TARGET_HIT
- If current price >= stop loss → Status = STOPLOSS_HIT

**Expiry:**
- If current time > expiry time and target/stop loss not hit → Status = EXPIRED

### Final States

Once a signal reaches TARGET_HIT, STOPLOSS_HIT, or EXPIRED, it never changes again.

### ROI Calculation

- **BUY**: (CurrentPrice - EntryPrice) / EntryPrice * 100
- **SELL**: (EntryPrice - CurrentPrice) / EntryPrice * 100

ROI is rounded to two decimal places.

- For OPEN signals: ROI is returned as `currentRoi` (live, not stored)
- For final states (TARGET_HIT, STOPLOSS_HIT): ROI is stored as `realizedRoi`

## Binance Integration

The application integrates with the Binance public API to fetch real-time price data.

**Endpoint used:** `https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT`

No API key is required for this public endpoint.

Error handling:
- Invalid symbol: Returns 400 Bad Request
- API unavailable: Returns 502 Bad Gateway
- Timeout: Returns 502 Bad Gateway (configurable in application.properties)

## Error Handling

The application returns appropriate HTTP status codes:

| Status Code | Description |
|-------------|-------------|
| 200 | Success |
| 201 | Created |
| 204 | No Content (for delete) |
| 400 | Validation Error |
| 404 | Signal Not Found |
| 500 | Internal Server Error |
| 502 | Binance API Error |

## License

MIT License
