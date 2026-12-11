package com.senai.ecommerce.model;

import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class Boleto implements ProcessadorPagamento {
    private String codigoDeBarras;
    private LocalDate dataDeVencimento;
    private String comprovante;

    public Boleto(String codigoDeBarras, LocalDate dataDeVencimento) {
        setCodigoDeBarras(codigoDeBarras);
        setDataDeVencimento(dataDeVencimento);
    }

    @Override
    public boolean processar(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do boleto deve ser maior que zero.");
        }
        if (LocalDate.now().isAfter(this.dataDeVencimento)) {
            throw new IllegalStateException("Boleto vencido em " + this.dataDeVencimento + "; não pode ser processado.");
        }
        this.comprovante = "BOL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                + " | Venc.: " + this.dataDeVencimento;
        return true;
    }

    @Override
    public String getComprovante() {
        return comprovante;
    }

    @Override
    public String getDescricao() {
        return "Boleto [" + codigoDeBarras + ", venc. " + dataDeVencimento + "]";
    }

    public String getCodigoDeBarras() {
        return codigoDeBarras;
    }

    public void setCodigoDeBarras(String codigoDeBarras) {
        if (codigoDeBarras == null || codigoDeBarras.isBlank()) {
            throw new IllegalArgumentException("O código de barras não pode ser nulo ou vazio.");
        }
        this.codigoDeBarras = codigoDeBarras.trim();
    }

    public LocalDate getDataDeVencimento() {
        return dataDeVencimento;
    }

    public void setDataDeVencimento(LocalDate dataDeVencimento) {
        if (dataDeVencimento == null) {
            throw new IllegalArgumentException("A data de vencimento não pode ser nula.");
        }
        if (dataDeVencimento.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("A data de vencimento do boleto não pode estar no passado.");
        }
        this.dataDeVencimento = dataDeVencimento;
    }
}