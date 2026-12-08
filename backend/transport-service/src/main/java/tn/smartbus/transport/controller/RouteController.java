package tn.smartbus.transport.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.smartbus.transport.entity.Route;
import tn.smartbus.transport.service.RouteService;

@RestController
@RequestMapping("/api/v1/routes")
public class RouteController {

    private final RouteService service;

    public RouteController(RouteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Route> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Route findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Route> create(
        @Valid @RequestBody Route route
    ) {
        Route created = service.create(route);

        return ResponseEntity
            .created(URI.create("/api/v1/routes/" + created.id()))
            .body(created);
    }

    @PutMapping("/{id}")
    public Route update(
        @PathVariable String id,
        @Valid @RequestBody Route route
    ) {
        return service.update(id, route);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}