package com.senai.ecommerce.model;

import com.senai.ecommerce.exception.EstoqueInsuficienteException;
import com.senai.ecommerce.exception.PagamentoRecusadoException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido {
    private Long id;
    private final String numero;
    private final Cliente cliente;
    private final LocalDate data;
    private String situacao;
    private ProcessadorPagamento pagamentoUtilizado;
    private final List<ItemPedido> itens = new ArrayList<>();

    public Pedido(String numero, Cliente cliente, LocalDate data) {
        if (numero == null || numero.isBlank()) {
            throw new ValidacaoNegocioException(
                    "numero",
                    "o número do pedido é obrigatório",
                    "forneça um número válido para o pedido."
            );
        }
        if (cliente == null) {
            throw new ValidacaoNegocioException(
                    "cliente",
                    "o cliente é obrigatório para criar um pedido",
                    "selecione ou cadastre um cliente antes de abrir o pedido."
            );
        }
        if (data == null) {
            throw new ValidacaoNegocioException(
                    "data",
                    "a data do pedido não pode ser nula",
                    "informe uma data válida (ex.: LocalDate.now())."
            );
        }
        this.numero = numero.trim();
        this.cliente = cliente;
        this.data = data;
        this.situacao = "ABERTO";
    }

    public Pedido(Long id, String numero, Cliente cliente, LocalDate data, String situacao) {
        this(numero, cliente, data);
        this.id = id;
        if (situacao != null && !situacao.isBlank()) {
            this.situacao = situacao.trim();
        }
    }

    public void adicionarItem(Produto produto, int quantidade) {
        if (produto == null) {
            throw new ValidacaoNegocioException(
                    "produto",
                    "nenhum produto foi selecionado para o item",
                    "escolha um produto válido do catálogo."
            );
        }
        if (!produto.isAtivo()) {
            throw new ValidacaoNegocioException(
                    "produto.ativo",
                    "o produto '" + produto.getCodigo() + "' está inativo",
                    "ative o produto no catálogo ou escolha outro item disponível."
            );
        }
        if (quantidade <= 0) {
            throw new ValidacaoNegocioException(
                    "quantidade",
                    "a quantidade do item deve ser maior que zero",
                    "informe uma quantidade a partir de 1 unidade."
            );
        }
        if (quantidade > produto.getQuantidadeEmEstoque()) {
            throw new EstoqueInsuficienteException(
                    produto.getCodigo(),
                    quantidade,
                    produto.getQuantidadeEmEstoque(),
                    "reduza a quantidade do item ou aguarde reposição do estoque."
            );
        }

        produto.baixarEstoque(quantidade);
        this.itens.add(new ItemPedido(produto, quantidade, BigDecimal.valueOf(produto.getPreco())));
    }

    public BigDecimal calcularValorTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido item : this.itens) {
            total = total.add(item.calcularSubtotal());
        }
        return total;
    }

    public boolean pagar(ProcessadorPagamento processador) {
        if (this.itens.isEmpty()) {
            throw new ValidacaoNegocioException(
                    "itens",
                    "não é possível pagar um pedido sem itens",
                    "adicione ao menos um produto ao pedido antes de prosseguir para o pagamento."
            );
        }
        if (processador == null) {
            throw new ValidacaoNegocioException(
                    "processadorPagamento",
                    "nenhuma forma de pagamento foi informada",
                    "escolha PIX, Boleto, Cartão de Crédito ou Débito em Conta."
            );
        }

        BigDecimal total = calcularValorTotal();
        boolean processado = processador.processar(total);
        if (!processado) {
            throw new PagamentoRecusadoException(
                    processador.getDescricao(),
                    total,
                    "autorização negada pelo processador",
                    "verifique os dados do pagamento ou tente outra forma de pagamento."
            );
        }

        this.pagamentoUtilizado = processador;
        this.situacao = "PAGO";
        return true;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDate getData() {
        return data;
    }

    public String getSituacao() {
        return situacao;
    }

    public ProcessadorPagamento getPagamentoUtilizado() {
        return pagamentoUtilizado;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(this.itens);
    }
}