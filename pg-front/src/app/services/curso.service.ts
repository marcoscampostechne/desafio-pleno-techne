import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CreateCursoPayload, Curso, UpdateCursoPayload } from '../models/curso';
import { PageResponse } from '../models/page-response';

@Injectable({ providedIn: 'root' })
export class CursoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/cursos`;

  listar(page = 0, size = 10): Observable<PageResponse<Curso>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Curso>>(this.baseUrl, { params });
  }

  buscar(codigo: string): Observable<Curso> {
    return this.http.get<Curso>(`${this.baseUrl}/${codigo}`);
  }

  criar(payload: CreateCursoPayload): Observable<{ codigo: string; nome: string }> {
    return this.http.post<{ codigo: string; nome: string }>(this.baseUrl, payload);
  }

  atualizar(codigo: string, payload: UpdateCursoPayload): Observable<Curso> {
    return this.http.put<Curso>(`${this.baseUrl}/${codigo}`, payload);
  }

  excluir(codigo: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codigo}`);
  }
}
