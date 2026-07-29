package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.ports.UnidadeEnsinoPort;
import br.com.techne.msbackend.application.usecases.CreateCursoUseCase;
import br.com.techne.msbackend.domain.model.Curso;
import br.com.techne.msbackend.domain.model.ModalidadeCurso;
import br.com.techne.msbackend.domain.model.UnidadeEnsino;

@Component
public class CreateCursoInteractor implements CreateCursoUseCase {

    private final CursoPort cursoPort;
    private final UnidadeEnsinoPort unidadeEnsinoPort;

    public CreateCursoInteractor(final CursoPort cursoPort, final UnidadeEnsinoPort unidadeEnsinoPort) {
        this.cursoPort = cursoPort;
        this.unidadeEnsinoPort = unidadeEnsinoPort;
    }

    @Override
    @Transactional
    public Curso execute(final Curso curso) {
        if (cursoPort.existePorCodigo(curso.getCodigo())) {
            throw new IllegalStateException("Já existe curso com o código: " + curso.getCodigo());
        }

        final UnidadeEnsino unidade = resolverUnidadeAtiva(curso.getCodigoUnidade());
        curso.setIdUnidadeEnsino(unidade.getId());
        curso.setModalidade(ModalidadeCurso.from(curso.getModalidade()).name());
        curso.setAtivo(Boolean.TRUE);
        return cursoPort.salvar(curso);
    }

    private UnidadeEnsino resolverUnidadeAtiva(final String codigoUnidade) {
        final UnidadeEnsino unidade = unidadeEnsinoPort.buscarPorCodigo(codigoUnidade)
                .orElseThrow(() -> new IllegalStateException(
                        "Unidade de ensino não encontrada para o código: " + codigoUnidade));
        if (!Boolean.TRUE.equals(unidade.getAtivo())) {
            throw new IllegalStateException(
                    "Unidade de ensino inativa: " + codigoUnidade);
        }
        return unidade;
    }
}
