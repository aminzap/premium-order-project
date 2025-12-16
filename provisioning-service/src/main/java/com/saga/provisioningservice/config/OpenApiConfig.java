package com.saga.provisioningservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(title = "Provisioning Service API", version = "1.0"),
        // This tells Swagger that the API is served under the gateway's path
        servers = {
                @Server(url = "/api/v1/provisioning-service", description = "API Gateway URL")
        }
)
public class OpenApiConfig {
    // No beans needed, just the annotations
}
