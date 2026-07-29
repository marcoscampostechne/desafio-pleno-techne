import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { UnidadeEnsino } from '../models/unidade-ensino';

@Injectable({ providedIn: 'root' })
export class UnidadeEnsinoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/unidades-ensino`;

  listar(): Observable<UnidadeEnsino[]> {
    return this.http.get<UnidadeEnsino[]>(this.baseUrl);
  }
}
