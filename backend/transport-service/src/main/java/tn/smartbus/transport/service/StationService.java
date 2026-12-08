package tn.smartbus.transport.service;

import java.util.List;
import org.springframework.stereotype.Service;
import tn.smartbus.transport.entity.Station;
import tn.smartbus.transport.exception.ResourceNotFoundException;
import tn.smartbus.transport.repository.StationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tn.smartbus.transport.repository.RouteRepository;
@Service
public class StationService {

    private final StationRepository repository;
private final RouteRepository routes;

public StationService(
    StationRepository repository,
    RouteRepository routes
) {
    this.repository = repository;
    this.routes = routes;
}

    public List<Station> findAll() {
        return repository.findAll();
    }

    public Station findById(String id) {
        return repository.findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException("Station not found")
            );
    }

    public Station create(Station station) {
        Station created = new Station(
            null,
            station.name().trim(),
            station.city().trim()
        );

        return repository.save(created);
    }

    public Station update(String id, Station station) {
        findById(id);

        Station updated = new Station(
            id,
            station.name().trim(),
            station.city().trim()
        );

        return repository.save(updated);
    }

    public void delete(String id) {
    Station station = findById(id);

    if (routes.existsByDepartureStationIdOrArrivalStationId(id, id)) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "This station is used by a route"
        );
    }

    repository.delete(station);
}
}