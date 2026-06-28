package com.signaltracker.dto;

import com.signaltracker.entity.Direction;
import com.signaltracker.entity.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StatusResponse {

    private Long id;
    private String symbol;
    private Direction direction;
    private BigDecimal entryPrice;
    private BigDecimal stopLoss;
    private BigDecimal targetPrice;
    private LocalDateTime entryTime;
    private LocalDateTime expiryTime;
    private Status status;
    private BigDecimal currentPrice;
    private BigDecimal currentRoi;
    private BigDecimal realizedRoi;

    public StatusResponse() {}

    public StatusResponse(Long id, String symbol, Direction direction, BigDecimal entryPrice,
                          BigDecimal stopLoss, BigDecimal targetPrice, LocalDateTime entryTime,
                          LocalDateTime expiryTime, Status status, BigDecimal currentPrice,
                          BigDecimal currentRoi, BigDecimal realizedRoi) {
        this.id = id;
        this.symbol = symbol;
        this.direction = direction;
        this.entryPrice = entryPrice;
        this.stopLoss = stopLoss;
        this.targetPrice = targetPrice;
        this.entryTime = entryTime;
        this.expiryTime = expiryTime;
        this.status = status;
        this.currentPrice = currentPrice;
        this.currentRoi = currentRoi;
        this.realizedRoi = realizedRoi;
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
    public Status getStatus() { return status; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public BigDecimal getCurrentRoi() { return currentRoi; }
    public BigDecimal getRealizedRoi() { return realizedRoi; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public void setEntryPrice(BigDecimal entryPrice) { this.entryPrice = entryPrice; }
    public void setStopLoss(BigDecimal stopLoss) { this.stopLoss = stopLoss; }
    public void setTargetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }
    public void setExpiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; }
    public void setStatus(Status status) { this.status = status; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public void setCurrentRoi(BigDecimal currentRoi) { this.currentRoi = currentRoi; }
    public void setRealizedRoi(BigDecimal realizedRoi) { this.realizedRoi = realizedRoi; }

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
        private Status status;
        private BigDecimal currentPrice;
        private BigDecimal currentRoi;
        private BigDecimal realizedRoi;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder symbol(String symbol) { this.symbol = symbol; return this; }
        public Builder direction(Direction direction) { this.direction = direction; return this; }
        public Builder entryPrice(BigDecimal entryPrice) { this.entryPrice = entryPrice; return this; }
        public Builder stopLoss(BigDecimal stopLoss) { this.stopLoss = stopLoss; return this; }
        public Builder targetPrice(BigDecimal targetPrice) { this.targetPrice = targetPrice; return this; }
        public Builder entryTime(LocalDateTime entryTime) { this.entryTime = entryTime; return this; }
        public Builder expiryTime(LocalDateTime expiryTime) { this.expiryTime = expiryTime; return this; }
        public Builder status(Status status) { this.status = status; return this; }
        public Builder currentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; return this; }
        public Builder currentRoi(BigDecimal currentRoi) { this.currentRoi = currentRoi; return this; }
        public Builder realizedRoi(BigDecimal realizedRoi) { this.realizedRoi = realizedRoi; return this; }

        public StatusResponse build() {
            return new StatusResponse(id, symbol, direction, entryPrice, stopLoss, targetPrice,
                    entryTime, expiryTime, status, currentPrice, currentRoi, realizedRoi);
        }
    }
}
