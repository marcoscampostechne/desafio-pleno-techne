export interface Turma {
  codigo: string;
  codigoCurso: string;
  nome: string;
  anoLetivo: number;
  semestre: number;
  turno: string;
  vagas: number;
  dataInicio?: string;
  dataFim?: string;
  ativo: boolean;
}

export interface CreateTurmaPayload {
  codigoCurso: string;
  codigo: string;
  nome: string;
  anoLetivo: number;
  semestre: number;
  turno: string;
  vagas: number;
  dataInicio?: string;
  dataFim?: string;
}

export interface UpdateTurmaPayload {
  codigoCurso: string;
  nome: string;
  anoLetivo: number;
  semestre: number;
  turno: string;
  vagas: number;
  dataInicio?: string;
  dataFim?: string;
  ativo?: boolean;
}
