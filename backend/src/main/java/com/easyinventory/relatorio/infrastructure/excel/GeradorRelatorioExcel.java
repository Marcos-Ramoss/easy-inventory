package com.easyinventory.relatorio.infrastructure.excel;

import com.easyinventory.inventario.api.dto.DivergenciaItemResponse;
import com.easyinventory.inventario.domain.model.Inventario;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class GeradorRelatorioExcel {

    public byte[] gerar(Inventario inventario, List<DivergenciaItemResponse> itens) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            preencherAbaResumo(workbook.createSheet("Resumo"), inventario, itens);
            preencherAbaResultado(workbook.createSheet("Resultado"), itens);
            preencherAbaHistorico(workbook.createSheet("Histórico de Contagens"), itens);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao gerar relatório Excel.", ex);
        }
    }

    private void preencherAbaResumo(Sheet sheet, Inventario inventario, List<DivergenciaItemResponse> itens) {
        int esperadoTotal = itens.stream().mapToInt(DivergenciaItemResponse::getQuantidadeOriginal).sum();
        int validadoTotal = itens.stream()
                .filter(i -> i.getQuantidadeValidada() != null)
                .mapToInt(DivergenciaItemResponse::getQuantidadeValidada)
                .sum();
        int faltas = itens.stream()
                .filter(i -> i.getDiferenca() != null && i.getDiferenca() < 0)
                .mapToInt(i -> Math.abs(i.getDiferenca()))
                .sum();
        int sobras = itens.stream()
                .filter(i -> i.getDiferenca() != null && i.getDiferenca() > 0)
                .mapToInt(DivergenciaItemResponse::getDiferenca)
                .sum();
        long validadosCount = itens.stream().filter(i -> "VALIDADO".equals(i.getStatus())).count();

        criarLinhaChaveValor(sheet, 0, "Inventário", inventario.getDescricao());
        criarLinhaChaveValor(sheet, 1, "Data de Referência", inventario.getDataReferencia().toString());
        criarLinhaChaveValor(sheet, 2, "Status", inventario.getStatus().name());
        criarLinhaChaveValor(sheet, 3, "Total de SKUs", String.valueOf(itens.size()));
        criarLinhaChaveValor(sheet, 4, "SKUs Validados", String.valueOf(validadosCount));
        criarLinhaChaveValor(sheet, 5, "Unidades Esperadas", String.valueOf(esperadoTotal));
        criarLinhaChaveValor(sheet, 6, "Unidades Validadas", String.valueOf(validadoTotal));
        criarLinhaChaveValor(sheet, 7, "Faltas (unidades)", String.valueOf(faltas));
        criarLinhaChaveValor(sheet, 8, "Sobras (unidades)", String.valueOf(sobras));
        criarLinhaChaveValor(sheet, 9, "Saldo Líquido", String.valueOf(validadoTotal - esperadoTotal));
    }

    private void preencherAbaResultado(Sheet sheet, List<DivergenciaItemResponse> itens) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Produto");
        header.createCell(1).setCellValue("Esperado");
        header.createCell(2).setCellValue("Validado");
        header.createCell(3).setCellValue("Diferença");
        header.createCell(4).setCellValue("Etapa Validação");
        header.createCell(5).setCellValue("Status");

        int rowIdx = 1;
        for (DivergenciaItemResponse item : itens) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(item.getDescricao());
            row.createCell(1).setCellValue(item.getQuantidadeOriginal());
            setIntOrBlank(row, 2, item.getQuantidadeValidada());
            setIntOrBlank(row, 3, item.getDiferenca());
            row.createCell(4).setCellValue(item.getEtapaValidacao() != null ? item.getEtapaValidacao() + "ª" : "");
            row.createCell(5).setCellValue(item.getStatus());
        }
    }

    private void preencherAbaHistorico(Sheet sheet, List<DivergenciaItemResponse> itens) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Produto");
        header.createCell(1).setCellValue("Esperado");
        header.createCell(2).setCellValue("1ª Contagem");
        header.createCell(3).setCellValue("2ª Contagem");
        header.createCell(4).setCellValue("3ª Contagem");
        header.createCell(5).setCellValue("Validado");
        header.createCell(6).setCellValue("Status");

        int rowIdx = 1;
        for (DivergenciaItemResponse item : itens) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(item.getDescricao());
            row.createCell(1).setCellValue(item.getQuantidadeOriginal());
            setIntOrBlank(row, 2, item.getContagem1());
            setIntOrBlank(row, 3, item.getContagem2());
            setIntOrBlank(row, 4, item.getContagem3());
            setIntOrBlank(row, 5, item.getQuantidadeValidada());
            row.createCell(6).setCellValue(item.getStatus());
        }
    }

    private void criarLinhaChaveValor(Sheet sheet, int idx, String chave, String valor) {
        Row row = sheet.createRow(idx);
        row.createCell(0).setCellValue(chave);
        row.createCell(1).setCellValue(valor);
    }

    private void setIntOrBlank(Row row, int col, Integer valor) {
        if (valor != null) {
            row.createCell(col).setCellValue(valor);
        }
    }
}
