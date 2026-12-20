package com.easyinventory.relatorio.infrastructure.excel;

import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class GeradorRelatorioExcel {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] gerar(Inventario inventario, List<DivergenciaItemResult> itens) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            EstilosExcel estilos = new EstilosExcel(workbook);
            preencherAbaResumo(workbook.createSheet("Resumo"), estilos, inventario, itens);
            preencherAbaResultado(workbook.createSheet("Resultado"), estilos, itens);
            preencherAbaHistorico(workbook.createSheet("Histórico de Rodadas"), estilos, itens);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao gerar relatório Excel.", ex);
        }
    }

    private void preencherAbaResumo(
            Sheet sheet,
            EstilosExcel estilos,
            Inventario inventario,
            List<DivergenciaItemResult> itens
    ) {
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
        long semDivergencia = itens.stream()
                .filter(r -> r.getDiferenca() != null && r.getDiferenca() == 0)
                .count();
        double acuracidade = itens.isEmpty() ? 100.0 : (semDivergencia * 100.0) / itens.size();

        Row titulo = sheet.createRow(0);
        titulo.setHeightInPoints(28);
        Cell celTitulo = titulo.createCell(0);
        celTitulo.setCellValue("EASY INVENTORY — RELATÓRIO DE INVENTÁRIO");
        celTitulo.setCellStyle(estilos.titulo);
        titulo.createCell(1).setCellStyle(estilos.titulo);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

        criarLinhaTexto(sheet, 2, "Inventário", inventario.getDescricao(), estilos);
        criarLinhaTexto(sheet, 3, "Data", inventario.getData().format(DATA_BR), estilos);
        criarLinhaTexto(sheet, 4, "Situação", formatarStatusInventario(inventario.getStatus()), estilos);

        Row secao = sheet.createRow(6);
        secao.setHeightInPoints(22);
        Cell celSecao = secao.createCell(0);
        celSecao.setCellValue("Indicadores Consolidados");
        celSecao.setCellStyle(estilos.cabecalho);
        Cell celValHeader = secao.createCell(1);
        celValHeader.setCellValue("Valor");
        celValHeader.setCellStyle(estilos.cabecalho);

        criarLinhaNumero(sheet, 7, "Total de Produtos (SKUs)", itens.size(), estilos, estilos.numero);
        criarLinhaNumero(sheet, 8, "Produtos Validados", (int) validadosCount, estilos, estilos.numero);
        criarLinhaNumero(sheet, 9, "Quantidade Esperada (Sistema)", sistemaTotal, estilos, estilos.numero);
        criarLinhaNumero(sheet, 10, "Quantidade Contada (Validada)", validadoTotal, estilos, estilos.numero);
        criarLinhaNumero(sheet, 11, "Faltas (unidades)", faltas, estilos, faltas > 0 ? estilos.numeroVermelho : estilos.numeroVerde);
        criarLinhaNumero(sheet, 12, "Sobras (unidades)", sobras, estilos, sobras > 0 ? estilos.numeroVermelho : estilos.numeroVerde);

        int saldoLiquido = validadoTotal - sistemaTotal;
        CellStyle estiloSaldo = saldoLiquido == 0 ? estilos.numeroVerde : estilos.numeroVermelho;
        criarLinhaNumero(sheet, 13, "Saldo Líquido", saldoLiquido, estilos, estiloSaldo);
        criarLinhaTexto(sheet, 14, "Acuracidade (%)", String.format("%.1f%%", acuracidade), estilos);

        sheet.setColumnWidth(0, 34 * 256);
        sheet.setColumnWidth(1, 28 * 256);
    }

    private void preencherAbaResultado(Sheet sheet, EstilosExcel estilos, List<DivergenciaItemResult> itens) {
        String[] colunas = {
                "Código", "Produto", "Endereço", "Estoque Sistema",
                "Qtd. Validada", "Divergência", "Rodada Validação", "Situação"
        };
        criarCabecalhoTabela(sheet, estilos, colunas);

        int rowIdx = 1;
        for (DivergenciaItemResult res : itens) {
            ItemInventario item = res.getItem();
            boolean par = rowIdx % 2 == 0;
            Row row = sheet.createRow(rowIdx++);
            row.setHeightInPoints(20);

            criarCelulaTexto(row, 0, item.getCodigo(), estilos.texto(par));
            criarCelulaTexto(row, 1, item.getNome(), estilos.texto(par));
            criarCelulaTexto(row, 2, item.getEndereco() != null ? item.getEndereco() : "—", estilos.textoCentro(par));
            criarCelulaNumero(row, 3, item.getQuantidadeSistema(), estilos.numeroTabela(par));
            criarCelulaNumero(row, 4, item.getQuantidadeValidada(), estilos.numeroTabela(par));
            criarCelulaNumero(row, 5, res.getDiferenca(), estiloDiferenca(res.getDiferenca(), estilos));
            criarCelulaTexto(
                    row, 6,
                    item.getRodadaValidacao() != null ? item.getRodadaValidacao() + "ª Rodada" : "—",
                    estilos.textoCentro(par)
            );
            criarCelulaTexto(row, 7, formatarStatusItem(item.getStatus(), res.getDiferenca()), estiloStatus(item.getStatus(), res.getDiferenca(), estilos));
        }

        finalizarTabela(sheet, colunas.length, Math.max(1, itens.size()));
    }

    private void preencherAbaHistorico(Sheet sheet, EstilosExcel estilos, List<DivergenciaItemResult> itens) {
        String[] colunas = {
                "Código", "Produto", "Estoque Sistema",
                "1ª Rodada", "Operador 1ª",
                "2ª Rodada", "Operador 2ª",
                "3ª Rodada", "Operador 3ª",
                "Qtd. Validada", "Situação"
        };
        criarCabecalhoTabela(sheet, estilos, colunas);

        int rowIdx = 1;
        for (DivergenciaItemResult res : itens) {
            ItemInventario item = res.getItem();
            boolean par = rowIdx % 2 == 0;
            Row row = sheet.createRow(rowIdx++);
            row.setHeightInPoints(20);

            criarCelulaTexto(row, 0, item.getCodigo(), estilos.texto(par));
            criarCelulaTexto(row, 1, item.getNome(), estilos.texto(par));
            criarCelulaNumero(row, 2, item.getQuantidadeSistema(), estilos.numeroTabela(par));
            criarCelulaNumero(row, 3, res.getRodada1(), estiloContagem(res.getRodada1(), item.getQuantidadeSistema(), estilos, par));
            criarCelulaTexto(row, 4, textoOuTraco(res.getOperador1()), estilos.texto(par));
            criarCelulaNumero(row, 5, res.getRodada2(), estiloContagem(res.getRodada2(), item.getQuantidadeSistema(), estilos, par));
            criarCelulaTexto(row, 6, textoOuTraco(res.getOperador2()), estilos.texto(par));
            criarCelulaNumero(row, 7, res.getRodada3(), estiloContagem(res.getRodada3(), item.getQuantidadeSistema(), estilos, par));
            criarCelulaTexto(row, 8, textoOuTraco(res.getOperador3()), estilos.texto(par));
            criarCelulaNumero(row, 9, item.getQuantidadeValidada(), estilos.numeroTabela(par));
            criarCelulaTexto(row, 10, formatarStatusItem(item.getStatus(), res.getDiferenca()), estiloStatus(item.getStatus(), res.getDiferenca(), estilos));
        }

        finalizarTabela(sheet, colunas.length, Math.max(1, itens.size()));
    }

    private void criarCabecalhoTabela(Sheet sheet, EstilosExcel estilos, String[] colunas) {
        Row header = sheet.createRow(0);
        header.setHeightInPoints(24);
        for (int i = 0; i < colunas.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(colunas[i]);
            cell.setCellStyle(estilos.cabecalho);
        }
    }

    private void finalizarTabela(Sheet sheet, int totalColunas, int ultimaLinha) {
        sheet.createFreezePane(0, 1);
        sheet.setAutoFilter(new CellRangeAddress(0, ultimaLinha, 0, totalColunas - 1));
        for (int i = 0; i < totalColunas; i++) {
            sheet.autoSizeColumn(i);
            int larguraAtual = sheet.getColumnWidth(i);
            sheet.setColumnWidth(i, Math.min(larguraAtual + 1024, 42 * 256));
        }
    }

    private void criarLinhaTexto(Sheet sheet, int idx, String chave, String valor, EstilosExcel estilos) {
        Row row = sheet.createRow(idx);
        row.setHeightInPoints(20);
        Cell c0 = row.createCell(0);
        c0.setCellValue(chave);
        c0.setCellStyle(estilos.chaveResumo);
        Cell c1 = row.createCell(1);
        c1.setCellValue(valor);
        c1.setCellStyle(estilos.valorResumoTexto);
    }

    private void criarLinhaNumero(Sheet sheet, int idx, String chave, int valor, EstilosExcel estilos, CellStyle estiloValor) {
        Row row = sheet.createRow(idx);
        row.setHeightInPoints(20);
        Cell c0 = row.createCell(0);
        c0.setCellValue(chave);
        c0.setCellStyle(estilos.chaveResumo);
        Cell c1 = row.createCell(1);
        c1.setCellValue(valor);
        c1.setCellStyle(estiloValor);
    }

    private void criarCelulaTexto(Row row, int col, String valor, CellStyle estilo) {
        Cell cell = row.createCell(col);
        cell.setCellValue(valor);
        cell.setCellStyle(estilo);
    }

    private void criarCelulaNumero(Row row, int col, Integer valor, CellStyle estilo) {
        Cell cell = row.createCell(col);
        if (valor != null) {
            cell.setCellValue(valor);
        } else {
            cell.setCellValue("—");
        }
        cell.setCellStyle(estilo);
    }

    private CellStyle estiloDiferenca(Integer diferenca, EstilosExcel estilos) {
        if (diferenca == null) {
            return estilos.textoCentro(false);
        }
        return diferenca == 0 ? estilos.numeroVerde : estilos.numeroVermelho;
    }

    private CellStyle estiloContagem(Integer contagem, int sistema, EstilosExcel estilos, boolean par) {
        if (contagem == null) {
            return estilos.textoCentro(par);
        }
        return contagem == sistema ? estilos.numeroVerde : estilos.numeroVermelho;
    }

    private CellStyle estiloStatus(StatusInventarioItem status, Integer diferenca, EstilosExcel estilos) {
        if (status == StatusInventarioItem.VALIDADO) {
            if (diferenca != null && diferenca != 0) {
                return estilos.textoVermelhoCentro;
            }
            return estilos.textoVerdeCentro;
        }
        return estilos.textoCentro(false);
    }

    private String formatarStatusInventario(StatusInventario status) {
        return switch (status) {
            case ABERTO -> "Aberto";
            case EM_CONTAGEM -> "Em Contagem";
            case FINALIZADO -> "Finalizado";
            case CANCELADO -> "Cancelado";
        };
    }

    private String formatarStatusItem(StatusInventarioItem status, Integer diferenca) {
        if (status == StatusInventarioItem.VALIDADO && diferenca != null && diferenca != 0) {
            return "Validado (Com divergência)";
        }
        return switch (status) {
            case PENDENTE -> "Pendente";
            case EM_CONTAGEM -> "Em Contagem";
            case RECONTAGEM -> "Recontagem";
            case ANALISE_SUPERVISOR -> "Análise";
            case VALIDADO -> "Validado";
        };
    }

    private String textoOuTraco(String valor) {
        return (valor == null || valor.isBlank()) ? "—" : valor;
    }

    private static final class EstilosExcel {
        final XSSFCellStyle titulo;
        final XSSFCellStyle cabecalho;
        final XSSFCellStyle chaveResumo;
        final XSSFCellStyle valorResumoTexto;
        final XSSFCellStyle textoNormal;
        final XSSFCellStyle textoZebra;
        final XSSFCellStyle textoCentroNormal;
        final XSSFCellStyle textoCentroZebra;
        final XSSFCellStyle numero;
        final XSSFCellStyle numeroZebra;
        final XSSFCellStyle numeroVerde;
        final XSSFCellStyle numeroVermelho;
        final XSSFCellStyle textoVerdeCentro;
        final XSSFCellStyle textoVermelhoCentro;

        EstilosExcel(XSSFWorkbook wb) {
            XSSFColor azulEscuro = new XSSFColor(new Color(15, 23, 42), null);
            XSSFColor azulPrimario = new XSSFColor(new Color(30, 58, 138), null);
            XSSFColor zebra = new XSSFColor(new Color(248, 250, 252), null);
            XSSFColor cinzaLabel = new XSSFColor(new Color(241, 245, 249), null);

            Font fonteBrancaBold = wb.createFont();
            fonteBrancaBold.setBold(true);
            fonteBrancaBold.setColor(IndexedColors.WHITE.getIndex());
            fonteBrancaBold.setFontHeightInPoints((short) 11);

            Font fonteTitulo = wb.createFont();
            fonteTitulo.setBold(true);
            fonteTitulo.setColor(IndexedColors.WHITE.getIndex());
            fonteTitulo.setFontHeightInPoints((short) 13);

            Font fonteBold = wb.createFont();
            fonteBold.setBold(true);

            Font fonteVerde = wb.createFont();
            fonteVerde.setBold(true);
            fonteVerde.setColor(IndexedColors.GREEN.getIndex());

            Font fonteVermelha = wb.createFont();
            fonteVermelha.setBold(true);
            fonteVermelha.setColor(IndexedColors.RED.getIndex());

            titulo = base(wb, false);
            titulo.setFillForegroundColor(azulEscuro);
            titulo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            titulo.setFont(fonteTitulo);
            titulo.setAlignment(HorizontalAlignment.LEFT);

            cabecalho = base(wb, true);
            cabecalho.setFillForegroundColor(azulPrimario);
            cabecalho.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            cabecalho.setFont(fonteBrancaBold);
            cabecalho.setAlignment(HorizontalAlignment.LEFT);

            chaveResumo = base(wb, true);
            chaveResumo.setFillForegroundColor(cinzaLabel);
            chaveResumo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            chaveResumo.setFont(fonteBold);

            valorResumoTexto = base(wb, true);
            valorResumoTexto.setAlignment(HorizontalAlignment.RIGHT);

            textoNormal = base(wb, true);
            textoZebra = base(wb, true);
            textoZebra.setFillForegroundColor(zebra);
            textoZebra.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            textoCentroNormal = base(wb, true);
            textoCentroNormal.setAlignment(HorizontalAlignment.CENTER);
            textoCentroZebra = base(wb, true);
            textoCentroZebra.setAlignment(HorizontalAlignment.CENTER);
            textoCentroZebra.setFillForegroundColor(zebra);
            textoCentroZebra.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            numero = base(wb, true);
            numero.setAlignment(HorizontalAlignment.RIGHT);
            numeroZebra = base(wb, true);
            numeroZebra.setAlignment(HorizontalAlignment.RIGHT);
            numeroZebra.setFillForegroundColor(zebra);
            numeroZebra.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            numeroVerde = base(wb, true);
            numeroVerde.setAlignment(HorizontalAlignment.RIGHT);
            numeroVerde.setFont(fonteVerde);

            numeroVermelho = base(wb, true);
            numeroVermelho.setAlignment(HorizontalAlignment.RIGHT);
            numeroVermelho.setFont(fonteVermelha);

            textoVerdeCentro = base(wb, true);
            textoVerdeCentro.setAlignment(HorizontalAlignment.CENTER);
            textoVerdeCentro.setFont(fonteVerde);

            textoVermelhoCentro = base(wb, true);
            textoVermelhoCentro.setAlignment(HorizontalAlignment.CENTER);
            textoVermelhoCentro.setFont(fonteVermelha);
        }

        CellStyle texto(boolean par) {
            return par ? textoZebra : textoNormal;
        }

        CellStyle textoCentro(boolean par) {
            return par ? textoCentroZebra : textoCentroNormal;
        }

        CellStyle numeroTabela(boolean par) {
            return par ? numeroZebra : numero;
        }

        private static XSSFCellStyle base(XSSFWorkbook wb, boolean borda) {
            XSSFCellStyle style = wb.createCellStyle();
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            if (borda) {
                style.setBorderTop(BorderStyle.THIN);
                style.setBorderBottom(BorderStyle.THIN);
                style.setBorderLeft(BorderStyle.THIN);
                style.setBorderRight(BorderStyle.THIN);
                style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
                style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
                style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
                style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            }
            return style;
        }
    }
}
