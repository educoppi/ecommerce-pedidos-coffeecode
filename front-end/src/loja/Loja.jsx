import { useEffect, useState } from 'react';
import { ClipboardList, Coffee, ShoppingCart, Store, UserRound } from 'lucide-react';
import Vitrine from './Vitrine';
import Carrinho from './Carrinho';
import MeusPedidos from './MeusPedidos';
import MinhaConta from './MinhaConta';
import { clientesApi, produtosApi } from '../services/api';
import '../pages/paginas.css';
import './Loja.css';

// O cliente identificado e o carrinho ficam salvos neste navegador
const CHAVE_CLIENTE = 'loja.clienteId';
const CHAVE_CARRINHO = 'loja.carrinho';

function lerCarrinhoSalvo() {
  try {
    const salvo = JSON.parse(localStorage.getItem(CHAVE_CARRINHO));
    return Array.isArray(salvo) ? salvo : [];
  } catch {
    return [];
  }
}

/* Loja virtual para o cliente final. secao: '' (vitrine), 'carrinho', 'pedidos' ou 'conta'. */
export default function Loja({ secao }) {
  const [produtos, setProdutos] = useState([]);
  const [carregandoProdutos, setCarregandoProdutos] = useState(true);
  const [erroProdutos, setErroProdutos] = useState('');
  const [cliente, setCliente] = useState(null);
  const [carrinho, setCarrinho] = useState(lerCarrinhoSalvo); // [{ produtoId, quantidade }]

  useEffect(() => {
    produtosApi
      .listar()
      .then(setProdutos)
      .catch((e) => setErroProdutos(e.message))
      .finally(() => setCarregandoProdutos(false));
  }, []);

  useEffect(() => {
    const id = localStorage.getItem(CHAVE_CLIENTE);
    if (!id) return;
    clientesApi
      .buscar(id)
      .then(setCliente)
      .catch(() => localStorage.removeItem(CHAVE_CLIENTE));
  }, []);

  useEffect(() => {
    localStorage.setItem(CHAVE_CARRINHO, JSON.stringify(carrinho));
  }, [carrinho]);

  // Volta ao topo ao trocar de seção
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [secao]);

  const entrar = (novoCliente) => {
    localStorage.setItem(CHAVE_CLIENTE, String(novoCliente.id));
    setCliente(novoCliente);
  };

  const sair = () => {
    localStorage.removeItem(CHAVE_CLIENTE);
    setCliente(null);
  };

  const quantidadeNoCarrinho = (produtoId) => carrinho.find((item) => item.produtoId === produtoId)?.quantidade ?? 0;

  const alterarQuantidade = (produtoId, quantidade) =>
    setCarrinho((atual) => {
      if (quantidade <= 0) return atual.filter((item) => item.produtoId !== produtoId);
      if (atual.some((item) => item.produtoId === produtoId)) {
        return atual.map((item) => (item.produtoId === produtoId ? { ...item, quantidade } : item));
      }
      return [...atual, { produtoId, quantidade }];
    });

  const adicionar = (produto) => {
    const atual = quantidadeNoCarrinho(produto.id);
    if (atual < produto.quantidadeEmEstoque) {
      alterarQuantidade(produto.id, atual + 1);
    }
  };

  const concluirCompra = async () => {
    setCarrinho([]);
    try {
      setProdutos(await produtosApi.listar()); // estoque atualizado
    } catch (e) {
      setErroProdutos(e.message);
    }
  };

  // Junta o carrinho salvo com os dados atuais dos produtos (preço e estoque)
  const itensCarrinho = carrinho
    .map((item) => ({ ...item, produto: produtos.find((p) => p.id === item.produtoId) }))
    .filter((item) => item.produto);
  const totalItens = itensCarrinho.reduce((soma, item) => soma + item.quantidade, 0);

  const links = [
    { href: '#/loja', secao: '', rotulo: 'Produtos', icone: Store },
    { href: '#/loja/pedidos', secao: 'pedidos', rotulo: 'Meus pedidos', icone: ClipboardList },
    { href: '#/loja/conta', secao: 'conta', rotulo: cliente ? 'Minha conta' : 'Entrar', icone: UserRound },
  ];

  return (
    <div className="loja">
      <header className="loja-topo">
        <div className="loja-topo-conteudo">
          <a className="loja-marca" href="#/loja">
            <span className="loja-marca-logo">
              <Coffee size={20} />
            </span>
            CoffeeCode Store
          </a>

          <nav className="loja-nav" aria-label="Loja">
            {links.map(({ href, secao: alvo, rotulo, icone: Icone }) => (
              <a key={href} href={href} className={secao === alvo ? 'ativo' : ''} aria-current={secao === alvo ? 'page' : undefined}>
                <Icone size={16} />
                {rotulo}
              </a>
            ))}
          </nav>

          {cliente && <span className="loja-saudacao">Olá, {cliente.nome.split(' ')[0]}</span>}

          <a
            href="#/loja/carrinho"
            className={`loja-carrinho ${secao === 'carrinho' ? 'ativo' : ''}`}
            aria-label={`Carrinho com ${totalItens} ${totalItens === 1 ? 'item' : 'itens'}`}
          >
            <ShoppingCart size={18} />
            Carrinho
            {totalItens > 0 && <span className="loja-contador">{totalItens}</span>}
          </a>
        </div>
      </header>

      <main className="loja-conteudo">
        {secao === 'carrinho' && (
          <Carrinho
            itens={itensCarrinho}
            cliente={cliente}
            onEntrar={entrar}
            onSair={sair}
            onAlterarQuantidade={alterarQuantidade}
            onCompraConcluida={concluirCompra}
          />
        )}
        {secao === 'pedidos' && <MeusPedidos cliente={cliente} onEntrar={entrar} />}
        {secao === 'conta' && <MinhaConta cliente={cliente} onEntrar={entrar} onAtualizar={setCliente} onSair={sair} />}
        {!['carrinho', 'pedidos', 'conta'].includes(secao) && (
          <Vitrine
            produtos={produtos}
            carregando={carregandoProdutos}
            erro={erroProdutos}
            quantidadeNoCarrinho={quantidadeNoCarrinho}
            onAdicionar={adicionar}
          />
        )}
      </main>

      <footer className="loja-rodape">
        CoffeeCode Store · Projeto acadêmico SENAI · <a href="#/">Área administrativa</a>
      </footer>
    </div>
  );
}
