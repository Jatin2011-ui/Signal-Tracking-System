package com.signaltracker.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "signals")
public class Signal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Direction direction;

    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal entryPrice;

    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal stopLoss;

    @Column(nullable = false, precision = 18, scale = 8)
    private BigDecimal targetPrice;

    @Column(nullable = false)
    private LocalDateTime entryTime;

    @Column(nullable = false)
    private LocalDateTime expiryTime;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(precision = 10, scale = 2)
    private BigDecimal realizedRoi;

    public Signal() {}

    public Signal(Long id, String symbol, Direction direction, BigDecimal entryPrice,
                  BigDecimal stopLoss, BigDecimal targetPrice, LocalDateTime entryTime,
                  LocalDateTime expiryTime, LocalDateTime createdAt, Status status,
                  BigDecimal realizedRoi) {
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

        public Signal build() {
            return new Signal(id, symbol, direction, entryPrice, stopLoss, targetPrice,
                    entryTime, expiryTime, createdAt, status, realizedRoi);
        }
    }
}
