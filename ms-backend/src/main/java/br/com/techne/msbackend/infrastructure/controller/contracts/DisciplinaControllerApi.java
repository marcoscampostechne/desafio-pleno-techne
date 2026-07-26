package br.com.techne.msbackend.infrastructure.controller.contracts;

import java.util.List;

import br.com.techne.msbackend.infrastructure.controller.dto.CreateDisciplinaRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateDisciplinaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetDisciplinaResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateDisciplinaRequest;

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

@RequestMapping("/disciplinas")
@Tag(name = "Disciplinas", description = "Operações de gerenciamento de disciplinas")
public interface DisciplinaControllerApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Criar disciplina", description = "Cadastra uma nova disciplina")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Disciplina criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    ResponseEntity<CreateDisciplinaResponse> criar(@Valid @RequestBody CreateDisciplinaRequest request);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar disciplinas", description = "Lista disciplinas ativas, com filtro opcional por curso")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Curso informado não encontrado")
    })
    ResponseEntity<List<GetDisciplinaResponse>> listar(
            @Parameter(description = "Código do curso para filtrar", example = "ADS-SP")
            @RequestParam(value = "codCurso", required = false) String codigoCurso);

    @GetMapping(value = "/{cod_curso}/{cod_disciplina}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar disciplina", description = "Busca disciplina pelo código do curso e da disciplina")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disciplina encontrada"),
            @ApiResponse(responseCode = "404", description = "Disciplina não encontrada")
    })
    ResponseEntity<GetDisciplinaResponse> buscar(
            @Parameter(description = "Código do curso", example = "ADS-SP")
            @PathVariable("cod_curso") String codigoCurso,
            @Parameter(description = "Código da disciplina", example = "ALG-01")
            @PathVariable("cod_disciplina") String codigoDisciplina);

    @PutMapping(value = "/{cod_curso}/{cod_disciplina}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar disciplina", description = "Atualiza os dados de uma disciplina")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Disciplina atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Disciplina não encontrada")
    })
    ResponseEntity<GetDisciplinaResponse> atualizar(
            @PathVariable("cod_curso") String codigoCurso,
            @PathVariable("cod_disciplina") String codigoDisciplina,
            @Valid @RequestBody UpdateDisciplinaRequest request);

    @DeleteMapping("/{cod_curso}/{cod_disciplina}")
    @Operation(summary = "Excluir disciplina", description = "Inativa logicamente uma disciplina")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Disciplina inativada"),
            @ApiResponse(responseCode = "404", description = "Disciplina não encontrada")
    })
    ResponseEntity<Void> excluir(
            @PathVariable("cod_curso") String codigoCurso,
            @PathVariable("cod_disciplina") String codigoDisciplina);
}
