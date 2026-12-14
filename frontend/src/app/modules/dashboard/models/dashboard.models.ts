export interface ItemDashboardResumoDto {
  inventarioId: string;
  inventarioDescricao: string;
  nome: string;
  endereco: string | null;
  status: string;
}

export interface DashboardResumoDto {
  clienteId: string;
  inventariosAtivos: number;
  inventariosFinalizados: number;
  totalItensPrevistos: number;
  itensValidados: number;
  itensPendentes: number;
  totalFaltas: number;
  totalSobras: number;
  progressoPercentual: number;
  acuracidadePercentual: number;
  itensRecentes: ItemDashboardResumoDto[];
}
