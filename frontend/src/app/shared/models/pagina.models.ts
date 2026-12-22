export interface PaginaDto<T> {
  itens: T[];
  totalElementos: number;
  page: number;
  size: number;
  totalPaginas: number;
}
