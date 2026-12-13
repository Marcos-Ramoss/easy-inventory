export interface ItemDashboardResumoDto {
  inventarioId: string;
  inventarioDescricao: string;
  produto: string;
  etapaAtual: number | null;
  status: string;
}

export interface DashboardResumoDto {
  empresaId: string;
  inventariosAtivos: number;
  inventariosEncerrados: number;
  totalItensPrevistos: number;
  itensValidados: number;
  itensPendentes: number;
  totalFaltas: number;
  totalSobras: number;
  progressoPercentual: number;
  acuracidadePercentual: number;
  itensRecentes: ItemDashboardResumoDto[];
}
