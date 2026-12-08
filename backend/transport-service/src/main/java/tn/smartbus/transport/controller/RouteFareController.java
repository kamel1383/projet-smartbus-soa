package tn.smartbus.transport.controller;

import java.util.List;

import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import tn.smartbus.transport.client.FareClient;
import tn.smartbus.transport.client.FareResponse;
import tn.smartbus.transport.service.RouteService;

@RestController
@RequestMapping("/api/v1/routes")
public class RouteFareController {

    private final RouteService routes;
    private final FareClient fares;
    private final CircuitBreaker circuitBreaker;

    public RouteFareController(
        RouteService routes,
        FareClient fares,
        Resilience4JCircuitBreakerFactory factory
    ) {
        this.routes = routes;
        this.fares = fares;
        this.circuitBreaker = factory.create("fareCatalog");
    }

    @GetMapping("/{id}/fare-options")
    public List<FareResponse> findFareOptions(@PathVariable String id) {
        routes.findById(id);

        return circuitBreaker.run(
            () -> fares.findAll(),
            error -> {
                throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Fare service is temporarily unavailable"
                );
            }
        );
    }
}