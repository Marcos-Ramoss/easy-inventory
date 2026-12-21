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
  status: 'ATIVO' | 'INATIVO';
}

export interface CriarUsuarioClientePayload {
  nome: string;
  cpf?: string | null;
  email: string;
  senha: string;
  perfil: 'ADMIN' | 'GERENTE' | 'OPERADOR';
}

export interface AtualizarUsuarioClientePayload {
  nome: string;
  cpf?: string | null;
  perfil: 'ADMIN' | 'GERENTE' | 'OPERADOR';
  status: 'ATIVO' | 'INATIVO';
  novaSenha?: string | null;
}
