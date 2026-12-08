package tn.smartbus.transport.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.smartbus.transport.entity.Station;
import tn.smartbus.transport.service.StationService;

@RestController
@RequestMapping("/api/v1/stations")
public class StationController {

    private final StationService service;

    public StationController(StationService service) {
        this.service = service;
    }

    @GetMapping
    public List<Station> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Station findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<Station> create(
        @Valid @RequestBody Station station
    ) {
        Station created = service.create(station);

        return ResponseEntity
            .created(URI.create("/api/v1/stations/" + created.id()))
            .body(created);
    }

    @PutMapping("/{id}")
    public Station update(
        @PathVariable String id,
        @Valid @RequestBody Station station
    ) {
        return service.update(id, station);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}