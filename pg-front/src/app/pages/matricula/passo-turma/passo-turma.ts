import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatRadioButton, MatRadioGroup } from '@angular/material/radio';
import { Router } from '@angular/router';
import { LOOKUP_PAGE_SIZE } from '../../../models/page-response';
import { Turma } from '../../../models/turma';
import { MatriculaStateService } from '../../../services/matricula-state.service';
import { TurmaService } from '../../../services/turma.service';

@Component({
  selector: 'app-passo-turma',
  imports: [ReactiveFormsModule, MatRadioGroup, MatRadioButton, MatButton],
  templateUrl: './passo-turma.html',
  styleUrl: './passo-turma.scss',
})
export class PassoTurma implements OnInit {
  private readonly turmaService = inject(TurmaService);
  private readonly matriculaState = inject(MatriculaStateService);
  private readonly router = inject(Router);

  protected readonly selecao = this.matriculaState.estado;
  protected readonly turmas = signal<Turma[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal<string | null>(null);
  protected readonly codigoTurmaSelecionada = signal('');

  protected readonly codigoTurma = new FormControl('', {
    nonNullable: true,
    validators: [Validators.required],
  });

  protected readonly turmasDoCurso = computed(() => {
    const cursoCodigo = this.selecao()?.curso.codigo;
    if (!cursoCodigo) {
      return [];
    }

    return this.turmas().filter(
      (turma) => turma.codigoCurso === cursoCodigo && turma.vagas > 0,
    );
  });

  protected readonly podeAvancar = computed(() => !!this.codigoTurmaSelecionada());

  ngOnInit(): void {
    if (!this.selecao()) {
      void this.router.navigate(['/matricula']);
      return;
    }

    this.codigoTurma.valueChanges.subscribe((codigo) => {
      this.codigoTurmaSelecionada.set(codigo);
    });

    this.carregarTurmas();
  }

  protected avancar(): void {
    if (!this.podeAvancar()) {
      this.codigoTurma.markAsTouched();
      return;
    }

    const turma = this.turmasDoCurso().find(
      (item) => item.codigo === this.codigoTurmaSelecionada(),
    );

    if (turma) {
      this.matriculaState.definirTurma(turma);
      void this.router.navigate(['/matricula/aluno']);
    }
  }

  protected voltar(): void {
    void this.router.navigate(['/matricula']);
  }

  private carregarTurmas(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.turmaService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => {
        this.turmas.set(page.content);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as turmas disponíveis.');
        this.carregando.set(false);
      },
    });
  }
}
