package tn.smartbus.fare.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.smartbus.fare.entity.Fare;
import tn.smartbus.fare.repository.FareRepository;

@Service
public class FareService {

    private final FareRepository repository;

    public FareService(FareRepository repository) {
        this.repository = repository;
    }

    public List<Fare> findAll() {
        return repository.findAll();
    }

    public Fare findById(String id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Fare not found"
            ));
    }

    public Fare create(Fare fare) {
        Fare created = new Fare(
            null,
            fare.name().trim(),
            fare.amountMillimes()
        );

        return repository.save(created);
    }

    public Fare update(String id, Fare fare) {
        findById(id);

        Fare updated = new Fare(
            id,
            fare.name().trim(),
            fare.amountMillimes()
        );

        return repository.save(updated);
    }

    public void delete(String id) {
        repository.delete(findById(id));
    }
}