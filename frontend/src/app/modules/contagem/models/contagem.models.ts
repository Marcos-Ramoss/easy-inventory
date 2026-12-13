export type TipoMovimentoContagem = 'INCREMENTO' | 'DECREMENTO' | 'AJUSTE' | 'CONFIRMACAO_ZERO';
export type OrigemMovimentoContagem = 'CAMERA' | 'MANUAL' | 'COLETOR';

export interface ContagemEtapaResumoDto {
  contagemId: string;
  inventarioId: string;
  numeroEtapa: number;
  status: string;
  totalItens: number;
  itensContados: number;
  itensAtribuidos: number;
}

export interface AtribuirContagemPayload {
  usuarioId: string;
  localId?: string | null;
}

export interface AtribuicaoDto {
  id: string;
  contagemId: string;
  usuarioId: string;
  localId: string | null;
  status: string;
  totalItensAtribuidos: number;
}

export interface MinhaContagemDto {
  contagemId: string;
  atribuicaoId: string;
  inventarioId: string;
  inventarioDescricao: string;
  numeroEtapa: number;
  statusContagem: string;
  totalItens: number;
  itensContados: number;
}

export interface ItemContagemCegaDto {
  contagemItemId: string;
  codigoBarras: string;
  produto: string;
  local: string;
  quantidadeContada: number | null;
  status: string;
  versao: number;
}

export interface RegistrarMovimentoPayload {
  eventoClienteId: string;
  contagemItemId: string;
  tipo: TipoMovimentoContagem;
  quantidadeDelta: number;
  origem: OrigemMovimentoContagem;
  motivo?: string | null;
}

export interface MovimentoContagemDto {
  movimentoId: string;
  contagemItemId: string;
  eventoClienteId: string;
  quantidadeAnterior: number | null;
  quantidadeNova: number;
  statusItem: string;
  idempotenteRepetido: boolean;
}

export interface FinalizarContagemDto {
  contagemId: string;
  etapaFinalizada: number;
  itensValidados: number;
  itensEnviadosRecontagem: number;
  itensAnaliseSupervisor: number;
  proximaEtapaCriada: number | null;
}
