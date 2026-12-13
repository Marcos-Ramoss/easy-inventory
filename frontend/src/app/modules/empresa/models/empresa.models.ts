export interface EmpresaDto {
  id: string;
  nome: string;
  documento: string | null;
  status: string;
}

export interface EstoqueDto {
  id: string;
  empresaId: string;
  nome: string;
  endereco: string | null;
}

export interface UsuarioEmpresaDto {
  usuarioId: string;
  nome: string;
  email: string;
  perfil: string;
}

export interface CriarUsuarioEmpresaPayload {
  nome: string;
  email: string;
  senha: string;
  perfil: 'ADMIN' | 'SUPERVISOR' | 'OPERADOR';
}
