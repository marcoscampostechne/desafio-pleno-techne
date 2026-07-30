package br.com.techne.msbackend.infrastructure.controller.contracts;

import br.com.techne.msbackend.infrastructure.controller.dto.CreateMatriculaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateMatriculaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetMatriculaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/matriculas")
@Tag(name = "Matrículas", description = "Operações de gerenciamento de matrículas")
public interface MatriculaControllerApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Criar matrícula",
            description = "Solicita matrícula do aluno em uma turma. O status inicial é PENDENTE e uma vaga é reservada.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Matrícula criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou regra de negócio violada")
    })
    ResponseEntity<CreateMatriculaResponse> criar(@Valid @RequestBody CreateMatriculaRequest request);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar matrículas", description = "Lista todas as matrículas cadastradas com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    ResponseEntity<PagedResponse<GetMatriculaResponse>> listar(
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int size);

    @GetMapping(value = "/aluno/{reg_academico}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar matrículas por aluno", description = "Lista as matrículas de um aluno com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    ResponseEntity<PagedResponse<GetMatriculaResponse>> listarPorAluno(
            @Parameter(description = "Registro acadêmico do aluno", example = "2026000001")
            @PathVariable("reg_academico") String registroAcademico,
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int size);

    @GetMapping(value = "/turma/{cod_turma}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar matrículas por turma", description = "Lista as matrículas de uma turma com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Turma não encontrada")
    })
    ResponseEntity<PagedResponse<GetMatriculaResponse>> listarPorTurma(
            @Parameter(description = "Código da turma", example = "ADS-SP-2026-1A")
            @PathVariable("cod_turma") String codigoTurma,
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int size);

    @PutMapping(value = "/{id}/confirmar", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Confirmar matrícula",
            description = "Confirma uma matrícula PENDENTE (a vaga já foi reservada na criação)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrícula confirmada"),
            @ApiResponse(responseCode = "400", description = "Regra de negócio violada"),
            @ApiResponse(responseCode = "404", description = "Matrícula não encontrada")
    })
    ResponseEntity<GetMatriculaResponse> confirmar(
            @Parameter(description = "Identificador da matrícula", example = "1")
            @PathVariable("id") Long id);

    @PutMapping(value = "/{id}/cancelar", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Cancelar matrícula",
            description = "Cancela uma matrícula PENDENTE ou CONFIRMADA e libera a vaga da turma")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matrícula cancelada"),
            @ApiResponse(responseCode = "400", description = "Regra de negócio violada"),
            @ApiResponse(responseCode = "404", description = "Matrícula não encontrada")
    })
    ResponseEntity<GetMatriculaResponse> cancelar(
            @Parameter(description = "Identificador da matrícula", example = "1")
            @PathVariable("id") Long id);
}
