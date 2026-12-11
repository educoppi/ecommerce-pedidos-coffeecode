package com.senai.ecommerce.controller;

import com.senai.ecommerce.exception.ECommerceException;
import com.senai.ecommerce.exception.EstoqueInsuficienteException;
import com.senai.ecommerce.exception.PagamentoRecusadoException;
import com.senai.ecommerce.exception.ValidacaoNegocioException;
import com.senai.ecommerce.model.Cliente;
import com.senai.ecommerce.model.Pedido;
import com.senai.ecommerce.model.Produto;
import com.senai.ecommerce.model.interfaces.ProcessadorPagamento;
import com.senai.ecommerce.service.CadastroService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class CheckoutController {
    private final CadastroService cadastroService = new CadastroService();

    public void registrarLogErro(String fluxo, ECommerceException ex) {
        // Tratamento estruturado na camada de aplicação/controle (sem catch vazio ou printStackTrace)
        System.err.println("[" + fluxo + "] " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
    }

    public boolean executarFluxoCompleto(
            String nomeCliente,
            String cpf,
            String email,
            Produto produto,
            int quantidade,
            ProcessadorPagamento pagamento
    ) {
        try {
            Cliente cliente = cadastroService.cadastrarCliente(nomeCliente, cpf, email, "912345678", "Rua das Flores, 10");
            Pedido pedido = new Pedido("PED-2026-99", cliente, LocalDate.now());
            pedido.adicionarItem(produto, quantidade);
            boolean pago = pedido.pagar(pagamento);
            System.out.println("Sucesso! Pedido " + pedido.getNumero() + " pago. Comprovante: " + pagamento.getComprovante());
            return pago;
        } catch (ValidacaoNegocioException ex) {
            registrarLogErro("CADASTRO/VALIDAÇÃO", ex);
            return false;
        } catch (EstoqueInsuficienteException ex) {
            registrarLogErro("ESTOQUE", ex);
            return false;
        } catch (PagamentoRecusadoException ex) {
            registrarLogErro("PAGAMENTO", ex);
            return false;
        } catch (ECommerceException ex) {
            registrarLogErro("E-COMMERCE", ex);
            return false;
        }
    }
}