import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButton } from '@angular/material/button';
import { MatFormField, MatLabel } from '@angular/material/form-field';
import { MatOption, MatSelect } from '@angular/material/select';
import { Router } from '@angular/router';
import { Curso } from '../../../models/curso';
import { LOOKUP_PAGE_SIZE } from '../../../models/page-response';
import { UnidadeEnsino } from '../../../models/unidade-ensino';
import { CursoService } from '../../../services/curso.service';
import { MatriculaStateService } from '../../../services/matricula-state.service';
import { UnidadeEnsinoService } from '../../../services/unidade-ensino.service';

@Component({
  selector: 'app-passo-unidade-curso',
  imports: [ReactiveFormsModule, MatFormField, MatLabel, MatSelect, MatOption, MatButton],
  templateUrl: './passo-unidade-curso.html',
  styleUrl: './passo-unidade-curso.scss',
})
export class PassoUnidadeCurso implements OnInit {
  private readonly unidadeEnsinoService = inject(UnidadeEnsinoService);
  private readonly cursoService = inject(CursoService);
  private readonly matriculaState = inject(MatriculaStateService);
  private readonly router = inject(Router);

  protected readonly unidades = signal<UnidadeEnsino[]>([]);
  protected readonly cursos = signal<Curso[]>([]);
  protected readonly codigoUnidadeSelecionada = signal('');
  protected readonly codigoCursoSelecionado = signal('');
  protected readonly carregandoUnidades = signal(true);
  protected readonly carregandoCursos = signal(true);
  protected readonly erroUnidades = signal<string | null>(null);
  protected readonly erroCursos = signal<string | null>(null);

  protected readonly form = new FormGroup({
    codigoUnidade: new FormControl({ value: '', disabled: true }, {
      nonNullable: true,
      validators: [Validators.required],
    }),
    codigoCurso: new FormControl({ value: '', disabled: true }, {
      nonNullable: true,
      validators: [Validators.required],
    }),
  });

  protected readonly cursosDaUnidade = computed(() => {
    const codigoUnidade = this.codigoUnidadeSelecionada();
    if (!codigoUnidade) {
      return [];
    }

    return this.cursos().filter((curso) => curso.codigoUnidade === codigoUnidade);
  });

  protected readonly podeAvancar = computed(() => {
    return !!this.codigoUnidadeSelecionada() && !!this.codigoCursoSelecionado();
  });

  ngOnInit(): void {
    this.carregarUnidades();
    this.carregarCursos();

    this.form.controls.codigoUnidade.valueChanges.subscribe((codigoUnidade) => {
      this.codigoUnidadeSelecionada.set(codigoUnidade);
      const cursoControl = this.form.controls.codigoCurso;
      cursoControl.reset('');
      this.codigoCursoSelecionado.set('');

      if (codigoUnidade) {
        cursoControl.enable();
      } else {
        cursoControl.disable();
      }
    });

    this.form.controls.codigoCurso.valueChanges.subscribe((codigoCurso) => {
      this.codigoCursoSelecionado.set(codigoCurso);
    });
  }

  protected avancar(): void {
    if (!this.podeAvancar()) {
      this.form.markAllAsTouched();
      return;
    }

    const unidade = this.unidades().find(
      (item) => item.codigo === this.codigoUnidadeSelecionada(),
    );
    const curso = this.cursos().find((item) => item.codigo === this.codigoCursoSelecionado());

    if (!unidade || !curso) {
      return;
    }

    this.matriculaState.definirUnidadeECurso(unidade, curso);
    void this.router.navigate(['/matricula/turma']);
  }

  private carregarUnidades(): void {
    this.carregandoUnidades.set(true);
    this.erroUnidades.set(null);
    this.form.controls.codigoUnidade.disable();

    this.unidadeEnsinoService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => {
        this.unidades.set(page.content);
        this.carregandoUnidades.set(false);
        this.form.controls.codigoUnidade.enable();
      },
      error: () => {
        this.erroUnidades.set('Não foi possível carregar as unidades de ensino.');
        this.carregandoUnidades.set(false);
      },
    });
  }

  private carregarCursos(): void {
    this.carregandoCursos.set(true);
    this.erroCursos.set(null);

    this.cursoService.listar(0, LOOKUP_PAGE_SIZE).subscribe({
      next: (page) => {
        this.cursos.set(page.content);
        this.carregandoCursos.set(false);
      },
      error: () => {
        this.erroCursos.set('Não foi possível carregar os cursos.');
        this.carregandoCursos.set(false);
      },
    });
  }
}
