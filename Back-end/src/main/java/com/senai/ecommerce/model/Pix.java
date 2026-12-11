package com.senai.ecommerce.model;
import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;

import java.math.BigDecimal;
import java.util.UUID;

public class Pix implements ProcessadorPagamento {
    public enum TipoChave {
        CPF, EMAIL, TELEFONE, ALEATORIA
    }

    private TipoChave tipoDaChave;
    private String chave;
    private String comprovante;

    public Pix(TipoChave tipoDaChave, String chave) {
        setTipoDaChave(tipoDaChave);
        setChave(chave);
    }

    @Override
    public boolean processar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do PIX deve ser maior que zero.");
        }
        validarCoerencia(this.tipoDaChave, this.chave);
        this.comprovante = "PIX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                + " | Chave (" + this.tipoDaChave + "): " + this.chave;
        return true;
    }

    @Override
    public String getComprovante() {
        return comprovante;
    }

    @Override
    public String getDescricao() {
        return "PIX [" + tipoDaChave + ": " + chave + "]";
    }

    public TipoChave getTipoDaChave() {
        return tipoDaChave;
    }

    public void setTipoDaChave(TipoChave tipoDaChave) {
        if (tipoDaChave == null) {
            throw new IllegalArgumentException("O tipo da chave PIX não pode ser nulo.");
        }
        this.tipoDaChave = tipoDaChave;
        if (this.chave != null) {
            validarCoerencia(this.tipoDaChave, this.chave);
        }
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        if (chave == null || chave.isBlank()) {
            throw new IllegalArgumentException("A chave PIX é obrigatória.");
        }
        String limpa = chave.trim();
        if (this.tipoDaChave != null) {
            validarCoerencia(this.tipoDaChave, limpa);
        }
        this.chave = limpa;
    }

    private void validarCoerencia(TipoChave tipo, String valorChave) {
        boolean valida = switch (tipo) {
            case EMAIL -> valorChave.contains("@") && valorChave.indexOf('@') > 0 && valorChave.indexOf('@') < valorChave.length() - 1;
            case CPF -> valorChave.replaceAll("\\D", "").length() == 11;
            case TELEFONE -> valorChave.replaceAll("\\D", "").length() >= 10 && valorChave.replaceAll("\\D", "").length() <= 13;
            case ALEATORIA -> valorChave.length() >= 8;
        };
        if (!valida) {
            throw new IllegalArgumentException("Chave '" + valorChave + "' incompatível com o tipo " + tipo + ".");
        }
    }
}