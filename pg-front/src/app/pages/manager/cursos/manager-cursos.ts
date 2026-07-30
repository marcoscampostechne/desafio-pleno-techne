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
import { LOOKUP_PAGE_SIZE } from '../../../models/page-response';
import { UnidadeEnsino } from '../../../models/unidade-ensino';
import { CursoService } from '../../../services/curso.service';
import { UnidadeEnsinoService } from '../../../services/unidade-ensino.service';

const MODALIDADES = ['PRESENCIAL', 'HIBRIDO', 'EAD'] as const;

const DIALOG_OPTIONS = {
  width: '560px',
  panelClass: 'manager-dialog-panel',
  backdropClass: 'manager-dialog-backdrop',
};

@Component({
  selector: 'app-manager-cursos',
  imports: [MatIconButton, MatIcon, MatPaginator],
  templateUrl: './manager-cursos.html',
  styleUrl: './manager-cursos.scss',
})
export class ManagerCursos implements OnInit {
  private readonly cursoService = inject(CursoService);
  private readonly dialog = inject(MatDialog);

  protected readonly cursos = signal<Curso[]>([]);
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
      .open(CursoFormDialog, { ...DIALOG_OPTIONS, data: null })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.pageIndex.set(0);
          this.carregar();
        }
      });
  }

  protected abrirEdicao(curso: Curso): void {
    this.dialog
      .open(CursoFormDialog, { ...DIALOG_OPTIONS, data: curso })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.carregar();
        }
      });
  }

  protected excluir(curso: Curso): void {
    if (!confirm(`Excluir o curso "${curso.nome}"?`)) {
      return;
    }

    this.cursoService.excluir(curso.codigo).subscribe({
      next: () => this.carregar(),
      error: () => this.erro.set('Não foi possível excluir o curso.'),
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.cursoService.listar(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.cursos.set(page.content);
        this.totalCount.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar os cursos.');
        this.carregando.set(false);
      },
    });
  }
}

@Component({
  selector: 'app-curso-form-dialog',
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
    <h2 mat-dialog-title>{{ isEdit ? 'Editar curso' : 'Novo curso' }}</h2>
    <mat-dialog-content>
      <form class="manager-dialog" [formGroup]="form" (ngSubmit)="salvar()">
        <div class="manager-dialog__grid">
          <mat-form-field appearance="outline">
            <mat-label>Código</mat-label>
            <input matInput formControlName="codigo" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Unidade</mat-label>
            <mat-select formControlName="codigoUnidade">
              @for (unidade of unidades(); track unidade.codigo) {
                <mat-option [value]="unidade.codigo">{{ unidade.codigo }} - {{ unidade.nome }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Nome</mat-label>
            <input matInput formControlName="nome" />
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Descrição</mat-label>
            <textarea matInput rows="2" formControlName="descricao"></textarea>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Carga horária</mat-label>
            <input matInput type="number" formControlName="cargaHoraria" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Modalidade</mat-label>
            <mat-select formControlName="modalidade">
              @for (item of modalidades; track item) {
                <mat-option [value]="item">{{ item }}</mat-option>
              }
            </mat-select>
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
  styleUrl: './manager-cursos.scss',
})
export class CursoFormDialog implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly cursoService = inject(CursoService);
  private readonly unidadeService = inject(UnidadeEnsinoService);
  private readonly dialogRef = inject(MatDialogRef<CursoFormDialog>);
  private readonly data = inject<Curso | null>(MAT_DIALOG_DATA);

  protected readonly modalidades = MODALIDADES;
  protected readonly isEdit = !!this.data;
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly unidades = signal<UnidadeEnsino[]>([]);

  protected readonly form = this.fb.nonNullable.group({
    codigo: [
      { value: this.data?.codigo ?? '', disabled: this.isEdit },
      [Validators.required, Validators.maxLength(20)],
    ],
    codigoUnidade: [this.data?.codigoUnidade ?? '', Validators.required],
    nome: [this.data?.nome ?? '', [Validators.required, Validators.maxLength(150)]],
    descricao: [this.data?.descricao ?? ''],
    cargaHoraria: [this.data?.cargaHoraria ?? 0, [Validators.required, Validators.min(1)]],
    modalidade: [this.data?.modalidade ?? 'PRESENCIAL', Validators.required],
  });

  ngOnInit(): void {
    this.unidadeService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => this.unidades.set(page.content),
      error: () => this.erro.set('Não foi possível carregar as unidades de ensino.'),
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
      this.cursoService
        .atualizar(this.data!.codigo, {
          codigoUnidade: value.codigoUnidade,
          nome: value.nome.trim(),
          descricao: value.descricao.trim() || undefined,
          cargaHoraria: value.cargaHoraria,
          modalidade: value.modalidade,
        })
        .subscribe({
          next: () => this.dialogRef.close(true),
          error: (err) => {
            this.erro.set(err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar o curso.');
            this.salvando.set(false);
          },
        });
      return;
    }

    this.cursoService
      .criar({
        codigo: value.codigo.trim(),
        codigoUnidade: value.codigoUnidade,
        nome: value.nome.trim(),
        descricao: value.descricao.trim() || undefined,
        cargaHoraria: value.cargaHoraria,
        modalidade: value.modalidade,
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (err) => {
          this.erro.set(err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar o curso.');
          this.salvando.set(false);
        },
      });
  }
}
