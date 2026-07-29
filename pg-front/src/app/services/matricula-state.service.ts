import { Injectable, signal } from '@angular/core';
import { Curso } from '../models/curso';
import { UnidadeEnsino } from '../models/unidade-ensino';
import { Turma } from '../models/turma';

export interface AlunoMatriculaResumo {
  nome: string;
  registroAcademico: string;
}

export interface MatriculaSelecao {
  unidade: UnidadeEnsino;
  curso: Curso;
  turma: Turma | null;
  aluno: AlunoMatriculaResumo | null;
}

@Injectable({ providedIn: 'root' })
export class MatriculaStateService {
  private readonly selecao = signal<MatriculaSelecao | null>(null);

  readonly estado = this.selecao.asReadonly();

  definirUnidadeECurso(unidade: UnidadeEnsino, curso: Curso): void {
    this.selecao.set({
      unidade,
      curso,
      turma: null,
      aluno: null,
    });
  }

  definirTurma(turma: Turma): void {
    const atual = this.selecao();
    if (!atual) {
      return;
    }

    this.selecao.set({
      ...atual,
      turma,
      aluno: null,
    });
  }

  definirAluno(aluno: AlunoMatriculaResumo): void {
    const atual = this.selecao();
    if (!atual) {
      return;
    }

    this.selecao.set({
      ...atual,
      aluno,
    });
  }

  limpar(): void {
    this.selecao.set(null);
  }
}
