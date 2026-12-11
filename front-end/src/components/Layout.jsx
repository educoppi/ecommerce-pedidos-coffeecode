import { ClipboardList, Coffee, Package, ShoppingCart, Store, Users } from 'lucide-react';
import './Layout.css';

const MENU = [
  { id: 'novo-pedido', rotulo: 'Novo pedido', icone: ShoppingCart },
  { id: 'pedidos', rotulo: 'Pedidos', icone: ClipboardList },
  { id: 'produtos', rotulo: 'Produtos', icone: Package },
  { id: 'clientes', rotulo: 'Clientes', icone: Users },
];

export default function Layout({ paginaAtual, onNavegar, children }) {
  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="sidebar-marca">
          <span className="sidebar-logo">
            <Coffee size={22} />
          </span>
          <div>
            <strong>CoffeeCode</strong>
            <small>Gestão de Pedidos</small>
          </div>
        </div>

        <nav className="sidebar-menu">
          {MENU.map(({ id, rotulo, icone: Icone }) => (
            <button
              key={id}
              type="button"
              className={`sidebar-item ${paginaAtual === id ? 'ativo' : ''}`}
              onClick={() => onNavegar(id)}
              aria-current={paginaAtual === id ? 'page' : undefined}
            >
              <Icone size={18} />
              {rotulo}
            </button>
          ))}
        </nav>

        <a className="sidebar-loja" href="#/loja">
          <Store size={18} />
          Abrir loja
        </a>
      </aside>

      <main className="conteudo">{children}</main>
    </div>
  );
}
