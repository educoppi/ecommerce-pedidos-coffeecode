import { useState } from 'react';
import { Minus, Plus, ShoppingBag, Trash } from 'lucide-react';
import Button from '../components/Button';
import Mensagem from '../components/Mensagem';
import FormaPagamento from '../components/FormaPagamento';
import ComprovantePedido from '../components/ComprovantePedido';
import Identificacao from './Identificacao';
import { pedidosApi } from '../services/api';
import { formatarMoeda } from '../utils/formatar';
import { PAGAMENTO_INICIAL, montarPagamento } from '../utils/pagamento';

export default function Carrinho({ itens, cliente, onEntrar, onSair, onAlterarQuantidade, onCompraConcluida }) {
  const [pagamento, setPagamento] = useState(PAGAMENTO_INICIAL);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');
  const [pedidoCriado, setPedidoCriado] = useState(null);

  const total = itens.reduce((soma, item) => soma + item.produto.preco * item.quantidade, 0);

  const finalizar = async (e) => {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      const criado = await pedidosApi.criar({
        clienteId: cliente.id,
        itens: itens.map((item) => ({ produtoId: item.produtoId, quantidade: item.quantidade })),
        pagamento: montarPagamento(pagamento),
      });
      setPedidoCriado(criado);
      setPagamento(PAGAMENTO_INICIAL);
      onCompraConcluida();
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  };

  if (pedidoCriado) {
    return (
      <section>
        <header className="pagina-cabecalho">
          <div>
            <h1 className="pagina-titulo">Compra concluída!</h1>
            <p className="pagina-subtitulo">Pagamento aprovado. Obrigado por comprar na CoffeeCode Store.</p>
          </div>
        </header>
        <ComprovantePedido pedido={pedidoCriado}>
          <a className="btn-secundario" href="#/loja">
            Continuar comprando
          </a>
          <a className="btn-secundario" href="#/loja/pedidos">
            Ver meus pedidos
          </a>
        </ComprovantePedido>
      </section>
    );
  }

  if (itens.length === 0) {
    return (
      <section>
        <header className="pagina-cabecalho">
          <h1 className="pagina-titulo">Carrinho</h1>
        </header>
        <div className="card loja-vazio">
          <ShoppingBag size={40} strokeWidth={1.5} />
          <p>Seu carrinho está vazio.</p>
          <a className="btn-secundario" href="#/loja">
            Ver produtos
          </a>
        </div>
      </section>
    );
  }

  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">Carrinho</h1>
          <p className="pagina-subtitulo">Revise os itens e finalize a compra.</p>
        </div>
      </header>

      <div className="grade grade-pedido">
        <div className="card">
          <h2 className="card-titulo">Itens ({itens.length})</h2>
          <div className="tabela-container">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Produto</th>
                  <th className="num">Preço</th>
                  <th>Quantidade</th>
                  <th className="num">Subtotal</th>
                  <th aria-label="Ações" />
                </tr>
              </thead>
              <tbody>
                {itens.map(({ produto, quantidade }) => (
                  <tr key={produto.id}>
                    <td>
                      {produto.nome}
                      {quantidade > produto.quantidadeEmEstoque && (
                        <div className="texto-alerta">Só restam {produto.quantidadeEmEstoque} em estoque</div>
                      )}
                    </td>
                    <td className="num">{formatarMoeda(produto.preco)}</td>
                    <td>
                      <div className="quantidade-controle">
                        <button
                          type="button"
                          onClick={() => onAlterarQuantidade(produto.id, quantidade - 1)}
                          aria-label={`Diminuir ${produto.nome}`}
                        >
                          <Minus size={14} />
                        </button>
                        <span aria-live="polite">{quantidade}</span>
                        <button
                          type="button"
                          onClick={() => onAlterarQuantidade(produto.id, quantidade + 1)}
                          disabled={quantidade >= produto.quantidadeEmEstoque}
                          aria-label={`Aumentar ${produto.nome}`}
                        >
                          <Plus size={14} />
                        </button>
                      </div>
                    </td>
                    <td className="num">{formatarMoeda(produto.preco * quantidade)}</td>
                    <td>
                      <div className="acoes">
                        <button
                          type="button"
                          className="btn-icone perigo"
                          onClick={() => onAlterarQuantidade(produto.id, 0)}
                          title="Remover"
                          aria-label={`Remover ${produto.nome}`}
                        >
                          <Trash size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <div className="resumo-total" style={{ marginTop: 16 }}>
            <span>Total</span>
            <strong>{formatarMoeda(total)}</strong>
          </div>
        </div>

        <div className="card">
          {!cliente ? (
            <>
              <h2 className="card-titulo">Identifique-se para finalizar</h2>
              <Identificacao onEntrar={onEntrar} />
            </>
          ) : (
            <form className="form" onSubmit={finalizar}>
              <h2 className="card-titulo" style={{ margin: 0 }}>Pagamento</h2>
              <p className="loja-comprador">
                Comprando como <strong>{cliente.nome}</strong>.{' '}
                <button type="button" className="link-botao" onClick={onSair}>
                  Não é você?
                </button>
              </p>
              <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>
              <FormaPagamento
                pagamento={pagamento}
                onAlterar={(campo, valor) => setPagamento((atual) => ({ ...atual, [campo]: valor }))}
                total={total}
              />
              <div className="resumo-total">
                <span>Total a pagar</span>
                <strong>{formatarMoeda(total)}</strong>
              </div>
              <Button isLoading={enviando}>Finalizar compra</Button>
            </form>
          )}
        </div>
      </div>
    </section>
  );
}
