import { useState } from 'react';
import Button from '../components/Button';
import Mensagem from '../components/Mensagem';
import CamposCliente from '../components/CamposCliente';
import Identificacao from './Identificacao';
import { clientesApi } from '../services/api';

function DadosConta({ cliente, onAtualizar, onSair }) {
  const [form, setForm] = useState({
    nome: cliente.nome,
    documento: cliente.documento,
    email: cliente.email,
    telefone: cliente.telefone,
    endereco: cliente.endereco,
  });
  const [salvando, setSalvando] = useState(false);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  const salvar = async (e) => {
    e.preventDefault();
    setErro('');
    setSucesso('');
    setSalvando(true);
    try {
      onAtualizar(await clientesApi.atualizar(cliente.id, form));
      setSucesso('Seus dados foram atualizados.');
    } catch (e) {
      setErro(e.message);
    } finally {
      setSalvando(false);
    }
  };

  const excluirConta = async () => {
    if (!window.confirm('Excluir a sua conta? Essa ação não pode ser desfeita.')) return;
    setErro('');
    setSucesso('');
    try {
      await clientesApi.excluir(cliente.id);
      onSair();
    } catch (e) {
      setErro(e.message);
    }
  };

  return (
    <div className="card loja-card-estreito">
      <form className="form" onSubmit={salvar}>
        <h2 className="card-titulo" style={{ margin: 0 }}>Meus dados</h2>
        <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>
        <Mensagem tipo="sucesso" onFechar={() => setSucesso('')}>{sucesso}</Mensagem>
        <CamposCliente
          form={form}
          onAlterar={(campo, valor) => setForm((atual) => ({ ...atual, [campo]: valor }))}
          prefixoId="minha-conta"
        />
        <Button isLoading={salvando}>Salvar alterações</Button>
        <div className="form-acoes loja-conta-acoes">
          <button type="button" className="btn-secundario" onClick={onSair}>
            Sair da conta
          </button>
          <button type="button" className="btn-perigo" onClick={excluirConta}>
            Excluir minha conta
          </button>
        </div>
      </form>
    </div>
  );
}

export default function MinhaConta({ cliente, onEntrar, onAtualizar, onSair }) {
  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">{cliente ? 'Minha conta' : 'Entrar'}</h1>
          <p className="pagina-subtitulo">
            {cliente ? 'Mantenha seus dados de entrega atualizados.' : 'Entre com o seu CPF ou crie uma conta.'}
          </p>
        </div>
      </header>
      {cliente ? (
        <DadosConta key={cliente.id} cliente={cliente} onAtualizar={onAtualizar} onSair={onSair} />
      ) : (
        <div className="card loja-card-estreito">
          <Identificacao onEntrar={onEntrar} />
        </div>
      )}
    </section>
  );
}
