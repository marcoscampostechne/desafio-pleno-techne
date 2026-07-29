import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { ManagerAlunos } from './pages/manager/alunos/manager-alunos';
import { ManagerCursos } from './pages/manager/cursos/manager-cursos';
import { ManagerDisciplinas } from './pages/manager/disciplinas/manager-disciplinas';
import { ManagerLayout } from './pages/manager/manager-layout/manager-layout';
import { ManagerMatriculas } from './pages/manager/matriculas/manager-matriculas';
import { ManagerTurmas } from './pages/manager/turmas/manager-turmas';
import { PassoAluno } from './pages/matricula/passo-aluno/passo-aluno';
import { PassoTurma } from './pages/matricula/passo-turma/passo-turma';
import { PassoUnidadeCurso } from './pages/matricula/passo-unidade-curso/passo-unidade-curso';
import { MatriculaSucesso } from './pages/matricula/matricula-sucesso/matricula-sucesso';

export const routes: Routes = [
  {
    path: '',
    component: Home,
  },
  {
    path: 'matricula',
    component: PassoUnidadeCurso,
  },
  {
    path: 'matricula/turma',
    component: PassoTurma,
  },
  {
    path: 'matricula/aluno',
    component: PassoAluno,
  },
  {
    path: 'matricula/sucesso',
    component: MatriculaSucesso,
  },
  {
    path: 'manager',
    component: ManagerLayout,
    children: [
      { path: '', redirectTo: 'alunos', pathMatch: 'full' },
      { path: 'alunos', component: ManagerAlunos },
      { path: 'cursos', component: ManagerCursos },
      { path: 'disciplinas', component: ManagerDisciplinas },
      { path: 'turmas', component: ManagerTurmas },
      { path: 'matriculas', component: ManagerMatriculas },
    ],
  },
];
