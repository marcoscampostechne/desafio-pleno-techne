import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatDatepicker, MatDatepickerInput, MatDatepickerToggle } from '@angular/material/datepicker';
import { MatFormField, MatLabel, MatSuffix } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { Router } from '@angular/router';
import { switchMap } from 'rxjs';
import { AlunoService } from '../../../services/aluno.service';
import { MatriculaService } from '../../../services/matricula.service';
import { MatriculaStateService } from '../../../services/matricula-state.service';
import {
  cpfValidator,
  formatCpf,
  formatTelefoneBr,
  onlyDigits,
  telefoneBrValidator,
  toIsoDate,
} from '../../../utils/br-masks';

type EtapaPassoAluno = 'cadastro' | 'revisao';

export interface ConferenciaMatricula {
  unidadeNome: string;
  cursoNome: string;
  turmaNome: string;
  turmaCodigo: string;
  turmaTurno: string;
  turmaPeriodo: string;
  nome: string;
  email: string;
  cpf: string;
  dataNascimento: string;
  telefone: string;
  codigoUnidade: string;
  codigoCurso: string;
  codigoTurma: string;
  payloadAluno: {
    nome: string;
    email: string;
    cpf: string;
    dataNascimento: string;
    telefone?: string;
  };
}

@Component({
  selector: 'app-passo-aluno',
  imports: [
    ReactiveFormsModule,
    MatFormField,
    MatLabel,
    MatInput,
    MatSuffix,
    MatButton,
    MatDatepicker,
    MatDatepickerInput,
    MatDatepickerToggle,
  ],
  templateUrl: './passo-aluno.html',
  styleUrl: './passo-aluno.scss',
})
export class PassoAluno implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly alunoService = inject(AlunoService);
  private readonly matriculaService = inject(MatriculaService);
  private readonly matriculaState = inject(MatriculaStateService);
  private readonly router = inject(Router);

  protected readonly selecao = this.matriculaState.estado;
  protected readonly etapa = signal<EtapaPassoAluno>('cadastro');
  protected readonly conferencia = signal<ConferenciaMatricula | null>(null);
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly maxDataNascimento = new Date();

  protected readonly form = this.fb.group({
    nome: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(150)]),
    email: this.fb.nonNullable.control('', [
      Validators.required,
      Validators.email,
      Validators.maxLength(150),
    ]),
    cpf: this.fb.nonNullable.control('', [Validators.required, cpfValidator]),
    dataNascimento: this.fb.control<Date | null>(null, Validators.required),
    telefone: this.fb.nonNullable.control('', [Validators.maxLength(15), telefoneBrValidator]),
  });

  ngOnInit(): void {
    const estado = this.selecao();
    if (!estado?.turma) {
      void this.router.navigate(['/matricula']);
    }
  }

  protected onCpfInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    const formatted = formatCpf(input.value);
    input.value = formatted;
    this.form.controls.cpf.setValue(formatted, { emitEvent: false });
  }

  protected onTelefoneInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    const formatted = formatTelefoneBr(input.value);
    input.value = formatted;
    this.form.controls.telefone.setValue(formatted, { emitEvent: false });
  }

  protected voltar(): void {
    void this.router.navigate(['/matricula/turma']);
  }

  protected voltarParaCadastro(): void {
    this.erro.set(null);
    this.etapa.set('cadastro');
  }

  protected finalizar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const estado = this.selecao();
    if (!estado?.turma) {
      void this.router.navigate(['/matricula']);
      return;
    }

    const value = this.form.getRawValue();
    const dataNascimento = value.dataNascimento;
    if (!dataNascimento) {
      return;
    }

    const telefoneDigits = onlyDigits(value.telefone);
    const turma = estado.turma;

    this.conferencia.set({
      unidadeNome: estado.unidade.nome,
      cursoNome: estado.curso.nome,
      turmaNome: turma.nome,
      turmaCodigo: turma.codigo,
      turmaTurno: turma.turno,
      turmaPeriodo: `${turma.anoLetivo}/${turma.semestre}`,
      nome: value.nome.trim(),
      email: value.email.trim(),
      cpf: value.cpf,
      dataNascimento: dataNascimento.toLocaleDateString('pt-BR'),
      telefone: value.telefone || '—',
      codigoUnidade: estado.unidade.codigo,
      codigoCurso: estado.curso.codigo,
      codigoTurma: turma.codigo,
      payloadAluno: {
        nome: value.nome.trim(),
        email: value.email.trim(),
        cpf: onlyDigits(value.cpf),
        dataNascimento: toIsoDate(dataNascimento),
        telefone: telefoneDigits || undefined,
      },
    });
    this.erro.set(null);
    this.etapa.set('revisao');
  }

  protected efetivar(): void {
    const dados = this.conferencia();
    if (!dados) {
      this.etapa.set('cadastro');
      return;
    }

    this.salvando.set(true);
    this.erro.set(null);

    this.alunoService
      .criar(dados.payloadAluno)
      .pipe(
        switchMap((alunoCriado) => {
          this.matriculaState.definirAluno({
            nome: alunoCriado.nome,
            registroAcademico: alunoCriado.registroAcademico,
          });

          return this.matriculaService.criar({
            registroAcademico: alunoCriado.registroAcademico,
            codigoUnidade: dados.codigoUnidade,
            codigoCurso: dados.codigoCurso,
            codigoTurma: dados.codigoTurma,
          });
        }),
      )
      .subscribe({
        next: () => {
          this.matriculaState.limpar();
          this.salvando.set(false);
          void this.router.navigate(['/matricula/sucesso']);
        },
        error: (err) => {
          this.erro.set(
            err?.error?.detail ??
              err?.error?.message ??
              'Não foi possível efetivar a matrícula. Verifique os dados e tente novamente.',
          );
          this.salvando.set(false);
        },
      });
  }
}
