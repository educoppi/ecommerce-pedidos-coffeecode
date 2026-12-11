package com.senai.ecommerce.controller;

import com.senai.ecommerce.dto.PedidoRequest;
import com.senai.ecommerce.dto.PedidoResponse;
import com.senai.ecommerce.service.PedidoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /** Lista todos os pedidos, ou só os de um cliente com ?clienteId=1 */
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) Long clienteId) {
        return clienteId == null
                ? pedidoService.listarTodos()
                : pedidoService.listarPorCliente(clienteId);
    }

    @GetMapping("/{id}")
    public PedidoResponse buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id);
    }

    /** Cria o pedido, processa o pagamento e baixa o estoque. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@RequestBody PedidoRequest request) {
        return pedidoService.criar(request);
    }
}
