package com.easyinventory.importacao.infrastructure.leitor;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class LeitorPlanilhaCsv implements LeitorPlanilhaStrategy {

    private static final String EXTENSAO_CSV = ".csv";

    private final ValidadorLinhaPlanilha validadorLinhaPlanilha;

    public LeitorPlanilhaCsv(ValidadorLinhaPlanilha validadorLinhaPlanilha) {
        this.validadorLinhaPlanilha = validadorLinhaPlanilha;
    }

    @Override
    public boolean suporta(String nomeArquivo) {
        return nomeArquivo != null && nomeArquivo.toLowerCase(Locale.ROOT).endsWith(EXTENSAO_CSV);
    }

    @Override
    public List<LinhaPlanilhaLida> ler(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new PlanilhaInvalidaException("Cabeçalho do CSV não encontrado.");
            }
            String separador = headerLine.contains(";") ? ";" : ",";
            List<String> cabecalhos = separarColunas(headerLine, separador);
            Map<String, Integer> colunas = validadorLinhaPlanilha.mapearCabecalhos(cabecalhos);
            validadorLinhaPlanilha.validarColunasObrigatorias(colunas);

            return lerLinhasDados(reader, separador, colunas);
        } catch (IOException ex) {
            throw new PlanilhaInvalidaException("Não foi possível ler o arquivo CSV.");
        }
    }

    private List<LinhaPlanilhaLida> lerLinhasDados(
            BufferedReader reader,
            String separador,
            Map<String, Integer> colunas
    ) throws IOException {
        List<LinhaPlanilhaLida> linhas = new ArrayList<>();
        Set<String> chavesVistas = new HashSet<>();
        String line;
        int numeroLinha = 1;

        while ((line = reader.readLine()) != null) {
            numeroLinha++;
            if (line.isBlank()) continue;

            List<String> valores = separarColunas(line, separador);
            linhas.add(validadorLinhaPlanilha.construirLinha(
                    numeroLinha,
                    obterValor(valores, colunas.get(ValidadorLinhaPlanilha.COL_CODIGO)),
                    obterValor(valores, colunas.get(ValidadorLinhaPlanilha.COL_SKU)),
                    obterValor(valores, colunas.get(ValidadorLinhaPlanilha.COL_NOME)),
                    obterValor(valores, colunas.get(ValidadorLinhaPlanilha.COL_QUANTIDADE)),
                    obterValor(valores, colunas.get(ValidadorLinhaPlanilha.COL_UNIDADE)),
                    obterValor(valores, colunas.get(ValidadorLinhaPlanilha.COL_ENDERECO)),
                    chavesVistas
            ));
        }
        return linhas;
    }

    private List<String> separarColunas(String linha, String separador) {
        String limpa = linha.replace("\uFEFF", "");
        return Arrays.stream(limpa.split(separador, -1))
                .map(String::trim)
                .toList();
    }

    private String obterValor(List<String> valores, Integer index) {
        if (index == null || index < 0 || index >= valores.size()) return "";
        return valores.get(index);
    }
}
