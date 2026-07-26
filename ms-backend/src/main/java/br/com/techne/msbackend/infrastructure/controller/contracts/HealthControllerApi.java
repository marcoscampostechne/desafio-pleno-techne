package br.com.techne.msbackend.infrastructure.controller.contracts;

import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api")
@Tag(name = "Health", description = "Verificação de disponibilidade da API")
public interface HealthControllerApi {

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Retorna o status da aplicação")
    Map<String, String> health();
}
