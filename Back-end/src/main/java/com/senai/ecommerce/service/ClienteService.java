package com.senai.ecommerce.service;

import com.senai.ecommerce.dto.ClienteRequest;
import com.senai.ecommerce.exception.RecursoNaoEncontradoException;
import com.senai.ecommerce.model.Cliente;
import com.senai.ecommerce.repository.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {
    private final ConexaoBanco conexaoBanco;
    private final ClienteRepository clienteRepository;
    private final CadastroService cadastroService;

    public ClienteService(ConexaoBanco conexaoBanco, ClienteRepository clienteRepository, CadastroService cadastroService) {
        this.conexaoBanco = conexaoBanco;
        this.clienteRepository = clienteRepository;
        this.cadastroService = cadastroService;
    }

    public List<Cliente> listarTodos() {
        return conexaoBanco.executar(clienteRepository::listarTodos);
    }

    public Cliente buscarPorId(Long id) {
        return conexaoBanco.executar(conn -> clienteRepository.buscarPorId(id, conn))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    /** Usado pela loja para o cliente se identificar pelo CPF/documento. */
    public Cliente buscarPorDocumento(String documento) {
        String limpo = documento == null ? "" : documento.trim();
        return conexaoBanco.executar(conn -> clienteRepository.buscarPorDocumento(limpo, conn))
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum cliente encontrado com o documento informado. O que fazer: confira o CPF ou crie uma conta."
                ));
    }

    public Cliente cadastrar(ClienteRequest request) {
        Cliente cliente = montarCliente(request);
        return conexaoBanco.executar(conn -> clienteRepository.inserir(cliente, conn));
    }

    public Cliente atualizar(Long id, ClienteRequest request) {
        buscarPorId(id);
        Cliente cliente = montarCliente(request);
        cliente.setId(id);
        conexaoBanco.executarSemRetorno(conn -> clienteRepository.atualizar(cliente, conn));
        return cliente;
    }

    public void excluir(Long id) {
        buscarPorId(id);
        conexaoBanco.executarSemRetorno(conn -> clienteRepository.excluirPorId(id, conn));
    }

    private Cliente montarCliente(ClienteRequest request) {
        return cadastroService.cadastrarCliente(
                request.nome(),
                request.documento(),
                request.email(),
                request.telefone(),
                request.endereco()
        );
    }
}
