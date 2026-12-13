export type PerfilUsuario = 'ADMIN' | 'SUPERVISOR' | 'OPERADOR';

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface UsuarioResumo {
  id: string;
  nome: string;
  email: string;
  perfil: PerfilUsuario;
}

export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEmMs: number;
  usuario: UsuarioResumo;
}
