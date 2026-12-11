package com.senai.ecommerce.model;

import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CartaoCredito implements ProcessadorPagamento {
    private String numeroMascarado;
    private String bandeira;
    private int quantidadeDeParcelas;
    private String comprovante;

    public CartaoCredito(String numeroMascarado, String bandeira, int quantidadeDeParcelas) {
        setNumeroMascarado(numeroMascarado);
        setBandeira(bandeira);
        setQuantidadeDeParcelas(quantidadeDeParcelas);
    }

    @Override
    public boolean processar(BigDecimal valor) {
        validarValor(valor);
        if (this.quantidadeDeParcelas < 1 || this.quantidadeDeParcelas > 12) {
            throw new IllegalStateException("Cartão de crédito permite apenas de 1 a 12 parcelas.");
        }
        this.comprovante = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                + " | " + this.quantidadeDeParcelas + "x de " + valor.divide(BigDecimal.valueOf(this.quantidadeDeParcelas), 2, java.math.RoundingMode.HALF_UP);
        return true;
    }

    @Override
    public String getComprovante() {
        return comprovante;
    }

    @Override
    public String getDescricao() {
        return "Cartão de Crédito [" + bandeira + " " + numeroMascarado + ", " + quantidadeDeParcelas + "x]";
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero.");
        }
    }

    public String getNumeroMascarado() {
        return numeroMascarado;
    }

    public void setNumeroMascarado(String numeroMascarado) {
        if (numeroMascarado == null || numeroMascarado.isBlank()) {
            throw new IllegalArgumentException("O número mascarado do cartão não pode ser nulo ou vazio.");
        }
        this.numeroMascarado = numeroMascarado.trim();
    }

    public String getBandeira() {
        return bandeira;
    }

    public void setBandeira(String bandeira) {
        if (bandeira == null || bandeira.isBlank()) {
            throw new IllegalArgumentException("A bandeira do cartão não pode ser nula ou vazia.");
        }
        this.bandeira = bandeira.trim();
    }

    public int getQuantidadeDeParcelas() {
        return quantidadeDeParcelas;
    }

    public void setQuantidadeDeParcelas(int quantidadeDeParcelas) {
        if (quantidadeDeParcelas < 1 || quantidadeDeParcelas > 12) {
            throw new IllegalArgumentException("A quantidade de parcelas deve estar entre 1 e 12.");
        }
        this.quantidadeDeParcelas = quantidadeDeParcelas;
    }
}