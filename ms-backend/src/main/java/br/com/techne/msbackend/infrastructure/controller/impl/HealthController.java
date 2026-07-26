package br.com.techne.msbackend.infrastructure.controller.impl;

import java.util.Map;

import br.com.techne.msbackend.infrastructure.controller.contracts.HealthControllerApi;

import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController implements HealthControllerApi {

    @Override
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
