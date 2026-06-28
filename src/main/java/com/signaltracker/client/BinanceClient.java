package com.signaltracker.client;

import com.signaltracker.exception.BinanceApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class BinanceClient {

    private static final Logger logger = LoggerFactory.getLogger(BinanceClient.class);

    private final RestClient restClient;
    private final String baseUrl;

    public BinanceClient(@Value("${binance.api.base-url}") String baseUrl,
                         @Value("${binance.api.timeout}") int timeout) {
        this.baseUrl = baseUrl;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public BigDecimal getCurrentPrice(String symbol) {
        try {
            Map<String, Object> response = restClient.get()
                    .uri("/api/v3/ticker/price?symbol={symbol}", symbol.toUpperCase())
                    .retrieve()
                    .body(Map.class);

            if (response == null || !response.containsKey("price")) {
                throw new BinanceApiException("Invalid response from Binance API for symbol: " + symbol);
            }

            String priceStr = (String) response.get("price");
            return new BigDecimal(priceStr);

        } catch (BinanceApiException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching price from Binance for symbol: {}", symbol, e);
            if (e.getMessage() != null && e.getMessage().contains("400")) {
                throw new BinanceApiException("Invalid symbol: " + symbol);
            }
            throw new BinanceApiException("Failed to fetch price from Binance API: " + e.getMessage(), e);
        }
    }
}
