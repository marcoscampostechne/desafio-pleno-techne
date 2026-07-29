package br.com.techne.msbackend.application.usecases.interactors;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.techne.msbackend.application.ports.CursoPort;
import br.com.techne.msbackend.application.usecases.DeleteCursoUseCase;
import br.com.techne.msbackend.domain.model.Curso;

@Component
public class DeleteCursoInteractor implements DeleteCursoUseCase {

    private final CursoPort cursoPort;

    public DeleteCursoInteractor(final CursoPort cursoPort) {
        this.cursoPort = cursoPort;
    }

    @Override
    @Transactional
    public void execute(final String codigo) {
        final Curso existente = cursoPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Curso não encontrado para o código: " + codigo));
        existente.setAtivo(Boolean.FALSE);
        cursoPort.salvar(existente);
    }
}
