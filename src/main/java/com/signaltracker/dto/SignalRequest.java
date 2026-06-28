package com.signaltracker.dto;

import com.signaltracker.entity.Direction;
import com.signaltracker.validation.ValidSignal;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ValidSignal
public class SignalRequest {

    @NotBlank(message = "Symbol is required")
    private String symbol;

    @NotNull(message = "Direction is required")
    private Direction direction;

    @NotNull(message = "Entry price is required")
    @DecimalMin(value = "0.00000001", message = "Entry price must be greater than 0")
    private BigDecimal entryPrice;

    @NotNull(message = "Stop loss is required")
    @DecimalMin(value = "0.00000001", message = "Stop loss must be greater than 0")
    private BigDecimal stopLoss;

    @NotNull(message = "Target price is required")
    @DecimalMin(value = "0.00000001", message = "Target price must be greater than 0")
    private BigDecimal targetPrice;

    @NotNull(message = "Entry time is required")
    private LocalDateTime entryTime;

    @NotNull(message = "Expiry time is required")
    private LocalDateTime expiryTime;

    public SignalRequest() {}

    public SignalRequest(String symbol, Direction direction, BigDecimal entryPrice,
                         BigDecimal stopLoss, BigDecimal targetPrice,
                         LocalDateTime entryTime, LocalDateTime expiryTime) {
        this.symbol = symbol;
        this.direction = direction;
        this.entryPrice = entryPrice;
        this.stopLoss = stopLoss;
        this.targetPrice = targetPrice;
        this.entryTime = entryTime;
        this.expiryTime = expiryTime;
    }

    // Getters
    public String getSymbol() { return symbol; }
    public Direction getDirection() { return direction; }
    public BigDecimal getEntryPrice() { return entryPrice; }
    public BigDecimal getStopLoss() { return stopLoss; }
    public BigDecimal getTargetPrice() { return targetPrice; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExpiryTime() { return expiryTime; }

    // Setters
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public void setEntryPrice(BigDecimal entryPrice) { this.entryPrice = entryPrice; }
    public void setStopLoss(BigDecimal stopLoss) { this.stopLoss = stopLoss; }
    public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String symbol;
        private Direction direction;
        private BigDecimal entryPrice;
        private BigDecimal stopLoss;
        private BigDecimal targetPrice;
        private LocalDateTime entryTime;
        private LocalDateTime expiryTime;

        public Builder symbol(String symbol) { this.symbol = symbol; return this; }
        public Builder direction(Direction direction) { this.direction = direction; return this; }
        public Builder entryPrice(BigDecimal entryPrice) { this.entryPrice = entryPrice; return this; }
        public Builder stopLoss(BigDecimal stopLoss) { this.stopLoss = stopLoss; return this; }
        public Builder targetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; return this; }
        public Builder entryTime(LocalDateTime entryTime) { this.entryTime = entryTime; return this; }
        public Builder expiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; return this; }

        public SignalRequest build() {
            return new SignalRequest(symbol, direction, entryPrice, stopLoss, targetPrice, entryTime, expiryTime);
        }
    }
}
