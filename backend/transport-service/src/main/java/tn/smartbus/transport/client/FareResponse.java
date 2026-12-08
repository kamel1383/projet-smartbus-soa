package tn.smartbus.transport.client;

public record FareResponse(
    String id,
    String name,
    int amountMillimes
) {
}