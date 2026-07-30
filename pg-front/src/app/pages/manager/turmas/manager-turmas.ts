import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatIconButton } from '@angular/material/button';
import { MatDatepicker, MatDatepickerInput, MatDatepickerToggle } from '@angular/material/datepicker';
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import { MatFormField, MatLabel, MatSuffix } from '@angular/material/form-field';
import { MatIcon } from '@angular/material/icon';
import { MatInput } from '@angular/material/input';
import { MatPaginator, PageEvent } from '@angular/material/paginator';
import { MatOption, MatSelect } from '@angular/material/select';
import { toSignal } from '@angular/core/rxjs-interop';
import { startWith } from 'rxjs';
import { Curso } from '../../../models/curso';
import { LOOKUP_PAGE_SIZE } from '../../../models/page-response';
import { Turma } from '../../../models/turma';
import { UnidadeEnsino } from '../../../models/unidade-ensino';
import { CursoService } from '../../../services/curso.service';
import { TurmaService } from '../../../services/turma.service';
import { UnidadeEnsinoService } from '../../../services/unidade-ensino.service';
import { parseIsoDate, toIsoDate } from '../../../utils/br-masks';

const TURNOS = ['MATUTINO', 'VESPERTINO', 'NOTURNO', 'INTEGRAL', 'EAD'] as const;

const DIALOG_OPTIONS = {
  width: '560px',
  panelClass: 'manager-dialog-panel',
  backdropClass: 'manager-dialog-backdrop',
};

@Component({
  selector: 'app-manager-turmas',
  imports: [MatIconButton, MatIcon, MatPaginator],
  templateUrl: './manager-turmas.html',
  styleUrl: './manager-turmas.scss',
})
export class ManagerTurmas implements OnInit {
  private readonly turmaService = inject(TurmaService);
  private readonly dialog = inject(MatDialog);

  protected readonly turmas = signal<Turma[]>([]);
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
      .open(TurmaFormDialog, { ...DIALOG_OPTIONS, data: null })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.pageIndex.set(0);
          this.carregar();
        }
      });
  }

  protected abrirEdicao(turma: Turma): void {
    this.dialog
      .open(TurmaFormDialog, { ...DIALOG_OPTIONS, data: turma })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.carregar();
        }
      });
  }

  protected excluir(turma: Turma): void {
    if (!confirm(`Excluir a turma "${turma.nome}"?`)) {
      return;
    }

    this.turmaService.excluir(turma.codigo).subscribe({
      next: () => this.carregar(),
      error: () => this.erro.set('Não foi possível excluir a turma.'),
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.turmaService.listar(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.turmas.set(page.content);
        this.totalCount.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as turmas.');
        this.carregando.set(false);
      },
    });
  }
}

@Component({
  selector: 'app-turma-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogTitle,
    MatDialogContent,
    MatFormField,
    MatLabel,
    MatInput,
    MatSelect,
    MatOption,
    MatSuffix,
    MatDatepicker,
    MatDatepickerInput,
    MatDatepickerToggle,
  ],
  template: `
    <h2 mat-dialog-title>{{ isEdit ? 'Editar turma' : 'Nova turma' }}</h2>
    <mat-dialog-content>
      <form class="manager-dialog" [formGroup]="form" (ngSubmit)="salvar()">
        <div class="manager-dialog__grid">
          <mat-form-field class="full" appearance="outline">
            <mat-label>Unidade de ensino</mat-label>
            <mat-select formControlName="codigoUnidade">
              @for (unidade of unidades(); track unidade.codigo) {
                <mat-option [value]="unidade.codigo">{{ unidade.codigo }} - {{ unidade.nome }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Curso</mat-label>
            <mat-select formControlName="codigoCurso">
              @for (curso of cursosFiltrados(); track curso.codigo) {
                <mat-option [value]="curso.codigo">{{ curso.codigo }} - {{ curso.nome }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <div class="manager-dialog__codigo-row full">
            <mat-form-field appearance="outline" class="manager-dialog__codigo-field">
              <mat-label>Código</mat-label>
              <input matInput formControlName="codigo" />
            </mat-form-field>
            @if (!isEdit) {
              <button
                class="manager-dialog__btn-generate"
                type="button"
                (click)="gerarCodigo()"
              >
                Gerar
              </button>
            }
          </div>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Nome</mat-label>
            <input matInput formControlName="nome" />
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Turno</mat-label>
            <mat-select formControlName="turno">
              @for (item of turnos; track item) {
                <mat-option [value]="item">{{ item }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Ano letivo</mat-label>
            <input matInput type="number" formControlName="anoLetivo" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Semestre</mat-label>
            <mat-select formControlName="semestre">
              <mat-option [value]="1">1</mat-option>
              <mat-option [value]="2">2</mat-option>
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Vagas</mat-label>
            <input matInput type="number" formControlName="vagas" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Início</mat-label>
            <input matInput [matDatepicker]="pickerInicio" formControlName="dataInicio" />
            <mat-datepicker-toggle matIconSuffix [for]="pickerInicio" />
            <mat-datepicker #pickerInicio />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Fim</mat-label>
            <input matInput [matDatepicker]="pickerFim" formControlName="dataFim" />
            <mat-datepicker-toggle matIconSuffix [for]="pickerFim" />
            <mat-datepicker #pickerFim />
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
  styleUrl: './manager-turmas.scss',
})
export class TurmaFormDialog implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly turmaService = inject(TurmaService);
  private readonly cursoService = inject(CursoService);
  private readonly unidadeService = inject(UnidadeEnsinoService);
  private readonly dialogRef = inject(MatDialogRef<TurmaFormDialog>);
  private readonly data = inject<Turma | null>(MAT_DIALOG_DATA);

  protected readonly turnos = TURNOS;
  protected readonly isEdit = !!this.data;
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly unidades = signal<UnidadeEnsino[]>([]);
  protected readonly cursos = signal<Curso[]>([]);

  protected readonly form = this.fb.group({
    codigoUnidade: this.fb.nonNullable.control('', Validators.required),
    codigoCurso: this.fb.nonNullable.control(
      { value: this.data?.codigoCurso ?? '', disabled: true },
      Validators.required,
    ),
    codigo: this.fb.nonNullable.control(
      { value: this.data?.codigo ?? '', disabled: this.isEdit },
      [Validators.required, Validators.maxLength(20)],
    ),
    nome: this.fb.nonNullable.control(this.data?.nome ?? '', [
      Validators.required,
      Validators.maxLength(100),
    ]),
    anoLetivo: this.fb.nonNullable.control(
      this.data?.anoLetivo ?? new Date().getFullYear(),
      [Validators.required, Validators.min(2000)],
    ),
    semestre: this.fb.nonNullable.control(this.data?.semestre ?? 1, [
      Validators.required,
      Validators.min(1),
      Validators.max(2),
    ]),
    turno: this.fb.nonNullable.control(this.data?.turno ?? 'MATUTINO', Validators.required),
    vagas: this.fb.nonNullable.control(this.data?.vagas ?? 40, [
      Validators.required,
      Validators.min(1),
    ]),
    dataInicio: this.fb.control<Date | null>(parseIsoDate(this.data?.dataInicio)),
    dataFim: this.fb.control<Date | null>(parseIsoDate(this.data?.dataFim)),
  });

  private readonly codigoUnidadeSelecionada = toSignal(
    this.form.controls.codigoUnidade.valueChanges.pipe(
      startWith(this.form.controls.codigoUnidade.value),
    ),
    { initialValue: this.form.controls.codigoUnidade.value },
  );

  protected readonly cursosFiltrados = computed(() => {
    const codigoUnidade = this.codigoUnidadeSelecionada();
    if (!codigoUnidade) {
      return [];
    }
    return this.cursos().filter((curso) => curso.codigoUnidade === codigoUnidade);
  });

  ngOnInit(): void {
    this.unidadeService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => this.unidades.set(page.content),
      error: () => this.erro.set('Não foi possível carregar as unidades de ensino.'),
    });

    this.cursoService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => {
        const cursos = page.content;
        this.cursos.set(cursos);
        if (this.data?.codigoCurso) {
          const curso = cursos.find((item) => item.codigo === this.data!.codigoCurso);
          if (curso) {
            this.form.controls.codigoUnidade.setValue(curso.codigoUnidade);
            this.form.controls.codigoCurso.enable();
          }
        }
      },
      error: () => this.erro.set('Não foi possível carregar os cursos.'),
    });

    this.form.controls.codigoUnidade.valueChanges.subscribe((codigoUnidade) => {
      const cursoControl = this.form.controls.codigoCurso;
      const codigoAtual = cursoControl.value;
      const aindaValido = this.cursos().some(
        (curso) => curso.codigoUnidade === codigoUnidade && curso.codigo === codigoAtual,
      );

      if (codigoUnidade) {
        cursoControl.enable({ emitEvent: false });
      } else {
        cursoControl.disable({ emitEvent: false });
      }

      if (!aindaValido) {
        cursoControl.setValue('');
      }
    });
  }

  protected fechar(): void {
    this.dialogRef.close(false);
  }

  protected gerarCodigo(): void {
    const { codigoCurso, anoLetivo, semestre } = this.form.getRawValue();
    const letra = String.fromCharCode(65 + Math.floor(Math.random() * 26));
    const base = codigoCurso
      ? `${codigoCurso}-${anoLetivo}-${semestre}${letra}`
      : `TUR-${anoLetivo}-${semestre}${letra}`;
    this.form.controls.codigo.setValue(base.slice(0, 20));
    this.form.controls.codigo.markAsDirty();
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.salvando.set(true);
    this.erro.set(null);

    const dataInicio = value.dataInicio ? toIsoDate(value.dataInicio) : undefined;
    const dataFim = value.dataFim ? toIsoDate(value.dataFim) : undefined;

    if (this.isEdit) {
      this.turmaService
        .atualizar(this.data!.codigo, {
          codigoCurso: value.codigoCurso,
          nome: value.nome.trim(),
          anoLetivo: value.anoLetivo,
          semestre: value.semestre,
          turno: value.turno,
          vagas: value.vagas,
          dataInicio,
          dataFim,
        })
        .subscribe({
          next: () => this.dialogRef.close(true),
          error: (err) => {
            this.erro.set(err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar a turma.');
            this.salvando.set(false);
          },
        });
      return;
    }

    this.turmaService
      .criar({
        codigoCurso: value.codigoCurso,
        codigo: value.codigo.trim(),
        nome: value.nome.trim(),
        anoLetivo: value.anoLetivo,
        semestre: value.semestre,
        turno: value.turno,
        vagas: value.vagas,
        dataInicio,
        dataFim,
      })
      .subscribe({
        next: () => this.dialogRef.close(true),
        error: (err) => {
          this.erro.set(err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar a turma.');
          this.salvando.set(false);
        },
      });
  }
}

