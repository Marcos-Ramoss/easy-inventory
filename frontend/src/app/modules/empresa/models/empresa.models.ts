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
