import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Aluno, CreateAlunoPayload, UpdateAlunoPayload } from '../models/aluno';

@Injectable({ providedIn: 'root' })
export class AlunoService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/alunos`;

  listar(): Observable<Aluno[]> {
    return this.http.get<Aluno[]>(this.baseUrl);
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
