import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { PassoTurma } from './pages/matricula/passo-turma/passo-turma';
import { PassoUnidadeCurso } from './pages/matricula/passo-unidade-curso/passo-unidade-curso';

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
];
