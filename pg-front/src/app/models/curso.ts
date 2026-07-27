export interface Curso {
  codigo: string;
  codigoUnidade: string;
  nome: string;
  descricao?: string;
  cargaHoraria: number;
  modalidade: string;
  ativo: boolean;
}

export interface CreateCursoPayload {
  codigoUnidade: string;
  codigo: string;
  nome: string;
  descricao?: string;
  cargaHoraria: number;
  modalidade: string;
}

export interface UpdateCursoPayload {
  codigoUnidade: string;
  nome: string;
  descricao?: string;
  cargaHoraria: number;
  modalidade: string;
  ativo?: boolean;
}
