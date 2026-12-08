package tn.smartbus.fare.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.smartbus.fare.entity.Fare;
import tn.smartbus.fare.service.FareService;

@RestController
@RequestMapping("/api/v1/fares")
public class FareController {

    private final FareService service;

    public FareController(FareService service) {
        this.service = service;
    }

    @GetMapping
    public List<Fare> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Fare findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Fare> create(
        @Valid @RequestBody Fare fare
    ) {
        Fare created = service.create(fare);

        return ResponseEntity
            .created(URI.create("/api/v1/fares/" + created.id()))
            .body(created);
    }

    @PutMapping("/{id}")
    public Fare update(
        @PathVariable String id,
        @Valid @RequestBody Fare fare
    ) {
        return service.update(id, fare);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}