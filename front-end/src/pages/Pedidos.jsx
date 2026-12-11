import { useEffect, useState } from 'react';
import Select from '../components/Select';
import Mensagem from '../components/Mensagem';
import TabelaPedidos from '../components/TabelaPedidos';
import { clientesApi, pedidosApi } from '../services/api';
import './paginas.css';

export default function Pedidos() {
  const [pedidos, setPedidos] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [clienteId, setClienteId] = useState('');
  const [carregando, setCarregando] = useState(true);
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
          <TabelaPedidos pedidos={pedidos} />
        )}
      </div>
    </section>
  );
}
