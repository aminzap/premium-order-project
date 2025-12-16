package com.saga.orderservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Order Service API", version = "1.0"),
        // This single entry now works for ALL controllers in this service
        servers = {
                @Server(url = "/api/v1/order-service", description = "Gateway URL for Order Service")
        }
)
public class OpenApiConfig {
}
