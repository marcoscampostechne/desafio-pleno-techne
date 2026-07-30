package br.com.techne.msbackend.infrastructure.controller.contracts;

import br.com.techne.msbackend.infrastructure.controller.dto.CreateTurmaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateTurmaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetTurmaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateTurmaRequest;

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
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/turmas")
@Tag(name = "Turmas", description = "Operações de gerenciamento de turmas")
public interface TurmaControllerApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Criar turma", description = "Cadastra uma nova turma")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Turma criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    ResponseEntity<CreateTurmaResponse> criar(@Valid @RequestBody CreateTurmaRequest request);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar turmas", description = "Lista as turmas ativas com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    ResponseEntity<PagedResponse<GetTurmaResponse>> listar(
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int size);

    @GetMapping(value = "/{cod_turma}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar turma", description = "Busca uma turma pelo código")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turma encontrada"),
            @ApiResponse(responseCode = "404", description = "Turma não encontrada")
    })
    ResponseEntity<GetTurmaResponse> buscar(
            @Parameter(description = "Código da turma", example = "ADS-SP-2026-1A")
            @PathVariable("cod_turma") String codigo);

    @PutMapping(value = "/{cod_turma}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar turma", description = "Atualiza os dados de uma turma")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Turma atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Turma não encontrada")
    })
    ResponseEntity<GetTurmaResponse> atualizar(
            @Parameter(description = "Código da turma", example = "ADS-SP-2026-1A")
            @PathVariable("cod_turma") String codigo,
            @Valid @RequestBody UpdateTurmaRequest request);

    @DeleteMapping("/{cod_turma}")
    @Operation(summary = "Excluir turma", description = "Inativa logicamente uma turma")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Turma inativada"),
            @ApiResponse(responseCode = "404", description = "Turma não encontrada")
    })
    ResponseEntity<Void> excluir(
            @Parameter(description = "Código da turma", example = "ADS-SP-2026-1A")
            @PathVariable("cod_turma") String codigo);
}
