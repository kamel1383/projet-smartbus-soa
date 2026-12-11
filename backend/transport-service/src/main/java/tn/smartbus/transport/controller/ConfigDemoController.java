package tn.smartbus.transport.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/routes")
public class ConfigDemoController {

    @Value("${demo.network-name:unknown}")
    private String networkName;

    @Value("${demo.environment:unknown}")
    private String environment;

    @GetMapping("/config-demo")
    public Map<String, String> configDemo() {
        return Map.of(
            "networkName", networkName,
            "environment", environment
        );
    }
}
