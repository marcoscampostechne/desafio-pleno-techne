package br.com.techne.msbackend.infrastructure.controller.contracts;

import br.com.techne.msbackend.infrastructure.controller.dto.CreateCursoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateCursoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetCursoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateCursoRequest;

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

@RequestMapping("/cursos")
@Tag(name = "Cursos", description = "Operações de gerenciamento de cursos")
public interface CursoControllerApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Criar curso", description = "Cadastra um novo curso")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Curso criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    ResponseEntity<CreateCursoResponse> criar(@Valid @RequestBody CreateCursoRequest request);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar cursos", description = "Lista os cursos ativos com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    ResponseEntity<PagedResponse<GetCursoResponse>> listar(
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int size);

    @GetMapping(value = "/{cod_curso}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar curso", description = "Busca um curso pelo código")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Curso encontrado"),
            @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    ResponseEntity<GetCursoResponse> buscar(
            @Parameter(description = "Código do curso", example = "ADS-SP")
            @PathVariable("cod_curso") String codigo);

    @PutMapping(value = "/{cod_curso}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar curso", description = "Atualiza os dados de um curso")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Curso atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    ResponseEntity<GetCursoResponse> atualizar(
            @Parameter(description = "Código do curso", example = "ADS-SP")
            @PathVariable("cod_curso") String codigo,
            @Valid @RequestBody UpdateCursoRequest request);

    @DeleteMapping("/{cod_curso}")
    @Operation(summary = "Excluir curso", description = "Inativa logicamente um curso")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Curso inativado"),
            @ApiResponse(responseCode = "404", description = "Curso não encontrado")
    })
    ResponseEntity<Void> excluir(
            @Parameter(description = "Código do curso", example = "ADS-SP")
            @PathVariable("cod_curso") String codigo);
}
