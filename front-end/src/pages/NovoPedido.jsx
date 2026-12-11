import { useEffect, useState } from 'react';
import { Plus, Trash } from 'lucide-react';
import Input from '../components/Input';
import Select from '../components/Select';
import Button from '../components/Button';
import Mensagem from '../components/Mensagem';
import { clientesApi, pedidosApi, produtosApi } from '../services/api';
import { formatarMoeda } from '../utils/formatar';
import './paginas.css';

const PAGAMENTO_INICIAL = {
  tipo: 'PIX',
  tipoChavePix: 'EMAIL',
  chavePix: '',
  codigoDeBarras: '',
  dataDeVencimento: '',
  numeroCartao: '',
  bandeira: '',
  parcelas: '1',
  banco: '',
  conta: '',
  saldoDisponivel: '',
};

const hoje = () => new Date().toISOString().slice(0, 10);

/* Envia ao Back-end apenas os campos da forma de pagamento escolhida. */
function montarPagamento(p) {
  switch (p.tipo) {
    case 'PIX':
      return { tipo: p.tipo, tipoChavePix: p.tipoChavePix, chavePix: p.chavePix };
    case 'BOLETO':
      return { tipo: p.tipo, codigoDeBarras: p.codigoDeBarras, dataDeVencimento: p.dataDeVencimento };
    case 'CARTAO_CREDITO':
      return { tipo: p.tipo, numeroCartao: p.numeroCartao, bandeira: p.bandeira, parcelas: Number(p.parcelas) };
    case 'DEBITO_EM_CONTA':
      return { tipo: p.tipo, banco: p.banco, conta: p.conta, saldoDisponivel: Number(p.saldoDisponivel) };
    default:
      return { tipo: p.tipo };
  }
}

export default function NovoPedido({ onNavegar }) {
  const [clientes, setClientes] = useState([]);
  const [produtos, setProdutos] = useState([]);
  const [carregando, setCarregando] = useState(true);

  const [clienteId, setClienteId] = useState('');
  const [produtoId, setProdutoId] = useState('');
  const [quantidade, setQuantidade] = useState('1');
  const [itens, setItens] = useState([]);
  const [pagamento, setPagamento] = useState(PAGAMENTO_INICIAL);

  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');
  const [pedidoCriado, setPedidoCriado] = useState(null);

  useEffect(() => {
    Promise.all([clientesApi.listar(), produtosApi.listar()])
      .then(([listaClientes, listaProdutos]) => {
        setClientes(listaClientes);
        setProdutos(listaProdutos);
      })
      .catch((e) => setErro(e.message))
      .finally(() => setCarregando(false));
  }, []);

  const total = itens.reduce((soma, item) => soma + item.produto.preco * item.quantidade, 0);

  const alterarPagamento = (campo) => (e) => setPagamento((atual) => ({ ...atual, [campo]: e.target.value }));

  const adicionarItem = () => {
    setErro('');
    const produto = produtos.find((p) => p.id === Number(produtoId));
    const qtd = Number(quantidade);

    if (!produto) {
      setErro('Selecione um produto para adicionar.');
      return;
    }
    if (!Number.isInteger(qtd) || qtd <= 0) {
      setErro('Informe uma quantidade inteira maior que zero.');
      return;
    }

    const jaNoCarrinho = itens.find((item) => item.produto.id === produto.id);
    const novaQuantidade = (jaNoCarrinho?.quantidade ?? 0) + qtd;
    if (novaQuantidade > produto.quantidadeEmEstoque) {
      setErro(`Estoque insuficiente para "${produto.nome}": disponível ${produto.quantidadeEmEstoque}.`);
      return;
    }

    setItens((atuais) =>
      jaNoCarrinho
        ? atuais.map((item) => (item.produto.id === produto.id ? { ...item, quantidade: novaQuantidade } : item))
        : [...atuais, { produto, quantidade: qtd }]
    );
    setProdutoId('');
    setQuantidade('1');
  };

  const removerItem = (id) => setItens((atuais) => atuais.filter((item) => item.produto.id !== id));

  const finalizar = async (e) => {
    e.preventDefault();
    setErro('');

    if (!clienteId) {
      setErro('Selecione o cliente do pedido.');
      return;
    }
    if (itens.length === 0) {
      setErro('Adicione ao menos um produto ao pedido.');
      return;
    }

    setEnviando(true);
    try {
      const criado = await pedidosApi.criar({
        clienteId: Number(clienteId),
        itens: itens.map((item) => ({ produtoId: item.produto.id, quantidade: item.quantidade })),
        pagamento: montarPagamento(pagamento),
      });
      setPedidoCriado(criado);
      setItens([]);
      setClienteId('');
      setPagamento(PAGAMENTO_INICIAL);
      setProdutos(await produtosApi.listar()); // atualiza o estoque exibido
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
            <h1 className="pagina-titulo">Pedido realizado</h1>
            <p className="pagina-subtitulo">O pagamento foi aprovado e o estoque já foi atualizado.</p>
          </div>
        </header>
        <div className="card comprovante" style={{ maxWidth: 560 }}>
          <Mensagem tipo="sucesso">
            Pedido {pedidoCriado.numero} criado para {pedidoCriado.clienteNome}.
          </Mensagem>
          <dl>
            <dt>Número</dt>
            <dd>{pedidoCriado.numero}</dd>
            <dt>Situação</dt>
            <dd>
              <span className="badge badge-pago">{pedidoCriado.situacao}</span>
            </dd>
            <dt>Itens</dt>
            <dd>
              {pedidoCriado.itens.map((item) => (
                <div key={item.id}>
                  {item.quantidade}x {item.produtoNome} — {formatarMoeda(item.subtotal)}
                </div>
              ))}
            </dd>
            <dt>Total</dt>
            <dd>{formatarMoeda(pedidoCriado.valorTotal)}</dd>
            <dt>Pagamento</dt>
            <dd>{pedidoCriado.formaPagamento}</dd>
            <dt>Comprovante</dt>
            <dd>{pedidoCriado.comprovante}</dd>
          </dl>
          <div className="form-acoes" style={{ marginTop: 8 }}>
            <Button type="button" onClick={() => setPedidoCriado(null)}>
              Fazer outro pedido
            </Button>
            <button type="button" className="btn-secundario" onClick={() => onNavegar('pedidos')}>
              Ver pedidos
            </button>
          </div>
        </div>
      </section>
    );
  }

  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">Novo pedido</h1>
          <p className="pagina-subtitulo">Escolha o cliente, adicione os produtos e finalize com o pagamento.</p>
        </div>
      </header>

      <div className="pagina-mensagens">
        <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>
      </div>

      <form className="grade grade-pedido" onSubmit={finalizar}>
        <div className="coluna">
          <div className="card form">
            <h2 className="card-titulo" style={{ margin: 0 }}>1. Cliente</h2>
            <Select
              label="Cliente"
              id="pedido-cliente"
              value={clienteId}
              onChange={(e) => setClienteId(e.target.value)}
              disabled={carregando}
            >
              <option value="">{carregando ? 'Carregando...' : 'Selecione o cliente'}</option>
              {clientes.map((cliente) => (
                <option key={cliente.id} value={cliente.id}>
                  {cliente.nome} — {cliente.documento}
                </option>
              ))}
            </Select>
          </div>

          <div className="card form">
            <h2 className="card-titulo" style={{ margin: 0 }}>2. Produtos</h2>
            <Select
              label="Produto"
              id="pedido-produto"
              value={produtoId}
              onChange={(e) => setProdutoId(e.target.value)}
              disabled={carregando}
            >
              <option value="">Selecione o produto</option>
              {produtos.map((produto) => (
                <option key={produto.id} value={produto.id} disabled={produto.quantidadeEmEstoque === 0}>
                  {produto.nome} — {formatarMoeda(produto.preco)} ({produto.quantidadeEmEstoque} em estoque)
                </option>
              ))}
            </Select>
            <div className="form-linha-item">
              <Input
                label="Quantidade"
                id="pedido-quantidade"
                type="number"
                min="1"
                step="1"
                value={quantidade}
                onChange={(e) => setQuantidade(e.target.value)}
              />
              <button type="button" className="btn-secundario" onClick={adicionarItem}>
                <Plus size={16} />
                Adicionar
              </button>
            </div>

            {itens.length === 0 ? (
              <p className="vazio">Nenhum produto no pedido ainda.</p>
            ) : (
              <div className="tabela-container">
                <table className="tabela">
                  <thead>
                    <tr>
                      <th>Produto</th>
                      <th className="num">Qtd.</th>
                      <th className="num">Preço unit.</th>
                      <th className="num">Subtotal</th>
                      <th aria-label="Ações" />
                    </tr>
                  </thead>
                  <tbody>
                    {itens.map(({ produto, quantidade: qtd }) => (
                      <tr key={produto.id}>
                        <td>
                          {produto.nome}
                          <div className="texto-fraco">{produto.codigo}</div>
                        </td>
                        <td className="num">{qtd}</td>
                        <td className="num">{formatarMoeda(produto.preco)}</td>
                        <td className="num">{formatarMoeda(produto.preco * qtd)}</td>
                        <td>
                          <div className="acoes">
                            <button
                              type="button"
                              className="btn-icone perigo"
                              onClick={() => removerItem(produto.id)}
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
            )}
          </div>
        </div>

        <div className="card form">
          <h2 className="card-titulo" style={{ margin: 0 }}>3. Pagamento</h2>
          <Select label="Forma de pagamento" id="pagamento-tipo" value={pagamento.tipo} onChange={alterarPagamento('tipo')}>
            <option value="PIX">PIX</option>
            <option value="BOLETO">Boleto</option>
            <option value="CARTAO_CREDITO">Cartão de crédito</option>
            <option value="DEBITO_EM_CONTA">Débito em conta</option>
          </Select>

          {pagamento.tipo === 'PIX' && (
            <>
              <Select
                label="Tipo de chave"
                id="pix-tipo"
                value={pagamento.tipoChavePix}
                onChange={alterarPagamento('tipoChavePix')}
              >
                <option value="EMAIL">E-mail</option>
                <option value="CPF">CPF</option>
                <option value="TELEFONE">Telefone</option>
                <option value="ALEATORIA">Chave aleatória</option>
              </Select>
              <Input
                label="Chave PIX"
                id="pix-chave"
                value={pagamento.chavePix}
                onChange={alterarPagamento('chavePix')}
                required
              />
            </>
          )}

          {pagamento.tipo === 'BOLETO' && (
            <>
              <Input
                label="Código de barras"
                id="boleto-codigo"
                value={pagamento.codigoDeBarras}
                onChange={alterarPagamento('codigoDeBarras')}
                required
              />
              <Input
                label="Vencimento"
                id="boleto-vencimento"
                type="date"
                min={hoje()}
                value={pagamento.dataDeVencimento}
                onChange={alterarPagamento('dataDeVencimento')}
                required
              />
            </>
          )}

          {pagamento.tipo === 'CARTAO_CREDITO' && (
            <>
              <Input
                label="Número do cartão"
                id="cartao-numero"
                inputMode="numeric"
                autoComplete="off"
                value={pagamento.numeroCartao}
                onChange={alterarPagamento('numeroCartao')}
                placeholder="Somente para simulação"
                required
              />
              <div className="form-linha">
                <Input
                  label="Bandeira"
                  id="cartao-bandeira"
                  value={pagamento.bandeira}
                  onChange={alterarPagamento('bandeira')}
                  placeholder="Ex.: VISA"
                  required
                />
                <Select label="Parcelas" id="cartao-parcelas" value={pagamento.parcelas} onChange={alterarPagamento('parcelas')}>
                  {Array.from({ length: 12 }, (_, i) => i + 1).map((n) => (
                    <option key={n} value={n}>
                      {n}x {total > 0 ? `de ${formatarMoeda(total / n)}` : ''}
                    </option>
                  ))}
                </Select>
              </div>
            </>
          )}

          {pagamento.tipo === 'DEBITO_EM_CONTA' && (
            <>
              <div className="form-linha">
                <Input label="Banco" id="debito-banco" value={pagamento.banco} onChange={alterarPagamento('banco')} required />
                <Input label="Conta" id="debito-conta" value={pagamento.conta} onChange={alterarPagamento('conta')} required />
              </div>
              <Input
                label="Saldo disponível (R$)"
                id="debito-saldo"
                type="number"
                min="0"
                step="0.01"
                value={pagamento.saldoDisponivel}
                onChange={alterarPagamento('saldoDisponivel')}
                required
              />
            </>
          )}

          <div className="resumo-total">
            <span>Total do pedido</span>
            <strong>{formatarMoeda(total)}</strong>
          </div>

          <Button isLoading={enviando} disabled={enviando || itens.length === 0 || !clienteId}>
            Finalizar pedido
          </Button>
        </div>
      </form>
    </section>
  );
}
