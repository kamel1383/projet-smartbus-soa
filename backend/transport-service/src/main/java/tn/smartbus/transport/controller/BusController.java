package tn.smartbus.transport.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.smartbus.transport.dto.BusRequest;
import tn.smartbus.transport.dto.BusResponse;
import tn.smartbus.transport.service.BusService;

@RestController
@RequestMapping("/api/v1/buses")
public class BusController {

    private final BusService service;

    public BusController(BusService service) {
        this.service = service;
    }

    @GetMapping
    public List<BusResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public BusResponse findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<BusResponse> create(
        @Valid @RequestBody BusRequest request
    ) {
        BusResponse response = service.create(request);

        return ResponseEntity
            .created(URI.create("/api/v1/buses/" + response.id()))
            .body(response);
    }

    @PutMapping("/{id}")
    public BusResponse update(
        @PathVariable String id,
        @Valid @RequestBody BusRequest request
    ) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}