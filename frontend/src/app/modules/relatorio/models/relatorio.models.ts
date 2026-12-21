export interface ConfiguracaoPdfDto {
  clienteId: string;
  corPrimaria: string;
  tituloRelatorio: string;
  subtituloRelatorio: string | null;
  textoRodape: string | null;
  assinatura1Label: string;
  assinatura2Label: string;
  exibirDivergencias: boolean;
  logoBase64: string | null;
}

export interface SalvarConfiguracaoPdfPayload {
  corPrimaria: string;
  tituloRelatorio: string;
  subtituloRelatorio?: string | null;
  textoRodape?: string | null;
  assinatura1Label: string;
  assinatura2Label: string;
  exibirDivergencias: boolean;
  logoBase64?: string | null;
}
