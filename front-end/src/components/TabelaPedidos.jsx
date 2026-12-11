import { Fragment, useState } from 'react';
import { ChevronDown, ChevronRight } from 'lucide-react';
import { formatarData, formatarMoeda } from '../utils/formatar';

/* Tabela de pedidos com os itens de cada pedido expansíveis (usada no painel e na loja). */
export default function TabelaPedidos({ pedidos, mostrarCliente = true }) {
  const [abertoId, setAbertoId] = useState(null);
  const alternar = (id) => setAbertoId((atual) => (atual === id ? null : id));
  const colunas = mostrarCliente ? 7 : 6;

  return (
    <div className="tabela-container">
      <table className="tabela">
        <thead>
          <tr>
            <th aria-label="Expandir" />
            <th>Número</th>
            {mostrarCliente && <th>Cliente</th>}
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
                <tr className="linha-clicavel" onClick={() => alternar(pedido.id)}>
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
                  {mostrarCliente && <td>{pedido.clienteNome}</td>}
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
                    <td colSpan={colunas}>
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
  );
}
