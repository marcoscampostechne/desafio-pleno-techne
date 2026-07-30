import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CreateTurmaPayload, Turma, UpdateTurmaPayload } from '../models/turma';
import { PageResponse } from '../models/page-response';

@Injectable({ providedIn: 'root' })
export class TurmaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/turmas`;

  listar(page = 0, size = 10): Observable<PageResponse<Turma>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Turma>>(this.baseUrl, { params });
  }

  buscar(codigo: string): Observable<Turma> {
    return this.http.get<Turma>(`${this.baseUrl}/${codigo}`);
  }

  criar(payload: CreateTurmaPayload): Observable<{ codigo: string; nome: string }> {
    return this.http.post<{ codigo: string; nome: string }>(this.baseUrl, payload);
  }

  atualizar(codigo: string, payload: UpdateTurmaPayload): Observable<Turma> {
    return this.http.put<Turma>(`${this.baseUrl}/${codigo}`, payload);
  }

  excluir(codigo: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codigo}`);
  }
}
