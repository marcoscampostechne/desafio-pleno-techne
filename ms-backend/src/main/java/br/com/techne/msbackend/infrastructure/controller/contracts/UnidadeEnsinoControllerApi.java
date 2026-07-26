package br.com.techne.msbackend.infrastructure.controller.contracts;

import java.util.List;

import br.com.techne.msbackend.infrastructure.controller.dto.CreateUnidadeEnsinoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateUnidadeEnsinoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetUnidadeEnsinoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateUnidadeEnsinoRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/unidades-ensino")
@Tag(name = "Unidades de Ensino", description = "Operações de gerenciamento de unidades de ensino")
public interface UnidadeEnsinoControllerApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Criar unidade de ensino", description = "Cadastra uma nova unidade de ensino")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unidade de ensino criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    ResponseEntity<CreateUnidadeEnsinoResponse> criar(@Valid @RequestBody CreateUnidadeEnsinoRequest request);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar unidades de ensino", description = "Lista as unidades de ensino ativas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    ResponseEntity<List<GetUnidadeEnsinoResponse>> listar();

    @GetMapping(value = "/{cod_unidade}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar unidade de ensino", description = "Busca uma unidade de ensino pelo código")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unidade de ensino encontrada"),
            @ApiResponse(responseCode = "404", description = "Unidade de ensino não encontrada")
    })
    ResponseEntity<GetUnidadeEnsinoResponse> buscar(
            @Parameter(description = "Código da unidade de ensino", example = "UE-SP-01")
            @PathVariable("cod_unidade") String codigo);

    @PutMapping(value = "/{cod_unidade}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar unidade de ensino", description = "Atualiza os dados de uma unidade de ensino")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unidade de ensino atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Unidade de ensino não encontrada")
    })
    ResponseEntity<GetUnidadeEnsinoResponse> atualizar(
            @Parameter(description = "Código da unidade de ensino", example = "UE-SP-01")
            @PathVariable("cod_unidade") String codigo,
            @Valid @RequestBody UpdateUnidadeEnsinoRequest request);

    @DeleteMapping("/{cod_unidade}")
    @Operation(summary = "Excluir unidade de ensino", description = "Inativa logicamente uma unidade de ensino")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Unidade de ensino inativada"),
            @ApiResponse(responseCode = "404", description = "Unidade de ensino não encontrada")
    })
    ResponseEntity<Void> excluir(
            @Parameter(description = "Código da unidade de ensino", example = "UE-SP-01")
            @PathVariable("cod_unidade") String codigo);
}
