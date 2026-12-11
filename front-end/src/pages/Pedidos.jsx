import { Fragment, useEffect, useState } from 'react';
import { ChevronDown, ChevronRight } from 'lucide-react';
import Select from '../components/Select';
import Mensagem from '../components/Mensagem';
import { clientesApi, pedidosApi } from '../services/api';
import { formatarData, formatarMoeda } from '../utils/formatar';
import './paginas.css';

export default function Pedidos() {
  const [pedidos, setPedidos] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [clienteId, setClienteId] = useState('');
  const [carregando, setCarregando] = useState(true);
  const [abertoId, setAbertoId] = useState(null);
  const [erro, setErro] = useState('');

  useEffect(() => {
    clientesApi.listar().then(setClientes).catch((e) => setErro(e.message));
  }, []);

  useEffect(() => {
    pedidosApi
      .listar(clienteId)
      .then(setPedidos)
      .catch((e) => setErro(e.message))
      .finally(() => setCarregando(false));
  }, [clienteId]);

  const filtrarPorCliente = (e) => {
    setCarregando(true);
    setErro('');
    setClienteId(e.target.value);
  };

  const alternar = (id) => setAbertoId((atual) => (atual === id ? null : id));

  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">Pedidos</h1>
          <p className="pagina-subtitulo">Histórico de pedidos. Clique em um pedido para ver os itens.</p>
        </div>
        <div style={{ minWidth: 260 }}>
          <Select label="Filtrar por cliente" id="filtro-cliente" value={clienteId} onChange={filtrarPorCliente}>
            <option value="">Todos os clientes</option>
            {clientes.map((cliente) => (
              <option key={cliente.id} value={cliente.id}>
                {cliente.nome}
              </option>
            ))}
          </Select>
        </div>
      </header>

      <div className="pagina-mensagens">
        <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>
      </div>

      <div className="card">
        {carregando ? (
          <p className="vazio">Carregando pedidos...</p>
        ) : pedidos.length === 0 ? (
          <p className="vazio">Nenhum pedido encontrado.</p>
        ) : (
          <div className="tabela-container">
            <table className="tabela">
              <thead>
                <tr>
                  <th aria-label="Expandir" />
                  <th>Número</th>
                  <th>Cliente</th>
                  <th>Data</th>
                  <th>Situação</th>
                  <th className="num">Itens</th>
                  <th className="num">Total</th>
                </tr>
              </thead>
              <tbody>
                {pedidos.map((pedido) => {
                  const aberto = abertoId === pedido.id;
                  return (
                    <Fragment key={pedido.id}>
                      <tr
                        className="linha-clicavel"
                        onClick={() => alternar(pedido.id)}
                      >
                        <td>
                          <button
                            type="button"
                            className="btn-icone"
                            onClick={(e) => {
                              e.stopPropagation();
                              alternar(pedido.id);
                            }}
                            aria-label={aberto ? `Ocultar itens de ${pedido.numero}` : `Ver itens de ${pedido.numero}`}
                          >
                            {aberto ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
                          </button>
                        </td>
                        <td>
                          <strong>{pedido.numero}</strong>
                        </td>
                        <td>{pedido.clienteNome}</td>
                        <td>{formatarData(pedido.data)}</td>
                        <td>
                          <span className={`badge ${pedido.situacao === 'PAGO' ? 'badge-pago' : 'badge-aberto'}`}>
                            {pedido.situacao}
                          </span>
                        </td>
                        <td className="num">{pedido.itens.length}</td>
                        <td className="num">
                          <strong>{formatarMoeda(pedido.valorTotal)}</strong>
                        </td>
                      </tr>
                      {aberto && (
                        <tr className="detalhe">
                          <td colSpan={7}>
                            <table className="tabela">
                              <thead>
                                <tr>
                                  <th>Produto</th>
                                  <th className="num">Qtd.</th>
                                  <th className="num">Preço unit.</th>
                                  <th className="num">Subtotal</th>
                                </tr>
                              </thead>
                              <tbody>
                                {pedido.itens.map((item) => (
                                  <tr key={item.id}>
                                    <td>
                                      {item.produtoNome}
                                      <div className="texto-fraco">{item.produtoCodigo}</div>
                                    </td>
                                    <td className="num">{item.quantidade}</td>
                                    <td className="num">{formatarMoeda(item.precoPraticado)}</td>
                                    <td className="num">{formatarMoeda(item.subtotal)}</td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </td>
                        </tr>
                      )}
                    </Fragment>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </section>
  );
}
