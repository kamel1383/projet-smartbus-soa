package tn.smartbus.transport.service;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class WeatherService {

    private final RestClient client;

    public WeatherService() {
        HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

        JdkClientHttpRequestFactory factory =
            new JdkClientHttpRequestFactory(httpClient);

        factory.setReadTimeout(Duration.ofSeconds(5));

        client = RestClient.builder()
            .baseUrl("https://api.open-meteo.com")
            .requestFactory(factory)
            .build();
    }

    public Map<String, Object> getTunisWeather() {
        try {
            Map<String, Object> response = client.get()
                .uri(uri -> uri
                    .path("/v1/forecast")
                    .queryParam("latitude", "36.8065")
                    .queryParam("longitude", "10.1815")
                    .queryParam(
                        "current",
                        "temperature_2m,precipitation,wind_speed_10m"
                    )
                    .queryParam("timezone", "Africa/Tunis")
                    .build())
                .retrieve()
                .body(new ParameterizedTypeReference<
                    Map<String, Object>>() {});

            if (response == null
                || response.get("current") == null
                || response.get("current_units") == null) {
                throw unavailable();
            }

            return Map.of(
                "city", "Tunis",
                "source", "Open-Meteo",
                "current", response.get("current"),
                "units", response.get("current_units")
            );

        } catch (RestClientException exception) {
            throw unavailable();
        }
    }

    private ResponseStatusException unavailable() {
        return new ResponseStatusException(
            HttpStatus.SERVICE_UNAVAILABLE,
            "Weather service is temporarily unavailable"
        );
    }
}