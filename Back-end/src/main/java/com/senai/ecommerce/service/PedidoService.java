package com.senai.ecommerce.service;

import com.senai.ecommerce.dto.ItemPedidoRequest;
import com.senai.ecommerce.dto.PagamentoRequest;
import com.senai.ecommerce.dto.PedidoRequest;
import com.senai.ecommerce.dto.PedidoResponse;
import com.senai.ecommerce.exception.RecursoNaoEncontradoException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.Boleto;
import com.senai.ecommerce.model.CartaoCredito;
import com.senai.ecommerce.model.Cliente;
import com.senai.ecommerce.model.DebitoEmConta;
import com.senai.ecommerce.model.Pedido;
import com.senai.ecommerce.model.Pix;
import com.senai.ecommerce.model.Produto;
import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;
import com.senai.ecommerce.repository.ClienteRepository;
import com.senai.ecommerce.repository.ItemPedidoRepository;
import com.senai.ecommerce.repository.PedidoRepository;
import com.senai.ecommerce.repository.ProdutoRepository;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PedidoService {
    private final ConexaoBanco conexaoBanco;
    private final PedidoRepository pedidoRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProdutoRepository produtoRepository;
    private final FinalizarPedidoService finalizarPedidoService;

    public PedidoService(
            ConexaoBanco conexaoBanco,
            PedidoRepository pedidoRepository,
            ItemPedidoRepository itemPedidoRepository,
            ClienteRepository clienteRepository,
            ProdutoRepository produtoRepository,
            FinalizarPedidoService finalizarPedidoService
    ) {
        this.conexaoBanco = conexaoBanco;
        this.pedidoRepository = pedidoRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.clienteRepository = clienteRepository;
        this.produtoRepository = produtoRepository;
        this.finalizarPedidoService = finalizarPedidoService;
    }

    public List<PedidoResponse> listarTodos() {
        return conexaoBanco.executar(conn -> pedidoRepository.listarTodos(conn).stream()
                .map(pedido -> montarResposta(pedido, conn))
                .toList());
    }

    public List<PedidoResponse> listarPorCliente(Long clienteId) {
        validarId(clienteId, "clienteId");
        return conexaoBanco.executar(conn -> {
            clienteRepository.buscarPorId(clienteId, conn)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", clienteId));
            return pedidoRepository.listarPorClienteId(clienteId, conn).stream()
                    .map(pedido -> montarResposta(pedido, conn))
                    .toList();
        });
    }

    public PedidoResponse buscarPorId(Long id) {
        validarId(id, "pedido.id");
        return conexaoBanco.executar(conn -> pedidoRepository.buscarPorId(id, conn)
                .map(pedido -> montarResposta(pedido, conn))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id)));
    }

    /**
     * Monta o pedido com os itens, processa o pagamento e grava tudo em uma única transação
     * (via FinalizarPedidoService).
     */
    public PedidoResponse criar(PedidoRequest request) {
        if (request == null || request.itens() == null || request.itens().isEmpty()) {
            throw new ValidacaoNegocioException(
                    "itens",
                    "o pedido precisa ter ao menos um item",
                    "informe a lista de itens com produtoId e quantidade."
            );
        }
        validarId(request.clienteId(), "clienteId");

        Pedido pedido = conexaoBanco.executar(conn -> {
            Cliente cliente = clienteRepository.buscarPorId(request.clienteId(), conn)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", request.clienteId()));
            Pedido novo = new Pedido(gerarNumero(), cliente, LocalDate.now());
            for (ItemPedidoRequest item : request.itens()) {
                validarId(item.produtoId(), "produtoId");
                Produto produto = produtoRepository.buscarPorId(item.produtoId(), conn)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", item.produtoId()));
                novo.adicionarItem(produto, item.quantidade());
            }
            return novo;
        });

        ProcessadorPagamento pagamento = criarPagamento(request.pagamento());
        Pedido salvo = finalizarPedidoService.finalizarPedido(pedido, pagamento);

        return buscarPorId(salvo.getId())
                .comPagamento(pagamento.getDescricao(), pagamento.getComprovante());
    }

    private PedidoResponse montarResposta(Pedido pedido, Connection conn) {
        return PedidoResponse.de(pedido, itemPedidoRepository.listarPorPedidoId(pedido.getId(), conn));
    }

    private ProcessadorPagamento criarPagamento(PagamentoRequest pagamento) {
        if (pagamento == null || pagamento.tipo() == null) {
            throw new ValidacaoNegocioException(
                    "pagamento.tipo",
                    "a forma de pagamento não foi informada",
                    "use PIX, BOLETO, CARTAO_CREDITO ou DEBITO_EM_CONTA."
            );
        }
        return switch (pagamento.tipo()) {
            case PIX -> new Pix(tipoChavePix(pagamento.tipoChavePix()), pagamento.chavePix());
            case BOLETO -> new Boleto(pagamento.codigoDeBarras(), pagamento.dataDeVencimento());
            case CARTAO_CREDITO -> new CartaoCredito(
                    mascararCartao(pagamento.numeroCartao()),
                    pagamento.bandeira(),
                    pagamento.parcelas() == null ? 1 : pagamento.parcelas()
            );
            case DEBITO_EM_CONTA -> {
                if (pagamento.saldoDisponivel() == null) {
                    throw new ValidacaoNegocioException(
                            "pagamento.saldoDisponivel",
                            "o saldo disponível da conta não foi informado",
                            "informe o saldo disponível para o débito."
                    );
                }
                yield new DebitoEmConta(pagamento.banco(), pagamento.conta(), pagamento.saldoDisponivel());
            }
        };
    }

    private Pix.TipoChave tipoChavePix(String tipo) {
        try {
            return Pix.TipoChave.valueOf(tipo.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ValidacaoNegocioException(
                    "pagamento.tipoChavePix",
                    "tipo de chave PIX inválido",
                    "use CPF, EMAIL, TELEFONE ou ALEATORIA."
            );
        }
    }

    /** Guarda apenas os 4 últimos dígitos do cartão. */
    private String mascararCartao(String numero) {
        if (numero == null || numero.replaceAll("\\D", "").length() < 4) {
            return numero;
        }
        String digitos = numero.replaceAll("\\D", "");
        return "**** **** **** " + digitos.substring(digitos.length() - 4);
    }

    private String gerarNumero() {
        return "PED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private void validarId(Long id, String campo) {
        if (id == null || id <= 0) {
            throw new ValidacaoNegocioException(campo, "o ID informado é inválido", "informe um ID maior que zero.");
        }
    }
}
