import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CreateMatriculaPayload,
  CreateMatriculaResponse,
  Matricula,
} from '../models/matricula';
import { PageResponse } from '../models/page-response';

@Injectable({ providedIn: 'root' })
export class MatriculaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/matriculas`;

  criar(payload: CreateMatriculaPayload): Observable<CreateMatriculaResponse> {
    return this.http.post<CreateMatriculaResponse>(this.baseUrl, payload);
  }

  listarPorAluno(
    registroAcademico: string,
    page = 0,
    size = 10,
  ): Observable<PageResponse<Matricula>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Matricula>>(`${this.baseUrl}/aluno/${registroAcademico}`, {
      params,
    });
  }

  listarPorTurma(codigoTurma: string, page = 0, size = 10): Observable<PageResponse<Matricula>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Matricula>>(`${this.baseUrl}/turma/${codigoTurma}`, {
      params,
    });
  }

  listar(page = 0, size = 10): Observable<PageResponse<Matricula>> {
    const params = new HttpParams().set('page', page).set('size', size);
    return this.http.get<PageResponse<Matricula>>(this.baseUrl, { params });
  }

  confirmar(id: number): Observable<Matricula> {
    return this.http.put<Matricula>(`${this.baseUrl}/${id}/confirmar`, {});
  }

  cancelar(id: number): Observable<Matricula> {
    return this.http.put<Matricula>(`${this.baseUrl}/${id}/cancelar`, {});
  }
}
