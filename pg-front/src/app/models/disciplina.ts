export interface Disciplina {
  codigo: string;
  codigoCurso: string;
  nome: string;
  cargaHoraria: number;
  periodo?: number;
  ativo: boolean;
}

export interface CreateDisciplinaPayload {
  codigoCurso: string;
  codigo: string;
  nome: string;
  cargaHoraria: number;
  periodo?: number;
}

export interface UpdateDisciplinaPayload {
  nome: string;
  cargaHoraria: number;
  periodo?: number;
  ativo?: boolean;
}
