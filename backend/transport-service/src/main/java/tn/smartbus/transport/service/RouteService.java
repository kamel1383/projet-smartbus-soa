package tn.smartbus.transport.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.smartbus.transport.entity.Route;
import tn.smartbus.transport.exception.ResourceNotFoundException;
import tn.smartbus.transport.repository.RouteRepository;
import tn.smartbus.transport.repository.StationRepository;

@Service
public class RouteService {

    private final RouteRepository routes;
    private final StationRepository stations;

    public RouteService(
        RouteRepository routes,
        StationRepository stations
    ) {
        this.routes = routes;
        this.stations = stations;
    }

    public List<Route> findAll() {
        return routes.findAll();
    }

    public Route findById(String id) {
        return routes.findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException("Route not found")
            );
    }

    public Route create(Route route) {
        validateStations(route);

        return routes.save(copy(null, route));
    }

    public Route update(String id, Route route) {
        findById(id);
        validateStations(route);

        return routes.save(copy(id, route));
    }

    public void delete(String id) {
        routes.delete(findById(id));
    }

    private void validateStations(Route route) {
        if (route.departureStationId().equals(route.arrivalStationId())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Departure and arrival stations must be different"
            );
        }

        if (!stations.existsById(route.departureStationId())
            || !stations.existsById(route.arrivalStationId())) {
            throw new ResourceNotFoundException("Station not found");
        }
    }

    private Route copy(String id, Route route) {
        return new Route(
            id,
            route.code().trim(),
            route.name().trim(),
            route.departureStationId(),
            route.arrivalStationId()
        );
    }
}