import { useState } from 'react';
import { Package, Search, ShoppingBag } from 'lucide-react';
import Mensagem from '../components/Mensagem';
import { formatarMoeda } from '../utils/formatar';

/* Minúsculas e sem acentos, para a busca encontrar "café" digitando "cafe". */
const normalizar = (texto) => texto.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();

export default function Vitrine({ produtos, carregando, erro, quantidadeNoCarrinho, onAdicionar }) {
  const [busca, setBusca] = useState('');

  const termo = normalizar(busca.trim());
  const filtrados = termo
    ? produtos.filter((p) => normalizar(`${p.nome} ${p.descricao} ${p.codigo}`).includes(termo))
    : produtos;

  return (
    <section>
      <div className="loja-banner">
        <div>
          <h1>Bem-vindo à CoffeeCode Store</h1>
          <p>Escolha seus produtos, pague como preferir e acompanhe seus pedidos.</p>
        </div>
        <label className="loja-busca">
          <Search size={18} aria-hidden="true" />
          <input
            type="search"
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
            placeholder="Buscar produtos"
            aria-label="Buscar produtos"
          />
        </label>
      </div>

      <div className="pagina-mensagens">
        <Mensagem tipo="erro">{erro}</Mensagem>
      </div>

      {carregando ? (
        <p className="vazio">Carregando produtos...</p>
      ) : filtrados.length === 0 ? (
        <p className="vazio">{termo ? 'Nenhum produto encontrado para essa busca.' : 'Nenhum produto disponível no momento.'}</p>
      ) : (
        <div className="vitrine-grade">
          {filtrados.map((produto) => {
            const noCarrinho = quantidadeNoCarrinho(produto.id);
            const esgotado = produto.quantidadeEmEstoque === 0;
            const limite = noCarrinho >= produto.quantidadeEmEstoque;
            return (
              <article key={produto.id} className="produto-card">
                <div className="produto-imagem" aria-hidden="true">
                  <Package size={44} strokeWidth={1.5} />
                </div>
                <div className="produto-info">
                  <h2 className="produto-nome">{produto.nome}</h2>
                  <p className="produto-descricao">{produto.descricao}</p>
                  <strong className="produto-preco">{formatarMoeda(produto.preco)}</strong>
                  <span className="produto-estoque">
                    {esgotado ? 'Esgotado' : `${produto.quantidadeEmEstoque} em estoque`}
                    {noCarrinho > 0 && ` · ${noCarrinho} no carrinho`}
                  </span>
                  <button
                    type="button"
                    className="btn-comprar"
                    onClick={() => onAdicionar(produto)}
                    disabled={esgotado || limite}
                  >
                    <ShoppingBag size={16} />
                    {esgotado ? 'Indisponível' : limite ? 'Limite do estoque' : 'Adicionar ao carrinho'}
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </section>
  );
}
