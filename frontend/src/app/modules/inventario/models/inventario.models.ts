export interface InventarioDto {
  id: string;
  empresaId: string;
  estoqueId: string;
  descricao: string;
  dataReferencia: string;
  status: string;
  totalItens: number;
  criadoEm: string;
  publicadoEm: string | null;
}

export interface InventarioItemDto {
  id: string;
  produtoId: string;
  localId: string | null;
  descricaoSnapshot: string;
  quantidadeOriginal: number;
  quantidadeValidada: number | null;
  etapaAtual: number | null;
  etapaValidacao: number | null;
  status: string;
}

export interface InventarioDetalheDto {
  resumo: InventarioDto;
  itens: InventarioItemDto[];
}

export interface CriarInventarioPayload {
  empresaId: string;
  estoqueId: string;
  descricao: string;
  dataReferencia: string;
}

export interface LinhaImportacaoPreviewDto {
  numeroLinha: number;
  codigoBarras: string;
  sku: string;
  produto: string;
  quantidadeEsperada: number | null;
  local: string;
  valida: boolean;
  erro: string | null;
}

export interface ImportacaoPreviewDto {
  inventarioId: string;
  nomeArquivo: string;
  hashArquivo: string;
  totalLinhas: number;
  linhasValidas: number;
  linhasComErro: number;
  linhas: LinhaImportacaoPreviewDto[];
}

export interface ImportacaoConfirmacaoDto {
  importacaoId: string;
  inventarioId: string;
  totalItensImportados: number;
  hashArquivo: string;
  criadoEm: string;
}

export interface DivergenciaItemDto {
  itemId: string;
  descricao: string;
  quantidadeOriginal: number;
  contagem1: number | null;
  contagem2: number | null;
  contagem3: number | null;
  quantidadeValidada: number | null;
  diferenca: number | null;
  etapaAtual: number | null;
  etapaValidacao: number | null;
  status: string;
}

export interface ResolverExcecaoPayload {
  quantidadeValidada: number;
  justificativa: string;
}
