import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { UnidadeEnsino } from '../models/unidade-ensino';

@Injectable({ providedIn: 'root' })
export class UnidadeEnsinoService {
  private readonly http = inject(HttpClient);

  listar(): Observable<UnidadeEnsino[]> {
    return this.http.get<UnidadeEnsino[]>('/unidades-ensino');
  }
}
