import { Component, inject, OnInit, signal } from '@angular/core';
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
import { Aluno } from '../../../models/aluno';
import { AlunoService } from '../../../services/aluno.service';
import {
  cpfValidator,
  formatCpf,
  formatDateBr,
  formatTelefoneBr,
  onlyDigits,
  parseIsoDate,
  telefoneBrValidator,
  toIsoDate,
} from '../../../utils/br-masks';

const DIALOG_OPTIONS = {
  width: '520px',
  panelClass: 'manager-dialog-panel',
  backdropClass: 'manager-dialog-backdrop',
};

@Component({
  selector: 'app-manager-alunos',
  imports: [MatIconButton, MatIcon, MatPaginator],
  templateUrl: './manager-alunos.html',
  styleUrl: './manager-alunos.scss',
})
export class ManagerAlunos implements OnInit {
  private readonly alunoService = inject(AlunoService);
  private readonly dialog = inject(MatDialog);

  protected readonly alunos = signal<Aluno[]>([]);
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
      .open(AlunoFormDialog, { ...DIALOG_OPTIONS, data: null })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.pageIndex.set(0);
          this.carregar();
        }
      });
  }

  protected abrirDetalhes(aluno: Aluno): void {
    this.dialog.open(AlunoDetalhesDialog, { ...DIALOG_OPTIONS, data: aluno });
  }

  protected abrirEdicao(aluno: Aluno): void {
    this.dialog
      .open(AlunoFormDialog, { ...DIALOG_OPTIONS, data: aluno })
      .afterClosed()
      .subscribe((saved) => {
        if (saved) {
          this.carregar();
        }
      });
  }

  protected excluir(aluno: Aluno): void {
    if (!confirm(`Excluir o aluno "${aluno.nome}"?`)) {
      return;
    }

    this.alunoService.excluir(aluno.registroAcademico).subscribe({
      next: () => this.carregar(),
      error: () => this.erro.set('Não foi possível excluir o aluno.'),
    });
  }

  private carregar(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.alunoService.listar(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.alunos.set(page.content);
        this.totalCount.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar os alunos.');
        this.carregando.set(false);
      },
    });
  }
}

@Component({
  selector: 'app-aluno-detalhes-dialog',
  imports: [MatDialogTitle, MatDialogContent],
  template: `
    <h2 mat-dialog-title>Detalhes do aluno</h2>
    <mat-dialog-content>
      <div class="manager-dialog">
        <dl class="manager-dialog__details">
          <div>
            <dt>Registro acadêmico</dt>
            <dd>{{ aluno.registroAcademico }}</dd>
          </div>
          <div>
            <dt>Nome</dt>
            <dd>{{ aluno.nome }}</dd>
          </div>
          <div>
            <dt>E-mail</dt>
            <dd>{{ aluno.email }}</dd>
          </div>
          <div>
            <dt>CPF</dt>
            <dd>{{ cpfFormatado }}</dd>
          </div>
          <div>
            <dt>Data de nascimento</dt>
            <dd>{{ dataNascimentoFormatada }}</dd>
          </div>
          <div>
            <dt>Telefone</dt>
            <dd>{{ telefoneFormatado }}</dd>
          </div>
          <div>
            <dt>Status</dt>
            <dd>{{ aluno.ativo ? 'Ativo' : 'Inativo' }}</dd>
          </div>
        </dl>
        <div class="manager-dialog__actions">
          <button class="manager-dialog__btn-primary" type="button" (click)="fechar()">Fechar</button>
        </div>
      </div>
    </mat-dialog-content>
  `,
  styleUrl: './manager-alunos.scss',
})
export class AlunoDetalhesDialog {
  private readonly dialogRef = inject(MatDialogRef<AlunoDetalhesDialog>);
  protected readonly aluno = inject<Aluno>(MAT_DIALOG_DATA);

  protected readonly cpfFormatado = formatCpf(this.aluno.cpf);
  protected readonly dataNascimentoFormatada = formatDateBr(this.aluno.dataNascimento);
  protected readonly telefoneFormatado = this.aluno.telefone
    ? formatTelefoneBr(this.aluno.telefone)
    : '—';

  protected fechar(): void {
    this.dialogRef.close();
  }
}

@Component({
  selector: 'app-aluno-form-dialog',
  imports: [
    ReactiveFormsModule,
    MatDialogTitle,
    MatDialogContent,
    MatFormField,
    MatLabel,
    MatInput,
    MatSuffix,
    MatDatepicker,
    MatDatepickerInput,
    MatDatepickerToggle,
  ],
  template: `
    <h2 mat-dialog-title>{{ isEdit ? 'Editar aluno' : 'Novo aluno' }}</h2>
    <mat-dialog-content>
      <form class="manager-dialog" [formGroup]="form" (ngSubmit)="salvar()">
        <div class="manager-dialog__grid">
          <mat-form-field class="full" appearance="outline">
            <mat-label>Nome</mat-label>
            <input matInput formControlName="nome" />
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>E-mail</mat-label>
            <input matInput type="email" formControlName="email" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>CPF</mat-label>
            <input
              matInput
              formControlName="cpf"
              maxlength="14"
              inputmode="numeric"
              placeholder="000.000.000-00"
              autocomplete="off"
              (input)="onCpfInput($event)"
            />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Data de nascimento</mat-label>
            <input
              matInput
              [matDatepicker]="pickerNascimento"
              formControlName="dataNascimento"
              [max]="maxDataNascimento"
            />
            <mat-datepicker-toggle matIconSuffix [for]="pickerNascimento" />
            <mat-datepicker #pickerNascimento />
          </mat-form-field>
          <mat-form-field class="full" appearance="outline">
            <mat-label>Telefone</mat-label>
            <input
              matInput
              formControlName="telefone"
              maxlength="14"
              inputmode="tel"
              placeholder="(00)00000-0000"
              autocomplete="tel"
              (input)="onTelefoneInput($event)"
            />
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
  styleUrl: './manager-alunos.scss',
})
export class AlunoFormDialog {
  private readonly fb = inject(FormBuilder);
  private readonly alunoService = inject(AlunoService);
  private readonly dialogRef = inject(MatDialogRef<AlunoFormDialog>);
  private readonly data = inject<Aluno | null>(MAT_DIALOG_DATA);

  protected readonly isEdit = !!this.data;
  protected readonly salvando = signal(false);
  protected readonly erro = signal<string | null>(null);
  protected readonly maxDataNascimento = new Date();

  protected readonly form = this.fb.group({
    nome: this.fb.nonNullable.control(this.data?.nome ?? '', [
      Validators.required,
      Validators.maxLength(150),
    ]),
    email: this.fb.nonNullable.control(this.data?.email ?? '', [
      Validators.required,
      Validators.email,
      Validators.maxLength(150),
    ]),
    cpf: this.fb.nonNullable.control(this.data?.cpf ? formatCpf(this.data.cpf) : '', [
      Validators.required,
      cpfValidator,
    ]),
    dataNascimento: this.fb.control<Date | null>(
      parseIsoDate(this.data?.dataNascimento),
      Validators.required,
    ),
    telefone: this.fb.nonNullable.control(
      this.data?.telefone ? formatTelefoneBr(this.data.telefone) : '',
      [Validators.maxLength(15), telefoneBrValidator],
    ),
  });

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

  protected fechar(): void {
    this.dialogRef.close(false);
  }

  protected salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const dataNascimento = value.dataNascimento;
    if (!dataNascimento) {
      return;
    }

    const telefoneDigits = onlyDigits(value.telefone);
    const payload = {
      nome: value.nome.trim(),
      email: value.email.trim(),
      cpf: onlyDigits(value.cpf),
      dataNascimento: toIsoDate(dataNascimento),
      telefone: telefoneDigits || undefined,
    };

    this.salvando.set(true);
    this.erro.set(null);

    const request$ = this.isEdit
      ? this.alunoService.atualizar(this.data!.registroAcademico, payload)
      : this.alunoService.criar(payload);

    request$.subscribe({
      next: () => this.dialogRef.close(true),
      error: (err) => {
        this.erro.set(err?.error?.detail ?? err?.error?.message ?? 'Não foi possível salvar o aluno.');
        this.salvando.set(false);
      },
    });
  }
}
