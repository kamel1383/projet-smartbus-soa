package tn.smartbus.transport.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import tn.smartbus.transport.entity.BusCategory;
import tn.smartbus.transport.projection.BusCategoryProjection;

@RepositoryRestResource(
    path = "categories",
    collectionResourceRel = "categories",
    excerptProjection = BusCategoryProjection.class
)
public interface BusCategoryRepository
        extends MongoRepository<BusCategory, String> {

    List<BusCategory> findByNameContainingIgnoreCase(
        @Param("name") String name
    );
}