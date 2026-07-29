import { Component, inject } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { Router } from '@angular/router';

@Component({
  selector: 'app-matricula-sucesso',
  imports: [MatButton],
  templateUrl: './matricula-sucesso.html',
  styleUrl: './matricula-sucesso.scss',
})
export class MatriculaSucesso {
  private readonly router = inject(Router);

  protected irParaInicio(): void {
    void this.router.navigate(['/']);
  }
}
