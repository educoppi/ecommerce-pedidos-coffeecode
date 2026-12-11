import { useEffect, useState } from 'react';
import Mensagem from '../components/Mensagem';
import TabelaPedidos from '../components/TabelaPedidos';
import Identificacao from './Identificacao';
import { pedidosApi } from '../services/api';

function ListaPedidos({ clienteId }) {
  const [pedidos, setPedidos] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');

  useEffect(() => {
    pedidosApi
      .listar(clienteId)
      .then(setPedidos)
      .catch((e) => setErro(e.message))
      .finally(() => setCarregando(false));
  }, [clienteId]);

  return (
    <>
      <div className="pagina-mensagens">
        <Mensagem tipo="erro">{erro}</Mensagem>
      </div>
      <div className="card">
        {carregando ? (
          <p className="vazio">Carregando seus pedidos...</p>
        ) : pedidos.length === 0 ? (
          <p className="vazio">
            Você ainda não fez nenhum pedido. <a href="#/loja">Ver produtos</a>
          </p>
        ) : (
          <TabelaPedidos pedidos={pedidos} mostrarCliente={false} />
        )}
      </div>
    </>
  );
}

export default function MeusPedidos({ cliente, onEntrar }) {
  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">Meus pedidos</h1>
          <p className="pagina-subtitulo">
            {cliente ? 'Clique em um pedido para ver os itens.' : 'Entre com o seu CPF para ver seus pedidos.'}
          </p>
        </div>
      </header>
      {cliente ? (
        <ListaPedidos key={cliente.id} clienteId={cliente.id} />
      ) : (
        <div className="card loja-card-estreito">
          <Identificacao onEntrar={onEntrar} />
        </div>
      )}
    </section>
  );
}
