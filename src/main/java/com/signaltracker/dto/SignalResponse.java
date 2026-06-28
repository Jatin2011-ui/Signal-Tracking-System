package com.signaltracker.dto;

import com.signaltracker.entity.Direction;
import com.signaltracker.entity.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SignalResponse {

    private Long id;
    private String symbol;
    private Direction direction;
    private BigDecimal entryPrice;
    private BigDecimal stopLoss;
    private BigDecimal targetPrice;
    private LocalDateTime entryTime;
    private LocalDateTime expiryTime;
    private LocalDateTime createdAt;
    private Status status;
    private BigDecimal realizedRoi;
    private BigDecimal currentPrice;
    private BigDecimal currentRoi;

    public SignalResponse() {}

    public SignalResponse(Long id, String symbol, Direction direction, BigDecimal entryPrice,
                          BigDecimal stopLoss, BigDecimal targetPrice, LocalDateTime entryTime,
                          LocalDateTime expiryTime, LocalDateTime createdAt, Status status,
                          BigDecimal realizedRoi, BigDecimal currentPrice, BigDecimal currentRoi) {
        this.id = id;
        this.symbol = symbol;
        this.direction = direction;
        this.entryPrice = entryPrice;
        this.stopLoss = stopLoss;
        this.targetPrice = targetPrice;
        this.entryTime = entryTime;
        this.expiryTime = expiryTime;
        this.createdAt = createdAt;
        this.status = status;
        this.realizedRoi = realizedRoi;
        this.currentPrice = currentPrice;
        this.currentRoi = currentRoi;
    }

    // Getters
    public Long getId() { return id; }
    public String getSymbol() { return symbol; }
    public Direction getDirection() { return direction; }
    public BigDecimal getEntryPrice() { return entryPrice; }
    public BigDecimal getStopLoss() { return stopLoss; }
    public BigDecimal getTargetPrice() { return targetPrice; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public LocalDateTime getExpiryTime() { return expiryTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Status getStatus() { return status; }
    public BigDecimal getRealizedRoi() { return realizedRoi; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public BigDecimal getCurrentRoi() { return currentRoi; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public void setEntryPrice(BigDecimal entryPrice) { this.entryPrice = entryPrice; }
    public void setStopLoss(BigDecimal stopLoss) { this.stopLoss = stopLoss; }
    public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setStatus(Status status) { this.status = status; }
    public void setRealizedRoi(BigDecimal realizedRoi) { this.realizedRoi = realizedRoi; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public void setCurrentRoi(BigDecimal currentRoi) { this.currentRoi = currentRoi; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String symbol;
        private Direction direction;
        private BigDecimal entryPrice;
        private BigDecimal stopLoss;
        private BigDecimal targetPrice;
        private LocalDateTime entryTime;
        private LocalDateTime expiryTime;
        private LocalDateTime createdAt;
        private Status status;
        private BigDecimal realizedRoi;
        private BigDecimal currentPrice;
        private BigDecimal currentRoi;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder symbol(String symbol) { this.symbol = symbol; return this; }
        public Builder direction(Direction direction) { this.direction = direction; return this; }
        public Builder entryPrice(BigDecimal entryPrice) { this.entryPrice = entryPrice; return this; }
        public Builder stopLoss(BigDecimal stopLoss) { this.stopLoss = stopLoss; return this; }
        public Builder targetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; return this; }
        public Builder entryTime(LocalDateTime entryTime) { this.entryTime = entryTime; return this; }
        public Builder expiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder status(Status status) { this.status = status; return this; }
        public Builder realizedRoi(BigDecimal realizedRoi) { this.realizedRoi = realizedRoi; return this; }
        public Builder currentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; return this; }
        public Builder currentRoi(BigDecimal currentRoi) { this.currentRoi = currentRoi; return this; }

        public SignalResponse build() {
            return new SignalResponse(id, symbol, direction, entryPrice, stopLoss, targetPrice,
                    entryTime, expiryTime, createdAt, status, realizedRoi, currentPrice, currentRoi);
        }
    }
}
