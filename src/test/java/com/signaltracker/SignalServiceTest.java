package com.signaltracker;

import com.signaltracker.client.BinanceClient;
import com.signaltracker.dto.SignalRequest;
import com.signaltracker.dto.SignalResponse;
import com.signaltracker.dto.StatusResponse;
import com.signaltracker.entity.Direction;
import com.signaltracker.entity.Signal;
import com.signaltracker.entity.Status;
import com.signaltracker.exception.SignalNotFoundException;
import com.signaltracker.repository.SignalRepository;
import com.signaltracker.service.SignalService;
import com.signaltracker.validation.SignalValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SignalServiceTest {

    @Mock
    private SignalRepository signalRepository;

    @Mock
    private BinanceClient binanceClient;

    @InjectMocks
    private SignalService signalService;

    private SignalValidator signalValidator;

    @BeforeEach
    void setUp() {
        signalValidator = new SignalValidator();
    }

    private SignalRequest createValidBuyRequest() {
        return SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();
    }

    private SignalRequest createValidSellRequest() {
        return SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.SELL)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("51000.00"))
                .targetPrice(new BigDecimal("48000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();
    }

    // Validation Tests

    @Test
    void testBuyValidation_StopLossHigherThanEntry_ShouldFail() {
        SignalRequest request = SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("51000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();

        assertFalse(signalValidator.isValid(request, null));
    }

    @Test
    void testBuyValidation_TargetLowerThanEntry_ShouldFail() {
        SignalRequest request = SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("49000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();

        assertFalse(signalValidator.isValid(request, null));
    }

    @Test
    void testBuyValidation_ValidRequest_ShouldPass() {
        SignalRequest request = createValidBuyRequest();
        assertTrue(signalValidator.isValid(request, null));
    }

    @Test
    void testSellValidation_StopLossLowerThanEntry_ShouldFail() {
        SignalRequest request = SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.SELL)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("48000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();

        assertFalse(signalValidator.isValid(request, null));
    }

    @Test
    void testSellValidation_TargetHigherThanEntry_ShouldFail() {
        SignalRequest request = SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.SELL)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("51000.00"))
                .targetPrice(new BigDecimal("51000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();

        assertFalse(signalValidator.isValid(request, null));
    }

    @Test
    void testSellValidation_ValidRequest_ShouldPass() {
        SignalRequest request = createValidSellRequest();
        assertTrue(signalValidator.isValid(request, null));
    }

    @Test
    void testTimeValidation_ExpiryBeforeEntry_ShouldFail() {
        SignalRequest request = SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().plusHours(1))
                .expiryTime(LocalDateTime.now())
                .build();

        assertFalse(signalValidator.isValid(request, null));
    }

    @Test
    void testTimeValidation_EntryTooFarInPast_ShouldFail() {
        SignalRequest request = SignalRequest.builder()
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(25))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .build();

        assertFalse(signalValidator.isValid(request, null));
    }

    // Status Evaluation Tests

    @Test
    void testBuySignal_TargetHit() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("53000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(Status.TARGET_HIT, response.getStatus());
        assertNotNull(response.getRealizedRoi());
        verify(signalRepository).save(signal);
    }

    @Test
    void testBuySignal_StopLossHit() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("48000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(Status.STOPLOSS_HIT, response.getStatus());
        assertNotNull(response.getRealizedRoi());
    }

    @Test
    void testSellSignal_TargetHit() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.SELL)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("51000.00"))
                .targetPrice(new BigDecimal("48000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("47000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(Status.TARGET_HIT, response.getStatus());
        assertNotNull(response.getRealizedRoi());
    }

    @Test
    void testSellSignal_StopLossHit() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.SELL)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("51000.00"))
                .targetPrice(new BigDecimal("48000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("52000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(Status.STOPLOSS_HIT, response.getStatus());
        assertNotNull(response.getRealizedRoi());
    }

    @Test
    void testSignalExpired() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(25))
                .expiryTime(LocalDateTime.now().minusHours(1))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("50500.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(Status.EXPIRED, response.getStatus());
    }

    @Test
    void testFinalStatusNotChanged() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.TARGET_HIT)
                .realizedRoi(new BigDecimal("4.00"))
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("48000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(Status.TARGET_HIT, response.getStatus());
        assertEquals(new BigDecimal("4.00"), response.getRealizedRoi());
    }

    // ROI Tests

    @Test
    void testBuyROI() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("51000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(new BigDecimal("2.00"), response.getCurrentRoi());
        assertNull(response.getRealizedRoi());
    }

    @Test
    void testSellROI() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.SELL)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("51000.00"))
                .targetPrice(new BigDecimal("48000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("49000.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        SignalResponse response = signalService.getSignalById(1L);

        assertEquals(new BigDecimal("2.00"), response.getCurrentRoi());
        assertNull(response.getRealizedRoi());
    }

    @Test
    void testSignalNotFound() {
        when(signalRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(SignalNotFoundException.class, () -> signalService.getSignalById(999L));
    }

    @Test
    void testGetSignalStatus() {
        Signal signal = Signal.builder()
                .id(1L)
                .symbol("BTCUSDT")
                .direction(Direction.BUY)
                .entryPrice(new BigDecimal("50000.00"))
                .stopLoss(new BigDecimal("49000.00"))
                .targetPrice(new BigDecimal("52000.00"))
                .entryTime(LocalDateTime.now().minusHours(1))
                .expiryTime(LocalDateTime.now().plusHours(24))
                .status(Status.OPEN)
                .build();

        when(signalRepository.findById(1L)).thenReturn(Optional.of(signal));
        when(binanceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("50500.00"));
        when(signalRepository.save(any(Signal.class))).thenReturn(signal);

        StatusResponse response = signalService.getSignalStatus(1L);

        assertEquals(Status.OPEN, response.getStatus());
        assertEquals(new BigDecimal("50500.00"), response.getCurrentPrice());
        assertEquals(new BigDecimal("1.00"), response.getCurrentRoi());
    }
}
