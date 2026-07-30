package br.com.techne.msbackend.infrastructure.controller.contracts;

import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoRequest;
import br.com.techne.msbackend.infrastructure.controller.dto.CreateAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.GetAlunoResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.PagedResponse;
import br.com.techne.msbackend.infrastructure.controller.dto.UpdateAlunoRequest;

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

@RequestMapping("/alunos")
@Tag(name = "Alunos", description = "Operações de gerenciamento de alunos")
public interface AlunoControllerApi {

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Criar aluno", description = "Cadastra um novo aluno")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aluno criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    ResponseEntity<CreateAlunoResponse> criarAluno(@Valid @RequestBody CreateAlunoRequest request);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar alunos", description = "Lista os alunos ativos com paginação")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    ResponseEntity<PagedResponse<GetAlunoResponse>> listar(
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Quantidade de registros por página", example = "10")
            @RequestParam(defaultValue = "10") int size);

    @GetMapping(value = "/{reg_academico}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar aluno", description = "Busca um aluno pelo registro acadêmico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno encontrado"),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    ResponseEntity<GetAlunoResponse> buscarAlunoPorRegistroAcademico(
            @Parameter(description = "Registro acadêmico do aluno", example = "ABC20260716ZYN1Z")
            @PathVariable("reg_academico") String regAcademico);

    @PutMapping(value = "/{reg_academico}", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Atualizar aluno", description = "Atualiza os dados de um aluno")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluno atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    ResponseEntity<GetAlunoResponse> atualizar(
            @Parameter(description = "Registro acadêmico do aluno", example = "ABC20260716ZYN1Z")
            @PathVariable("reg_academico") String regAcademico,
            @Valid @RequestBody UpdateAlunoRequest request);

    @DeleteMapping("/{reg_academico}")
    @Operation(summary = "Excluir aluno", description = "Inativa logicamente um aluno")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aluno inativado"),
            @ApiResponse(responseCode = "404", description = "Aluno não encontrado")
    })
    ResponseEntity<Void> excluir(
            @Parameter(description = "Registro acadêmico do aluno", example = "ABC20260716ZYN1Z")
            @PathVariable("reg_academico") String regAcademico);
}
