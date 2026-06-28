package com.signaltracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI tradingSignalOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trading Signal Tracking API")
                        .description("API for creating and tracking trading signals with real-time market data from Binance")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Signal Tracker Team")
                                .email("support@signaltracker.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
