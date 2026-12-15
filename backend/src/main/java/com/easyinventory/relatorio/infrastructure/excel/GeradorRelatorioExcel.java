package com.easyinventory.relatorio.infrastructure.excel;

import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class GeradorRelatorioExcel {

    public byte[] gerar(Inventario inventario, List<DivergenciaItemResult> itens) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            preencherAbaResumo(workbook.createSheet("Resumo"), inventario, itens);
            preencherAbaResultado(workbook.createSheet("Resultado"), itens);
            preencherAbaHistorico(workbook.createSheet("Histórico de Rodadas"), itens);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao gerar relatório Excel.", ex);
        }
    }

    private void preencherAbaResumo(Sheet sheet, Inventario inventario, List<DivergenciaItemResult> itens) {
        int sistemaTotal = itens.stream().mapToInt(r -> r.getItem().getQuantidadeSistema()).sum();
        int validadoTotal = itens.stream()
                .filter(r -> r.getItem().getQuantidadeValidada() != null)
                .mapToInt(r -> r.getItem().getQuantidadeValidada())
                .sum();
        int faltas = itens.stream()
                .filter(r -> r.getDiferenca() != null && r.getDiferenca() < 0)
                .mapToInt(r -> Math.abs(r.getDiferenca()))
                .sum();
        int sobras = itens.stream()
                .filter(r -> r.getDiferenca() != null && r.getDiferenca() > 0)
                .mapToInt(DivergenciaItemResult::getDiferenca)
                .sum();
        long validadosCount = itens.stream()
                .filter(r -> r.getItem().getStatus() == StatusInventarioItem.VALIDADO)
                .count();

        criarLinhaChaveValor(sheet, 0, "Inventário", inventario.getDescricao());
        criarLinhaChaveValor(sheet, 1, "Data", inventario.getData().toString());
        criarLinhaChaveValor(sheet, 2, "Status", inventario.getStatus().name());
        criarLinhaChaveValor(sheet, 3, "Total de SKUs", String.valueOf(itens.size()));
        criarLinhaChaveValor(sheet, 4, "SKUs Validados", String.valueOf(validadosCount));
        criarLinhaChaveValor(sheet, 5, "Quantidade Sistema", String.valueOf(sistemaTotal));
        criarLinhaChaveValor(sheet, 6, "Quantidade Validada", String.valueOf(validadoTotal));
        criarLinhaChaveValor(sheet, 7, "Faltas (unidades)", String.valueOf(faltas));
        criarLinhaChaveValor(sheet, 8, "Sobras (unidades)", String.valueOf(sobras));
        criarLinhaChaveValor(sheet, 9, "Saldo Líquido", String.valueOf(validadoTotal - sistemaTotal));
    }

    private void preencherAbaResultado(Sheet sheet, List<DivergenciaItemResult> itens) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Código");
        header.createCell(1).setCellValue("Nome");
        header.createCell(2).setCellValue("Endereço");
        header.createCell(3).setCellValue("Qtd. Sistema");
        header.createCell(4).setCellValue("Qtd. Validada");
        header.createCell(5).setCellValue("Divergência");
        header.createCell(6).setCellValue("Rodada Validação");
        header.createCell(7).setCellValue("Status");

        int rowIdx = 1;
        for (DivergenciaItemResult res : itens) {
            ItemInventario item = res.getItem();
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(item.getCodigo());
            row.createCell(1).setCellValue(item.getNome());
            row.createCell(2).setCellValue(item.getEndereco() != null ? item.getEndereco() : "");
            row.createCell(3).setCellValue(item.getQuantidadeSistema());
            setIntOrBlank(row, 4, item.getQuantidadeValidada());
            setIntOrBlank(row, 5, res.getDiferenca());
            row.createCell(6).setCellValue(item.getRodadaValidacao() != null ? item.getRodadaValidacao() + "ª" : "");
            row.createCell(7).setCellValue(item.getStatus().name());
        }
    }

    private void preencherAbaHistorico(Sheet sheet, List<DivergenciaItemResult> itens) {
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Código");
        header.createCell(1).setCellValue("Nome");
        header.createCell(2).setCellValue("Qtd. Sistema");
        header.createCell(3).setCellValue("1ª Rodada");
        header.createCell(4).setCellValue("2ª Rodada");
        header.createCell(5).setCellValue("3ª Rodada");
        header.createCell(6).setCellValue("Validado");
        header.createCell(7).setCellValue("Status");

        int rowIdx = 1;
        for (DivergenciaItemResult res : itens) {
            ItemInventario item = res.getItem();
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(item.getCodigo());
            row.createCell(1).setCellValue(item.getNome());
            row.createCell(2).setCellValue(item.getQuantidadeSistema());
            setIntOrBlank(row, 3, res.getRodada1());
            setIntOrBlank(row, 4, res.getRodada2());
            setIntOrBlank(row, 5, res.getRodada3());
            setIntOrBlank(row, 6, item.getQuantidadeValidada());
            row.createCell(7).setCellValue(item.getStatus().name());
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
