package com.easyinventory.importacao.infrastructure.leitor;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Component
public class LeitorPlanilhaResolver {

    private final List<LeitorPlanilhaStrategy> leitores;

    public LeitorPlanilhaResolver(List<LeitorPlanilhaStrategy> leitores) {
        this.leitores = leitores;
    }

    public boolean suporta(String nomeArquivo) {
        return leitores.stream().anyMatch(leitor -> leitor.suporta(nomeArquivo));
    }

    public List<LinhaPlanilhaLida> ler(String nomeArquivo, InputStream inputStream) {
        return leitores.stream()
                .filter(leitor -> leitor.suporta(nomeArquivo))
                .findFirst()
                .orElseThrow(() -> new PlanilhaInvalidaException(
                        "Formato inválido. Envie um arquivo .xlsx, .xls ou .csv."
                ))
                .ler(inputStream);
    }

    public String calcularSha256(byte[] conteudo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(conteudo));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", ex);
        }
    }
}
