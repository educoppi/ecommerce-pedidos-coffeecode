package com.senai.ecommerce.service;

import com.senai.ecommerce.dto.ProdutoRequest;
import com.senai.ecommerce.exception.RecursoNaoEncontradoException;
import com.senai.ecommerce.model.Produto;
import com.senai.ecommerce.repository.ProdutoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService {
    private final ConexaoBanco conexaoBanco;
    private final ProdutoRepository produtoRepository;
    private final CadastroService cadastroService;

    public ProdutoService(ConexaoBanco conexaoBanco, ProdutoRepository produtoRepository, CadastroService cadastroService) {
        this.conexaoBanco = conexaoBanco;
        this.produtoRepository = produtoRepository;
        this.cadastroService = cadastroService;
    }

    /** Lista apenas os produtos ativos do catálogo. */
    public List<Produto> listarAtivos() {
        return conexaoBanco.executar(produtoRepository::listarAtivos);
    }

    public Produto buscarPorId(Long id) {
        return conexaoBanco.executar(conn -> produtoRepository.buscarPorId(id, conn))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto", id));
    }

    public Produto cadastrar(ProdutoRequest request) {
        Produto produto = cadastroService.cadastrarProduto(
                request.codigo(),
                request.nome(),
                request.descricao(),
                request.preco(),
                request.quantidadeEmEstoque(),
                request.ativoOuPadrao()
        );
        return conexaoBanco.executar(conn -> produtoRepository.inserir(produto, conn));
    }

    /** O código do produto não muda na atualização. */
    public Produto atualizar(Long id, ProdutoRequest request) {
        Produto existente = buscarPorId(id);
        Produto produto = cadastroService.cadastrarProduto(
                existente.getCodigo(),
                request.nome(),
                request.descricao(),
                request.preco(),
                request.quantidadeEmEstoque(),
                request.ativoOuPadrao()
        );
        produto.setId(id);
        conexaoBanco.executarSemRetorno(conn -> produtoRepository.atualizar(produto, conn));
        return produto;
    }

    /** Exclusão lógica: o produto é desativado para preservar o histórico de pedidos. */
    public void excluir(Long id) {
        buscarPorId(id);
        conexaoBanco.executarSemRetorno(conn -> produtoRepository.softDelete(id, conn));
    }
}
