package tn.smartbus.transport.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "routes")
public record Route(
    @Id String id,

    @NotBlank
    @Size(max = 20)
    String code,

    @NotBlank
    @Size(max = 100)
    String name,

    @NotBlank
    String departureStationId,

    @NotBlank
    String arrivalStationId
) {
}