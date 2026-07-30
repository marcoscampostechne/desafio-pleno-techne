import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { PageResponse } from '../models/page-response';
import { UnidadeEnsino } from '../models/unidade-ensino';

@Injectable({ providedIn: 'root' })
export class UnidadeEnsinoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/unidades-ensino`;

  listar(page = 0, size = 10): Observable<PageResponse<UnidadeEnsino>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<UnidadeEnsino>>(this.baseUrl, { params });
  }
}
