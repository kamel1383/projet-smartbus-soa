package tn.smartbus.fare.entity;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "fares")
public record Fare(
    @Id String id,

    @NotBlank
    @Size(max = 100)
    String name,

    @Min(0)
    @Max(1000000)
    int amountMillimes
) {
}