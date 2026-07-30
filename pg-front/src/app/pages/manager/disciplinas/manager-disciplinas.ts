import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconButton } from '@angular/material/button';
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatFormField, MatLabel } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInput } from '@angular/material/input';
import { MatPaginator, PageEvent } from '@angular/material/paginator';
import { MatOption, MatSelect } from '@angular/material/select';
import { Curso } from '../../../models/curso';
import { Disciplina } from '../../../models/disciplina';
import { LOOKUP_PAGE_SIZE } from '../../../models/page-response';
import { CursoService } from '../../../services/curso.service';
import { DisciplinaService } from '../../../services/disciplina.service';

const DIALOG_OPTIONS = {
  width: '520px',
  panelClass: 'manager-dialog-panel',
  backdropClass: 'manager-dialog-backdrop',
};

@Component({
  selector: 'app-manager-disciplinas',
  imports: [MatIconButton, MatIcon, MatPaginator],
  templateUrl: './manager-disciplinas.html',
  styleUrl: './manager-disciplinas.scss',
})
export class ManagerDisciplinas implements OnInit {
  private readonly disciplinaService = inject(DisciplinaService);
  private readonly dialog = inject(MatDialog);

  protected readonly disciplinas = signal<Disciplina[]>([]);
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

  protected abrirCadastro(): void {
    this.dialog
      .open(DisciplinaFormDialog, { ...DIALOG_OPTIONS, data: null })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.pageIndex.set(0);
          this.carregar();
        }
      });
  }

  protected abrirEdicao(disciplina: Disciplina): void {
    this.dialog
      .open(DisciplinaFormDialog, { ...DIALOG_OPTIONS, data: disciplina })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.carregar();
        }
      });
  }

  protected excluir(disciplina: Disciplina): void {
    if (!confirm(`Excluir a disciplina "${disciplina.nome}"?`)) {
      return;
    }

    this.disciplinaService.excluir(disciplina.codigoCurso, disciplina.codigo).subscribe({
      next: () => this.carregar(),
      error: () => this.erro.set('Não foi possível excluir a disciplina.'),
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.disciplinaService.listar(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.disciplinas.set(page.content);
        this.totalCount.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as disciplinas.');
        this.carregando.set(false);
      },
    });
  }
}

@Component({
  selector: 'app-disciplina-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogTitle,
    MatDialogContent,
    MatFormField,
    MatLabel,
    MatInput,
    MatSelect,
    MatOption,
  ],
  template: `
    <h2 mat-dialog-title>{{ isEdit ? 'Editar disciplina' : 'Nova disciplina' }}</h2>
    <mat-dialog-content>
      <form class="manager-dialog" [formGroup]="form" (ngSubmit)="salvar()">
        <div class="manager-dialog__grid">
          <mat-form-field class="full" appearance="outline">
            <mat-label>Curso</mat-label>
            <mat-select formControlName="codigoCurso">
              @for (curso of cursos(); track curso.codigo) {
                <mat-option [value]="curso.codigo">{{ curso.codigo }} - {{ curso.nome }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Código</mat-label>
            <input matInput formControlName="codigo" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Período</mat-label>
            <input matInput type="number" formControlName="periodo" />
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Nome</mat-label>
            <input matInput formControlName="nome" />
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Carga horária</mat-label>
            <input matInput type="number" formControlName="cargaHoraria" />
          </mat-form-field>
        </div>
        @if (erro()) {
          <p class="manager-dialog__error">{{ erro() }}</p>
        }
        <div class="manager-dialog__actions">
          <button class="manager-dialog__btn-cancel" type="button" (click)="fechar()">Cancelar</button>
          <button
            class="manager-dialog__btn-primary"
            type="submit"
            [disabled]="form.invalid || salvando()"
          >
            Salvar
          </button>
        </div>
      </form>
    </mat-dialog-content>
  `,
  styleUrl: './manager-disciplinas.scss',
})
export class DisciplinaFormDialog implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly disciplinaService = inject(DisciplinaService);
  private readonly cursoService = inject(CursoService);
  private readonly dialogRef = inject(MatDialogRef<DisciplinaFormDialog>);
  private readonly data = inject<Disciplina | null>(MAT_DIALOG_DATA);

  protected readonly isEdit = !!this.data;
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly cursos = signal<Curso[]>([]);

  protected readonly form = this.fb.nonNullable.group({
    codigoCurso: [
      { value: this.data?.codigoCurso ?? '', disabled: this.isEdit },
      Validators.required,
    ],
    codigo: [
      { value: this.data?.codigo ?? '', disabled: this.isEdit },
      [Validators.required, Validators.maxLength(20)],
    ],
    nome: [this.data?.nome ?? '', [Validators.required, Validators.maxLength(150)]],
    cargaHoraria: [this.data?.cargaHoraria ?? 0, [Validators.required, Validators.min(1)]],
    periodo: [this.data?.periodo ?? null as number | null],
  });

  ngOnInit(): void {
    this.cursoService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => this.cursos.set(page.content),
      error: () => this.erro.set('Não foi possível carregar os cursos.'),
    });
  }

  protected fechar(): void {
    this.dialogRef.close(false);
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.salvando.set(true);
    this.erro.set(null);

    if (this.isEdit) {
      this.disciplinaService
        .atualizar(this.data!.codigoCurso, this.data!.codigo, {
          nome: value.nome.trim(),
          cargaHoraria: value.cargaHoraria,
          periodo: value.periodo ?? undefined,
        })
        .subscribe({
          next: () => this.dialogRef.close(true),
          error: (err) => {
            this.erro.set(
              err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar a disciplina.',
            );
            this.salvando.set(false);
          },
        });
      return;
    }

    this.disciplinaService
      .criar({
        codigoCurso: value.codigoCurso,
        codigo: value.codigo.trim(),
        nome: value.nome.trim(),
        cargaHoraria: value.cargaHoraria,
        periodo: value.periodo ?? undefined,
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (err) => {
          this.erro.set(
            err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar a disciplina.',
          );
          this.salvando.set(false);
        },
      });
  }
}
