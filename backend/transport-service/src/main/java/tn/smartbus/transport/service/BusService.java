package tn.smartbus.transport.service;

import java.util.List;

import org.springframework.stereotype.Service;

import tn.smartbus.transport.dto.BusRequest;
import tn.smartbus.transport.dto.BusResponse;
import tn.smartbus.transport.entity.Bus;
import tn.smartbus.transport.exception.ResourceNotFoundException;
import tn.smartbus.transport.mapper.BusMapper;
import tn.smartbus.transport.repository.BusRepository;

@Service
public class BusService {

    private final BusRepository repository;
    private final BusMapper mapper;

    public BusService(BusRepository repository, BusMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<BusResponse> findAll() {
        return repository.findAll()
            .stream()
            .map(mapper::toResponse)
            .toList();
    }

    public BusResponse findById(String id) {
        return mapper.toResponse(findBus(id));
    }

    public BusResponse create(BusRequest request) {
        Bus bus = mapper.toEntity(null, request);
        return mapper.toResponse(repository.save(bus));
    }

    public BusResponse update(String id, BusRequest request) {
        findBus(id);

        Bus bus = mapper.toEntity(id, request);
        return mapper.toResponse(repository.save(bus));
    }

    public void delete(String id) {
        Bus bus = findBus(id);
        repository.delete(bus);
    }

    private Bus findBus(String id) {
        return repository.findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException("Bus not found")
            );
    }
}