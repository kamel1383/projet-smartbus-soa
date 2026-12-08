package tn.smartbus.transport.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "fare-service")
public interface FareClient {

    @GetMapping("/api/v1/fares")
    List<FareResponse> findAll();
}