package br.com.techne.msbackend.application.ports;

import java.util.List;
import java.util.Optional;

import br.com.techne.msbackend.domain.model.Aluno;

public interface AlunoPort {

    Aluno salvar(Aluno aluno);

    Optional<Aluno> buscarPorId(Long id);

    Optional<Aluno> buscarPorRegistroAcademico(String registroAcademico);

    List<Aluno> listarAtivos();

    boolean existePorEmail(String email);

    boolean existePorCpf(String cpf);

    boolean existePorEmailDiferenteDoRegistro(String email, String registroAcademico);

    boolean existePorCpfDiferenteDoRegistro(String cpf, String registroAcademico);
}
