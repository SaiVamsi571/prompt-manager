package org.api.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoutesConfig {

    @Bean
    public RouteLocator customRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r.path("/users/**")
                        .uri("lb://user-service"))
                .route("product-service", r -> r.path("/products/**")
                        .uri("lb://product-service"))
                .route("cart-service", r -> r.path("/cart/**")
                        .uri("lb://cart-service"))
                .route("order-service", r -> r.path("/orders/**")
                        .uri("lb://order-service"))
                .route("payment-service", r -> r.path("/payment/**")
                        .uri("lb://payment-service"))
                .route("inventory", r -> r.path("/inventory/**")
                        .uri("lb://inventory-service"))
                .build();
    }
}
