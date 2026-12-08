package tn.smartbus.transport.mapper;

import org.springframework.stereotype.Component;
import tn.smartbus.transport.dto.BusRequest;
import tn.smartbus.transport.dto.BusResponse;
import tn.smartbus.transport.entity.Bus;

@Component
public class BusMapper {

    public Bus toEntity(String id, BusRequest request) {
        return new Bus(
            id,
            request.registrationNumber().trim(),
            request.capacity()
        );
    }

    public BusResponse toResponse(Bus bus) {
        return new BusResponse(
            bus.id(),
            bus.registrationNumber(),
            bus.capacity()
        );
    }
}