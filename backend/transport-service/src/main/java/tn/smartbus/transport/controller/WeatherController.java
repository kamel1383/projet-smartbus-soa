package tn.smartbus.transport.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.smartbus.transport.service.WeatherService;

@RestController
public class WeatherController {

    private final WeatherService service;

    public WeatherController(WeatherService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/stations/weather-tunis")
    public Map<String, Object> getTunisWeather() {
        return service.getTunisWeather();
    }
}