package tn.smartbus.transport.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "buses")
public record Bus(
    @Id String id,
    String registrationNumber,
    int capacity
) {
}