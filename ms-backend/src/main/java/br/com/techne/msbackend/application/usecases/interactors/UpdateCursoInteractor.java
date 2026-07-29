package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.UpdateCursoUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.ModalidadeCurso;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class UpdateCursoInteractor implements UpdateCursoUseCase {

    private final CursoPort cursoPort;
    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public UpdateCursoInteractor(final CursoPort cursoPort, final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.cursoPort = cursoPort;
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    @Transactional
    public Curso execute(final String codigo, final Curso dados) {
        final Curso existente = cursoPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Curso não encontrado para o código: " + codigo));

        final UnidadeEnsino unidade = unidadeEnsinoPort.buscarPorCodigo(dados.getCodigoUnidade())
                .orElseThrow(() -> new IllegalStateException(
                        "Unidade de ensino não encontrada para o código: " + dados.getCodigoUnidade()));
        if (!Boolean.TRUE.equals(unidade.getAtivo())) {
            throw new IllegalStateException("Unidade de ensino inativa: " + dados.getCodigoUnidade());
        }

        existente.setIdUnidadeEnsino(unidade.getId());
        existente.setCodigoUnidade(unidade.getCodigo());
        existente.setNome(dados.getNome());
        existente.setDescricao(dados.getDescricao());
        existente.setCargaHoraria(dados.getCargaHoraria());
        existente.setModalidade(ModalidadeCurso.from(dados.getModalidade()).name());
        if (dados.getAtivo() != null) {
            existente.setAtivo(dados.getAtivo());
        }
        return cursoPort.salvar(existente);
    }
}
