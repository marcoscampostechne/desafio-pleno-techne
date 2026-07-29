export interface Matricula {
  id: number;
  registroAcademico: string;
  codigoUnidade: string;
  codigoCurso: string;
  codigoTurma: string;
  status: string;
  dataMatricula: string;
}

export interface CreateMatriculaPayload {
  registroAcademico: string;
  codigoUnidade: string;
  codigoCurso: string;
  codigoTurma: string;
}

export interface CreateMatriculaResponse {
  id: number;
  registroAcademico: string;
  codigoTurma: string;
  status: string;
}
