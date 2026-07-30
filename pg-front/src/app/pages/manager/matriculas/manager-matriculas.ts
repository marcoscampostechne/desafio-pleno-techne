import { Component, inject, OnInit, signal } from '@angular/core';
import { MatIconButton } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatIcon } from '@angular/material/icon';
import { MatPaginator, PageEvent } from '@angular/material/paginator';
import { Aluno } from '../../../models/aluno';
import { Matricula } from '../../../models/matricula';
import { AlunoService } from '../../../services/aluno.service';
import { MatriculaService } from '../../../services/matricula.service';
import { formatCpf, formatDateBr, formatTelefoneBr } from '../../../utils/br-masks';

const DIALOG_OPTIONS = {
  width: '720px',
  panelClass: 'manager-dialog-panel',
  backdropClass: 'manager-dialog-backdrop',
};

@Component({
  selector: 'app-manager-matriculas',
  imports: [MatIconButton, MatIcon, MatPaginator],
  templateUrl: './manager-matriculas.html',
  styleUrl: './manager-matriculas.scss',
})
export class ManagerMatriculas implements OnInit {
  private readonly matriculaService = inject(MatriculaService);
  private readonly dialog = inject(MatDialog);

  protected readonly matriculas = signal<Matricula[]>([]);
  protected readonly carregando = signal(true);
  protected readonly erro = signal<string | null>(null);
  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(10);
  protected readonly totalCount = signal(0);
  protected readonly pageSizeOptions = [5, 10, 25, 50];

  ngOnInit(): void {
    this.carregar();
  }

  protected onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.carregar();
  }

  protected abrirDetalhes(matricula: Matricula): void {
    this.dialog
      .open(MatriculaDetalhesDialog, { ...DIALOG_OPTIONS, data: matricula })
      .afterClosed()
      .subscribe((changed) => {
        if (changed) {
          this.carregar();
        }
      });
  }

  protected formatarData(valor: string): string {
    if (!valor) {
      return '—';
    }
    const date = new Date(valor);
    if (Number.isNaN(date.getTime())) {
      return valor;
    }
    return date.toLocaleString('pt-BR');
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.matriculaService.listar(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.matriculas.set(page.content);
        this.totalCount.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as matrículas.');
        this.carregando.set(false);
      },
    });
  }
}

@Component({
  selector: 'app-matricula-detalhes-dialog',
  imports: [MatDialogTitle, MatDialogContent],
  template: `
    <h2 mat-dialog-title>Detalhes da matrícula</h2>
    <mat-dialog-content>
      <div class="manager-dialog">
        <div class="manager-dialog__columns">
          <section class="manager-dialog__column">
            <h3 class="manager-dialog__section-title">Matrícula</h3>
            <dl class="manager-dialog__details">
              <div>
                <dt>ID</dt>
                <dd>{{ matricula.id }}</dd>
              </div>
              <div>
                <dt>Unidade</dt>
                <dd>{{ matricula.codigoUnidade }}</dd>
              </div>
              <div>
                <dt>Curso</dt>
                <dd>{{ matricula.codigoCurso }}</dd>
              </div>
              <div>
                <dt>Turma</dt>
                <dd>{{ matricula.codigoTurma }}</dd>
              </div>
              <div>
                <dt>Status</dt>
                <dd>{{ matricula.status }}</dd>
              </div>
              <div>
                <dt>Data da matrícula</dt>
                <dd>{{ dataFormatada }}</dd>
              </div>
            </dl>
          </section>

          <section class="manager-dialog__column">
            <h3 class="manager-dialog__section-title">Aluno</h3>
            @if (carregandoAluno()) {
              <p class="manager-dialog__hint">Carregando dados do aluno...</p>
            } @else if (erroAluno()) {
              <p class="manager-dialog__error">{{ erroAluno() }}</p>
            } @else if (aluno(); as dadosAluno) {
              <dl class="manager-dialog__details">
                <div>
                  <dt>Registro acadêmico</dt>
                  <dd>{{ dadosAluno.registroAcademico }}</dd>
                </div>
                <div>
                  <dt>Nome</dt>
                  <dd>{{ dadosAluno.nome }}</dd>
                </div>
                <div>
                  <dt>E-mail</dt>
                  <dd>{{ dadosAluno.email }}</dd>
                </div>
                <div>
                  <dt>CPF</dt>
                  <dd>{{ formatCpf(dadosAluno.cpf) }}</dd>
                </div>
                <div>
                  <dt>Data de nascimento</dt>
                  <dd>{{ formatDateBr(dadosAluno.dataNascimento) }}</dd>
                </div>
                <div>
                  <dt>Telefone</dt>
                  <dd>{{ dadosAluno.telefone ? formatTelefoneBr(dadosAluno.telefone) : '—' }}</dd>
                </div>
                <div>
                  <dt>Status</dt>
                  <dd>{{ dadosAluno.ativo ? 'Ativo' : 'Inativo' }}</dd>
                </div>
              </dl>
            }
          </section>
        </div>

        @if (erro()) {
          <p class="manager-dialog__error">{{ erro() }}</p>
        }

        <div class="manager-dialog__actions">
          <button class="manager-dialog__btn-cancel" type="button" (click)="voltar()" [disabled]="salvando()">
            Voltar
          </button>
          @if (podeCancelar) {
            <button
              class="manager-dialog__btn-danger"
              type="button"
              (click)="cancelar()"
              [disabled]="salvando()"
            >
              Cancelar
            </button>
          }
          @if (podeAprovar) {
            <button
              class="manager-dialog__btn-primary"
              type="button"
              (click)="aprovar()"
              [disabled]="salvando()"
            >
              Aprovar
            </button>
          }
        </div>
      </div>
    </mat-dialog-content>
  `,
  styleUrl: './manager-matriculas.scss',
})
export class MatriculaDetalhesDialog implements OnInit {
  private readonly dialogRef = inject(MatDialogRef<MatriculaDetalhesDialog>);
  private readonly matriculaService = inject(MatriculaService);
  private readonly alunoService = inject(AlunoService);
  protected readonly matricula = inject<Matricula>(MAT_DIALOG_DATA);

  protected readonly formatCpf = formatCpf;
  protected readonly formatDateBr = formatDateBr;
  protected readonly formatTelefoneBr = formatTelefoneBr;

  protected readonly aluno = signal<Aluno | null>(null);
  protected readonly carregandoAluno = signal(true);
  protected readonly erroAluno = signal<string | null>(null);
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);

  protected readonly podeAprovar = this.matricula.status === 'PENDENTE';
  protected readonly podeCancelar =
    this.matricula.status === 'PENDENTE' || this.matricula.status === 'CONFIRMADA';
  protected readonly dataFormatada = this.formatarData(this.matricula.dataMatricula);

  ngOnInit(): void {
    this.carregarAluno();
  }

  protected voltar(): void {
    this.dialogRef.close(false);
  }

  protected aprovar(): void {
    this.salvando.set(true);
    this.erro.set(null);
    this.matriculaService.confirmar(this.matricula.id).subscribe({
      next: () => this.dialogRef.close(true),
      error: (err) => {
        this.erro.set(this.mensagemErro(err, 'Não foi possível aprovar a matrícula.'));
        this.salvando.set(false);
      },
    });
  }

  protected cancelar(): void {
    this.salvando.set(true);
    this.erro.set(null);
    this.matriculaService.cancelar(this.matricula.id).subscribe({
      next: () => this.dialogRef.close(true),
      error: (err) => {
        this.erro.set(this.mensagemErro(err, 'Não foi possível cancelar a matrícula.'));
        this.salvando.set(false);
      },
    });
  }

  private carregarAluno(): void {
    this.carregandoAluno.set(true);
    this.erroAluno.set(null);
    this.alunoService.buscar(this.matricula.registroAcademico).subscribe({
      next: (aluno) => {
        this.aluno.set(aluno);
        this.carregandoAluno.set(false);
      },
      error: () => {
        this.erroAluno.set(
          `Não foi possível carregar o aluno com registro ${this.matricula.registroAcademico}.`,
        );
        this.carregandoAluno.set(false);
      },
    });
  }

  private formatarData(valor: string): string {
    if (!valor) {
      return '—';
    }
    const date = new Date(valor);
    if (Number.isNaN(date.getTime())) {
      return valor;
    }
    return date.toLocaleString('pt-BR');
  }

  private mensagemErro(err: { error?: { detail?: string; message?: string } }, fallback: string): string {
    return err?.error?.detail || err?.error?.message || fallback;
  }
}
