export interface InventarioDto {
  id: string;
  clienteId: string;
  descricao: string;
  data: string;
  status: string;
  totalItens: number;
  criadoEm: string;
  liberadoEm: string | null;
  finalizadoEm: string | null;
}

export interface InventarioItemDto {
  id: string;
  codigo: string;
  sku: string | null;
  nome: string;
  quantidadeSistema: number;
  unidadeMedida: string | null;
  endereco: string | null;
  linha: number;
  quantidadeValidada: number | null;
  rodadaValidacao: number | null;
  status: string;
}

export interface InventarioDetalheDto {
  resumo: InventarioDto;
  itens: InventarioItemDto[];
}

export interface CriarInventarioPayload {
  clienteId: string;
  descricao?: string;
  data: string;
}

export interface LinhaImportacaoPreviewDto {
  linha: number;
  codigo: string;
  sku: string;
  nome: string;
  quantidadeSistema: number | null;
  unidadeMedida: string;
  endereco: string;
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
  inventarioId: string;
  totalItensImportados: number;
  hashArquivo: string;
  importadoEm: string;
}

export interface DivergenciaItemDto {
  itemId: string;
  codigo: string;
  nome: string;
  unidadeMedida: string | null;
  endereco: string | null;
  quantidadeSistema: number;
  contagem1: number | null;
  operador1: string | null;
  contagem2: number | null;
  operador2: string | null;
  contagem3: number | null;
  operador3: string | null;
  quantidadeValidada: number | null;
  diferenca: number | null;
  rodadaValidacao: number | null;
  status: string;
}

export interface DivergenciasPaginadasDto {
  itens: DivergenciaItemDto[];
  totalElementos: number;
  totalProdutos: number;
  totalSemDivergencia: number;
  totalComDivergencia: number;
  operadores: string[];
  page: number;
  size: number;
  totalPaginas: number;
}

export interface FiltroDivergenciasParams {
  busca?: string;
  operador?: string | null;
  somenteDivergencias?: boolean;
  page?: number;
  size?: number;
}

export interface HistoricoMovimentoItemDto {
  id: string;
  numeroContagem: number;
  operadorNome: string;
  tipoMovimento: string;
  quantidadeAnterior: number | null;
  quantidadeInformada: number;
  quantidadeNova: number;
  origem: string | null;
  criadoEm: string;
}

export interface ResolverExcecaoPayload {
  quantidadeValidada: number;
  justificativa: string;
}
