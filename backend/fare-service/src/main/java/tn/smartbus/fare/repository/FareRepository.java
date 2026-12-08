package tn.smartbus.fare.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.smartbus.fare.entity.Fare;

public interface FareRepository extends MongoRepository<Fare, String> {
}