import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Aluno, CreateAlunoPayload, UpdateAlunoPayload } from '../models/aluno';
import { PageResponse } from '../models/page-response';

@Injectable({ providedIn: 'root' })
export class AlunoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/alunos`;

  listar(page = 0, size = 10): Observable<PageResponse<Aluno>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Aluno>>(this.baseUrl, { params });
  }

  buscar(registroAcademico: string): Observable<Aluno> {
    return this.http.get<Aluno>(`${this.baseUrl}/${registroAcademico}`);
  }

  criar(payload: CreateAlunoPayload): Observable<{ nome: string; registroAcademico: string }> {
    return this.http.post<{ nome: string; registroAcademico: string }>(this.baseUrl, payload);
  }

  atualizar(registroAcademico: string, payload: UpdateAlunoPayload): Observable<Aluno> {
    return this.http.put<Aluno>(`${this.baseUrl}/${registroAcademico}`, payload);
  }

  excluir(registroAcademico: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${registroAcademico}`);
  }
}
