package com.signaltracker.service;

import com.signaltracker.client.BinanceClient;
import com.signaltracker.dto.SignalRequest;
import com.signaltracker.dto.SignalResponse;
import com.signaltracker.dto.StatusResponse;
import com.signaltracker.entity.Direction;
import com.signaltracker.entity.Signal;
import com.signaltracker.entity.Status;
import com.signaltracker.exception.SignalNotFoundException;
import com.signaltracker.repository.SignalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SignalService {

    private final SignalRepository signalRepository;
    private final BinanceClient binanceClient;

    public SignalService(SignalRepository signalRepository, BinanceClient binanceClient) {
        this.signalRepository = signalRepository;
        this.binanceClient = binanceClient;
    }

    @Transactional
    public SignalResponse createSignal(SignalRequest request) {
        Signal signal = Signal.builder()
                .symbol(request.getSymbol().toUpperCase())
                .direction(request.getDirection())
                .entryPrice(request.getEntryPrice())
                .stopLoss(request.getStopLoss())
                .targetPrice(request.getTargetPrice())
                .entryTime(request.getEntryTime())
                .expiryTime(request.getExpiryTime())
                .status(Status.OPEN)
                .build();

        Signal savedSignal = signalRepository.save(signal);
        return mapToResponse(savedSignal, null, null);
    }

    public List<SignalResponse> getAllSignals() {
        return signalRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(signal -> mapToResponse(signal, null, null))
                .collect(Collectors.toList());
    }

    public SignalResponse getSignalById(Long id) {
        Signal signal = signalRepository.findById(id)
                .orElseThrow(() -> new SignalNotFoundException(id));

        BigDecimal currentPrice = binanceClient.getCurrentPrice(signal.getSymbol());
        evaluateAndUpdateSignal(signal, currentPrice);
        signalRepository.save(signal);

        BigDecimal currentRoi = calculateRoi(signal, currentPrice);
        return mapToResponse(signal, currentPrice, currentRoi);
    }

    public StatusResponse getSignalStatus(Long id) {
        Signal signal = signalRepository.findById(id)
                .orElseThrow(() -> new SignalNotFoundException(id));

        BigDecimal currentPrice = binanceClient.getCurrentPrice(signal.getSymbol());
        evaluateAndUpdateSignal(signal, currentPrice);
        signalRepository.save(signal);

        BigDecimal currentRoi = calculateRoi(signal, currentPrice);
        return mapToStatusResponse(signal, currentPrice, currentRoi);
    }

    @Transactional
    public void deleteSignal(Long id) {
        if (!signalRepository.existsById(id)) {
            throw new SignalNotFoundException(id);
        }
        signalRepository.deleteById(id);
    }

    private void evaluateAndUpdateSignal(Signal signal, BigDecimal currentPrice) {
        // If signal is already in a final state, don't change it
        if (signal.getStatus() == Status.TARGET_HIT
                || signal.getStatus() == Status.STOPLOSS_HIT
                || signal.getStatus() == Status.EXPIRED) {
            return;
        }

        // Check for expiry
        if (LocalDateTime.now().isAfter(signal.getExpiryTime())) {
            signal.setStatus(Status.EXPIRED);
            return;
        }

        // Evaluate based on direction
        if (signal.getDirection() == Direction.BUY) {
            evaluateBuySignal(signal, currentPrice);
        } else {
            evaluateSellSignal(signal, currentPrice);
        }
    }

    private void evaluateBuySignal(Signal signal, BigDecimal currentPrice) {
        if (currentPrice.compareTo(signal.getTargetPrice()) >= 0) {
            signal.setStatus(Status.TARGET_HIT);
            signal.setRealizedRoi(calculateRoi(signal, currentPrice));
        } else if (currentPrice.compareTo(signal.getStopLoss()) <= 0) {
            signal.setStatus(Status.STOPLOSS_HIT);
            signal.setRealizedRoi(calculateRoi(signal, currentPrice));
        }
    }

    private void evaluateSellSignal(Signal signal, BigDecimal currentPrice) {
        if (currentPrice.compareTo(signal.getTargetPrice()) <= 0) {
            signal.setStatus(Status.TARGET_HIT);
            signal.setRealizedRoi(calculateRoi(signal, currentPrice));
        } else if (currentPrice.compareTo(signal.getStopLoss()) >= 0) {
            signal.setStatus(Status.STOPLOSS_HIT);
            signal.setRealizedRoi(calculateRoi(signal, currentPrice));
        }
    }

    private BigDecimal calculateRoi(Signal signal, BigDecimal currentPrice) {
        BigDecimal roi;
        if (signal.getDirection() == Direction.BUY) {
            roi = currentPrice.subtract(signal.getEntryPrice())
                    .divide(signal.getEntryPrice(), 10, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        } else {
            roi = signal.getEntryPrice().subtract(currentPrice)
                    .divide(signal.getEntryPrice(), 10, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }
        return roi.setScale(2, RoundingMode.HALF_UP);
    }

    private SignalResponse mapToResponse(Signal signal, BigDecimal currentPrice, BigDecimal currentRoi) {
        return SignalResponse.builder()
                .id(signal.getId())
                .symbol(signal.getSymbol())
                .direction(signal.getDirection())
                .entryPrice(signal.getEntryPrice())
                .stopLoss(signal.getStopLoss())
                .targetPrice(signal.getTargetPrice())
                .entryTime(signal.getEntryTime())
                .expiryTime(signal.getExpiryTime())
                .createdAt(signal.getCreatedAt())
                .status(signal.getStatus())
                .realizedRoi(signal.getRealizedRoi())
                .currentPrice(currentPrice)
                .currentRoi(currentRoi)
                .build();
    }

    private StatusResponse mapToStatusResponse(Signal signal, BigDecimal currentPrice, BigDecimal currentRoi) {
        return StatusResponse.builder()
                .id(signal.getId())
                .symbol(signal.getSymbol())
                .direction(signal.getDirection())
                .entryPrice(signal.getEntryPrice())
                .stopLoss(signal.getStopLoss())
                .targetPrice(signal.getTargetPrice())
                .entryTime(signal.getEntryTime())
                .expiryTime(signal.getExpiryTime())
                .status(signal.getStatus())
                .currentPrice(currentPrice)
                .currentRoi(currentRoi)
                .realizedRoi(signal.getRealizedRoi())
                .build();
    }
}
