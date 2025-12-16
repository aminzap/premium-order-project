package com.saga.paymentservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Payment Service API", version = "1.0"),
        // This tells Swagger that the API is served under the gateway's path
        servers = {
                @Server(url = "/api/v1/payment-service", description = "API Gateway URL")
        }
)
public class OpenApiConfig {
    // No beans needed, just the annotations
}
