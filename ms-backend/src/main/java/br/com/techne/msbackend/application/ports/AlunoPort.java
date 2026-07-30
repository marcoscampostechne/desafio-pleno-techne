package br.com.techne.msbackend.application.ports;

import java.util.Optional;

import br.com.techne.msbackend.application.model.PageResult;
import br.com.techne.msbackend.domain.model.Aluno;

public interface AlunoPort {

    Aluno salvar(Aluno aluno);

    Optional<Aluno> buscarPorId(Long id);

    Optional<Aluno> buscarPorRegistroAcademico(String registroAcademico);

    PageResult<Aluno> listarAtivos(int page, int size);

    boolean existePorEmail(String email);

    boolean existePorCpf(String cpf);

    boolean existePorEmailDiferenteDoRegistro(String email, String registroAcademico);

    boolean existePorCpfDiferenteDoRegistro(String cpf, String registroAcademico);
}
