export type TipoMovimentoContagem = 'INCREMENTO' | 'DECREMENTO' | 'AJUSTE' | 'CONFIRMACAO_ZERO';

export interface ContagemEtapaResumoDto {
  rodadaId: string;
  inventarioId: string;
  numeroContagem: number;
  fechada: boolean;
  totalItens: number;
  itensContados: number;
  itensAtribuidos: number;
}

export interface AtribuicaoDto {
  operadorRodadaId: string;
  rodadaId: string;
  usuarioId: string;
  totalItensAtribuidos: number;
}

export interface MinhaContagemDto {
  rodadaId: string;
  inventarioId: string;
  inventarioDescricao: string;
  numeroContagem: number;
  rodadaFechada: boolean;
  minhaContagemFinalizada: boolean;
  totalItens: number;
  itensContados: number;
}

export interface ItemContagemCegaDto {
  contagemId: string;
  codigo: string;
  nome: string;
  unidadeMedida: string | null;
  endereco: string | null;
  quantidade: number | null;
  status: string;
  versao: number;
  disponivel: boolean;
}

export interface RegistrarMovimentoPayload {
  eventoClienteId: string;
  contagemId: string;
  tipo: TipoMovimentoContagem;
  quantidadeDelta: number;
  observacao?: string | null;
}

export interface MovimentoContagemDto {
  contagemId: string;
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
