import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatIcon } from '@angular/material/icon';

interface ManagerMenuItem {
  label: string;
  route: string;
  icon: string;
}

@Component({
  selector: 'app-manager-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatIcon],
  templateUrl: './manager-layout.html',
  styleUrl: './manager-layout.scss',
})
export class ManagerLayout {
  protected readonly menuItems: ManagerMenuItem[] = [
    { label: 'Alunos', route: '/manager/alunos', icon: 'group' },
    { label: 'Cursos', route: '/manager/cursos', icon: 'school' },
    { label: 'Disciplinas', route: '/manager/disciplinas', icon: 'menu_book' },
    { label: 'Turmas', route: '/manager/turmas', icon: 'groups' },
    { label: 'Matrículas', route: '/manager/matriculas', icon: 'assignment' },
  ];
}
