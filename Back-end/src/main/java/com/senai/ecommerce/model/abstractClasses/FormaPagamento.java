package com.senai.ecommerce.model.abstractClasses;
import java.time.LocalDate;

public abstract class FormaPagamento {
    private double valor;
    private LocalDate dataDoPagamento;

    protected FormaPagamento() {
    }

    protected FormaPagamento(double valor) {
        setValor(valor);
        setDataDoPagamento(LocalDate.now());
    }

    protected FormaPagamento(double valor, LocalDate dataDoPagamento) {
        setValor(valor);
        setDataDoPagamento(dataDoPagamento);
    }

    public abstract boolean processar();

    public String getResumo() {
        return String.format(
                "Pagamento [valor=%.2f, data=%s]",
                this.valor,
                this.dataDoPagamento
        );
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser maior que zero.");
        }
        this.valor = valor;
    }

    public LocalDate getDataDoPagamento() {
        return dataDoPagamento;
    }

    public void setDataDoPagamento(LocalDate dataDoPagamento) {
        if (dataDoPagamento == null) {
            throw new IllegalArgumentException("A data do pagamento não pode ser nula.");
        }
        this.dataDoPagamento = dataDoPagamento;
    }
}