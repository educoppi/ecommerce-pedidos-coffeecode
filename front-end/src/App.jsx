import { useState } from 'react';
import Layout from './components/Layout';
import NovoPedido from './pages/NovoPedido';
import Pedidos from './pages/Pedidos';
import Produtos from './pages/Produtos';
import Clientes from './pages/Clientes';
import Loja from './loja/Loja';
import useHash from './hooks/useHash';

function App() {
  const hash = useHash();
  const [pagina, setPagina] = useState('novo-pedido');

  // Loja do cliente: #/loja, #/loja/carrinho, #/loja/pedidos, #/loja/conta
  if (hash.startsWith('#/loja')) {
    const secao = hash.replace(/^#\/loja\/?/, '').split('/')[0];
    return <Loja secao={secao} />;
  }

  // Painel administrativo
  return (
    <Layout paginaAtual={pagina} onNavegar={setPagina}>
      {pagina === 'novo-pedido' && <NovoPedido onNavegar={setPagina} />}
      {pagina === 'pedidos' && <Pedidos />}
      {pagina === 'produtos' && <Produtos />}
      {pagina === 'clientes' && <Clientes />}
    </Layout>
  );
}

export default App;
