package com.easyinventory.relatorio.infrastructure.pdf;

import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;

@Component
public class GeradorRelatorioPdf {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Color CINZA_CLARO = new Color(248, 250, 252);
    private static final Color CINZA_BORDA = new Color(226, 232, 240);
    private static final Color TEXTO_ESCURO = new Color(15, 23, 42);
    private static final Color TEXTO_SUAVE = new Color(71, 85, 105);
    private static final Color VERDE = new Color(22, 163, 74);
    private static final Color VERMELHO = new Color(220, 38, 38);

    public byte[] gerar(
            Inventario inventario,
            Cliente cliente,
            List<DivergenciaItemResult> itens,
            ConfiguracaoPdfCliente config
    ) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 32, 32, 32, 32);
            PdfWriter.getInstance(document, out);
            document.open();

            Color corPrimaria = parseColor(config.getCorPrimaria());
            adicionarCabecalho(document, inventario, cliente, config, corPrimaria);
            adicionarResumo(document, itens, corPrimaria);

            if (config.isExibirDivergencias() && !itens.isEmpty()) {
                adicionarTabelaItens(document, itens, corPrimaria);
            }

            adicionarAssinaturas(document, config, corPrimaria);
            adicionarRodape(document, config);

            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Erro ao gerar relatório PDF.", ex);
        }
    }

    private void adicionarCabecalho(
            Document document,
            Inventario inventario,
            Cliente cliente,
            ConfiguracaoPdfCliente config,
            Color corPrimaria
    ) throws Exception {
        PdfPTable header = new PdfPTable(new float[]{1.2f, 3.8f});
        header.setWidthPercentage(100);
        header.setSpacingAfter(14);

        PdfPCell logoCell = new PdfPCell();
        logoCell.setBackgroundColor(corPrimaria);
        logoCell.setBorderColor(corPrimaria);
        logoCell.setPadding(12);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);

        Image logo = decodificarLogo(config.getLogoBase64());
        if (logo != null) {
            logo.scaleToFit(95, 48);
            logoCell.addElement(logo);
        } else {
            Font logoFallback = new Font(Font.HELVETICA, 12, Font.BOLD, Color.WHITE);
            Paragraph p = new Paragraph(cliente.getNome(), logoFallback);
            p.setAlignment(Element.ALIGN_CENTER);
            logoCell.addElement(p);
        }

        PdfPCell infoCell = new PdfPCell();
        infoCell.setBackgroundColor(corPrimaria);
        infoCell.setBorderColor(corPrimaria);
        infoCell.setPadding(12);
        infoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

        Font tituloFont = new Font(Font.HELVETICA, 14, Font.BOLD, Color.WHITE);
        Font subFont = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(226, 232, 240));

        infoCell.addElement(new Paragraph(config.getTituloRelatorio(), tituloFont));
        if (config.getSubtituloRelatorio() != null) {
            infoCell.addElement(new Paragraph(config.getSubtituloRelatorio(), subFont));
        }
        String meta = String.format(
                "Empresa: %s  |  Inventário: %s  |  Data: %s",
                cliente.getNome(),
                inventario.getDescricao(),
                inventario.getData().format(DATA_BR)
        );
        Paragraph pMeta = new Paragraph(meta, subFont);
        pMeta.setSpacingBefore(4);
        infoCell.addElement(pMeta);

        header.addCell(logoCell);
        header.addCell(infoCell);
        document.add(header);
    }

    private void adicionarResumo(
            Document document,
            List<DivergenciaItemResult> itens,
            Color corPrimaria
    ) throws Exception {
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

        Font secaoFont = new Font(Font.HELVETICA, 11, Font.BOLD, corPrimaria);
        Paragraph titulo = new Paragraph("Resumo Executivo", secaoFont);
        titulo.setSpacingAfter(6);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(4);
        tabela.setWidthPercentage(100);
        tabela.setSpacingAfter(14);

        adicionarCardResumo(tabela, "Total de Produtos (SKUs)", String.valueOf(itens.size()), TEXTO_ESCURO);
        adicionarCardResumo(tabela, "Produtos Validados", validadosCount + "/" + itens.size(), VERDE);
        adicionarCardResumo(tabela, "Qtd. Sistema / Validada", sistemaTotal + " / " + validadoTotal, TEXTO_ESCURO);
        adicionarCardResumo(tabela, "Acuracidade", String.format("%.1f%%", acuracidade), corPrimaria);

        adicionarCardResumo(tabela, "Faltas (unid.)", faltas > 0 ? "-" + faltas : "0", faltas > 0 ? VERMELHO : VERDE);
        adicionarCardResumo(tabela, "Sobras (unid.)", sobras > 0 ? "+" + sobras : "0", sobras > 0 ? VERMELHO : VERDE);
        int saldo = validadoTotal - sistemaTotal;
        adicionarCardResumo(tabela, "Saldo Líquido", saldo > 0 ? "+" + saldo : String.valueOf(saldo), saldo == 0 ? VERDE : VERMELHO);
        adicionarCardResumo(tabela, "Sem Divergência", String.valueOf(semDivergencia), VERDE);

        document.add(tabela);
    }

    private void adicionarCardResumo(PdfPTable tabela, String label, String valor, Color corValor) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(CINZA_CLARO);
        cell.setBorderColor(CINZA_BORDA);
        cell.setPadding(8);

        Font labelFont = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXTO_SUAVE);
        Font valFont = new Font(Font.HELVETICA, 11, Font.BOLD, corValor);

        cell.addElement(new Phrase(label + "\n", labelFont));
        cell.addElement(new Phrase(valor, valFont));
        tabela.addCell(cell);
    }

    private void adicionarTabelaItens(
            Document document,
            List<DivergenciaItemResult> itens,
            Color corPrimaria
    ) throws Exception {
        Font secaoFont = new Font(Font.HELVETICA, 11, Font.BOLD, corPrimaria);
        Paragraph titulo = new Paragraph("Detalhamento dos Itens", secaoFont);
        titulo.setSpacingAfter(6);
        document.add(titulo);

        PdfPTable tabela = new PdfPTable(new float[]{1.3f, 2.5f, 1.1f, 0.9f, 0.9f, 0.9f, 1.2f});
        tabela.setWidthPercentage(100);
        tabela.setSpacingAfter(18);

        String[] headers = {"Código", "Produto", "Endereço", "Sistema", "Validada", "Dif.", "Situação"};
        Font headerFont = new Font(Font.HELVETICA, 8.5f, Font.BOLD, Color.WHITE);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(corPrimaria);
            cell.setBorderColor(corPrimaria);
            cell.setPadding(6);
            tabela.addCell(cell);
        }

        Font cellFont = new Font(Font.HELVETICA, 8, Font.NORMAL, TEXTO_ESCURO);
        int idx = 0;
        for (DivergenciaItemResult res : itens) {
            ItemInventario item = res.getItem();
            Color fundo = (idx++ % 2 == 1) ? CINZA_CLARO : Color.WHITE;

            tabela.addCell(celulaTabela(item.getCodigo(), cellFont, fundo, Element.ALIGN_LEFT));
            tabela.addCell(celulaTabela(item.getNome(), cellFont, fundo, Element.ALIGN_LEFT));
            tabela.addCell(celulaTabela(item.getEndereco() != null ? item.getEndereco() : "—", cellFont, fundo, Element.ALIGN_CENTER));
            tabela.addCell(celulaTabela(String.valueOf(item.getQuantidadeSistema()), cellFont, fundo, Element.ALIGN_RIGHT));
            tabela.addCell(celulaTabela(item.getQuantidadeValidada() != null ? String.valueOf(item.getQuantidadeValidada()) : "—", cellFont, fundo, Element.ALIGN_RIGHT));

            Integer dif = res.getDiferenca();
            Font difFont = new Font(Font.HELVETICA, 8, Font.BOLD, dif != null && dif != 0 ? VERMELHO : VERDE);
            String difTxt = dif == null ? "—" : (dif > 0 ? "+" + dif : String.valueOf(dif));
            tabela.addCell(celulaTabela(difTxt, difFont, fundo, Element.ALIGN_RIGHT));

            String statusTxt = (item.getStatus() == StatusInventarioItem.VALIDADO && dif != null && dif != 0)
                    ? "Validado (Div.)"
                    : (item.getStatus() == StatusInventarioItem.VALIDADO ? "Validado" : item.getStatus().name());
            tabela.addCell(celulaTabela(statusTxt, cellFont, fundo, Element.ALIGN_CENTER));
        }

        document.add(tabela);
    }

    private PdfPCell celulaTabela(String texto, Font font, Color fundo, int alinhamento) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, font));
        cell.setBackgroundColor(fundo);
        cell.setBorderColor(CINZA_BORDA);
        cell.setPadding(5);
        cell.setHorizontalAlignment(alinhamento);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    private void adicionarAssinaturas(Document document, ConfiguracaoPdfCliente config, Color corPrimaria) throws Exception {
        PdfPTable assinaturas = new PdfPTable(2);
        assinaturas.setWidthPercentage(100);
        assinaturas.setSpacingBefore(18);

        Font labelFont = new Font(Font.HELVETICA, 9, Font.BOLD, TEXTO_ESCURO);
        Font linhaFont = new Font(Font.HELVETICA, 9, Font.NORMAL, corPrimaria);

        assinaturas.addCell(celulaAssinatura(config.getAssinatura1Label(), linhaFont, labelFont));
        assinaturas.addCell(celulaAssinatura(config.getAssinatura2Label(), linhaFont, labelFont));
        document.add(assinaturas);
    }

    private PdfPCell celulaAssinatura(String label, Font linhaFont, Font labelFont) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setPaddingTop(16);
        cell.setPaddingLeft(16);
        cell.setPaddingRight(16);

        Paragraph linha = new Paragraph("________________________________________", linhaFont);
        linha.setAlignment(Element.ALIGN_CENTER);
        Paragraph texto = new Paragraph(label + "\nData: ____/____/______", labelFont);
        texto.setAlignment(Element.ALIGN_CENTER);
        texto.setSpacingBefore(4);

        cell.addElement(linha);
        cell.addElement(texto);
        return cell;
    }

    private void adicionarRodape(Document document, ConfiguracaoPdfCliente config) throws Exception {
        if (config.getTextoRodape() == null || config.getTextoRodape().isBlank()) {
            return;
        }
        Font rodapeFont = new Font(Font.HELVETICA, 8, Font.ITALIC, TEXTO_SUAVE);
        Paragraph p = new Paragraph(config.getTextoRodape(), rodapeFont);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingBefore(16);
        document.add(p);
    }

    private Color parseColor(String hex) {
        try {
            return Color.decode(hex);
        } catch (Exception ex) {
            return new Color(30, 58, 138);
        }
    }

    private Image decodificarLogo(String logoBase64) {
        if (logoBase64 == null || logoBase64.isBlank()) {
            return null;
        }
        try {
            int idx = logoBase64.indexOf(',');
            String base64Puro = idx >= 0 ? logoBase64.substring(idx + 1) : logoBase64;
            byte[] bytes = Base64.getDecoder().decode(base64Puro);
            return Image.getInstance(bytes);
        } catch (Exception ex) {
            return null;
        }
    }
}
