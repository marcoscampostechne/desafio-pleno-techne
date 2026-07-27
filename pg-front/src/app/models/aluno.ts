export interface Aluno {
  registroAcademico: string;
  nome: string;
  email: string;
  cpf: string;
  dataNascimento: string;
  telefone?: string;
  ativo: boolean;
}

export interface CreateAlunoPayload {
  nome: string;
  email: string;
  cpf: string;
  dataNascimento: string;
  telefone?: string;
}

export interface UpdateAlunoPayload {
  nome: string;
  email: string;
  cpf: string;
  dataNascimento: string;
  telefone?: string;
  ativo?: boolean;
}
