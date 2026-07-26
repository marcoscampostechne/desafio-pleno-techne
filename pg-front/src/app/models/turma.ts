export interface Turma {
  id: number;
  idCurso: number;
  codigoCurso: string;
  codigo: string;
  nome: string;
  anoLetivo: number;
  semestre: number;
  turno: string;
  vagas: number;
  dataInicio: string;
  dataFim: string;
  ativo: boolean;
}
