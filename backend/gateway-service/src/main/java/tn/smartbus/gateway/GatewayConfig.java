package tn.smartbus.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(
        RouteLocatorBuilder builder,
        @Value("${OPERATOR_URL:http://localhost:9084}") String operatorUrl
    ) {
        return builder.routes()

            .route("transport-route", route -> route
                .path(
                    "/api/v1/buses",
                    "/api/v1/buses/**",
                    "/api/v1/stations",
                    "/api/v1/stations/**",
                    "/api/v1/routes",
                    "/api/v1/routes/**"
                )
                .uri("lb://transport-service"))

            .route("fare-route", route -> route
                .path(
                    "/api/v1/fares",
                    "/api/v1/fares/**"
                )
                .uri("lb://fare-service"))

            .route("category-route", route -> route
                .path(
                    "/catalog",
                    "/catalog/",
                    "/catalog/categories",
                    "/catalog/categories/**",
                    "/catalog/profile",
                    "/catalog/profile/**"
                )
                .uri("lb://transport-service"))

            .route("operator-route", route -> route
                .path(
                    "/api/v1/operators",
                    "/api/v1/operators/**"
                )
                .uri(operatorUrl))

            .build();
    }
}