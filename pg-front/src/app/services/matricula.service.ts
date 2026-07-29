import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CreateMatriculaPayload,
  CreateMatriculaResponse,
  Matricula,
} from '../models/matricula';

@Injectable({ providedIn: 'root' })
export class MatriculaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/matriculas`;

  criar(payload: CreateMatriculaPayload): Observable<CreateMatriculaResponse> {
    return this.http.post<CreateMatriculaResponse>(this.baseUrl, payload);
  }

  listarPorAluno(registroAcademico: string): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(`${this.baseUrl}/aluno/${registroAcademico}`);
  }

  listarPorTurma(codigoTurma: string): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(`${this.baseUrl}/turma/${codigoTurma}`);
  }

  listar(): Observable<Matricula[]> {
    return this.http.get<Matricula[]>(this.baseUrl);
  }

  confirmar(id: number): Observable<Matricula> {
    return this.http.put<Matricula>(`${this.baseUrl}/${id}/confirmar`, {});
  }

  cancelar(id: number): Observable<Matricula> {
    return this.http.put<Matricula>(`${this.baseUrl}/${id}/cancelar`, {});
  }
}
