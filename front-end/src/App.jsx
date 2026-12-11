import { useState } from 'react';
import Layout from './components/Layout';
import NovoPedido from './pages/NovoPedido';
import Pedidos from './pages/Pedidos';
import Produtos from './pages/Produtos';
import Clientes from './pages/Clientes';

function App() {
  const [pagina, setPagina] = useState('novo-pedido');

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
