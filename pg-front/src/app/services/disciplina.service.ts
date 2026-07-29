import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CreateDisciplinaPayload,
  Disciplina,
  UpdateDisciplinaPayload,
} from '../models/disciplina';

@Injectable({ providedIn: 'root' })
export class DisciplinaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/disciplinas`;

  listar(codigoCurso?: string): Observable<Disciplina[]> {
    let params = new HttpParams();
    if (codigoCurso) {
      params = params.set('codCurso', codigoCurso);
    }
    return this.http.get<Disciplina[]>(this.baseUrl, { params });
  }

  buscar(codigoCurso: string, codigo: string): Observable<Disciplina> {
    return this.http.get<Disciplina>(`${this.baseUrl}/${codigoCurso}/${codigo}`);
  }

  criar(payload: CreateDisciplinaPayload): Observable<{ codigo: string; nome: string }> {
    return this.http.post<{ codigo: string; nome: string }>(this.baseUrl, payload);
  }

  atualizar(
    codigoCurso: string,
    codigo: string,
    payload: UpdateDisciplinaPayload,
  ): Observable<Disciplina> {
    return this.http.put<Disciplina>(`${this.baseUrl}/${codigoCurso}/${codigo}`, payload);
  }

  excluir(codigoCurso: string, codigo: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codigoCurso}/${codigo}`);
  }
}
