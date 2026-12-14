export interface ClienteDto {
  id: string;
  nome: string;
  cnpj: string | null;
  status: string;
}

export interface CriarClientePayload {
  nome: string;
  cnpj?: string | null;
}

export interface AtualizarClientePayload {
  nome: string;
  cnpj?: string | null;
  status: 'ATIVO' | 'INATIVO';
}

export interface UsuarioClienteDto {
  usuarioId: string;
  nome: string;
  cpf: string | null;
  email: string;
  perfil: string;
}

export interface CriarUsuarioClientePayload {
  nome: string;
  cpf?: string | null;
  email: string;
  senha: string;
  perfil: 'ADMIN' | 'SUPERVISOR' | 'OPERADOR';
}
