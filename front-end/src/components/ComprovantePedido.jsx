import Mensagem from './Mensagem';
import { formatarMoeda } from '../utils/formatar';

/* Resumo do pedido recém-criado, com o comprovante do pagamento. children = botões de ação. */
export default function ComprovantePedido({ pedido, children }) {
  return (
    <div className="card comprovante" style={{ maxWidth: 560 }}>
      <Mensagem tipo="sucesso">
        Pedido {pedido.numero} criado para {pedido.clienteNome}.
      </Mensagem>
      <dl>
        <dt>Número</dt>
        <dd>{pedido.numero}</dd>
        <dt>Situação</dt>
        <dd>
          <span className="badge badge-pago">{pedido.situacao}</span>
        </dd>
        <dt>Itens</dt>
        <dd>
          {pedido.itens.map((item) => (
            <div key={item.id}>
              {item.quantidade}x {item.produtoNome} — {formatarMoeda(item.subtotal)}
            </div>
          ))}
        </dd>
        <dt>Total</dt>
        <dd>{formatarMoeda(pedido.valorTotal)}</dd>
        <dt>Pagamento</dt>
        <dd>{pedido.formaPagamento}</dd>
        <dt>Comprovante</dt>
        <dd>{pedido.comprovante}</dd>
      </dl>
      {children && (
        <div className="form-acoes" style={{ marginTop: 8 }}>
          {children}
        </div>
      )}
    </div>
  );
}
