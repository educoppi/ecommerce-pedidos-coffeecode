import { useEffect, useState } from 'react';
import { Pencil, Trash } from 'lucide-react';
import Input from '../components/Input';
import Button from '../components/Button';
import Mensagem from '../components/Mensagem';
import { clientesApi } from '../services/api';
import './paginas.css';

const FORM_VAZIO = { nome: '', documento: '', email: '', telefone: '', endereco: '' };

export default function Clientes() {
  const [clientes, setClientes] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [form, setForm] = useState(FORM_VAZIO);
  const [editandoId, setEditandoId] = useState(null);
  const [salvando, setSalvando] = useState(false);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  useEffect(() => {
    clientesApi
      .listar()
      .then(setClientes)
      .catch((e) => setErro(e.message))
      .finally(() => setCarregando(false));
  }, []);

  /* Recarrega a lista depois de cadastrar, editar ou excluir. */
  const carregar = async () => setClientes(await clientesApi.listar());

  const alterarCampo = (campo) => (e) => setForm((atual) => ({ ...atual, [campo]: e.target.value }));

  const limparFormulario = () => {
    setForm(FORM_VAZIO);
    setEditandoId(null);
  };

  const salvar = async (e) => {
    e.preventDefault();
    setErro('');
    setSucesso('');
    setSalvando(true);
    try {
      if (editandoId) {
        await clientesApi.atualizar(editandoId, form);
        setSucesso(`Cliente "${form.nome}" atualizado.`);
      } else {
        await clientesApi.criar(form);
        setSucesso(`Cliente "${form.nome}" cadastrado.`);
      }
      limparFormulario();
      await carregar();
    } catch (e) {
      setErro(e.message);
    } finally {
      setSalvando(false);
    }
  };

  const editar = (cliente) => {
    setErro('');
    setSucesso('');
    setEditandoId(cliente.id);
    setForm({
      nome: cliente.nome,
      documento: cliente.documento,
      email: cliente.email,
      telefone: cliente.telefone,
      endereco: cliente.endereco,
    });
  };

  const excluir = async (cliente) => {
    if (!window.confirm(`Excluir o cliente "${cliente.nome}"? Essa ação não pode ser desfeita.`)) return;

    setErro('');
    setSucesso('');
    try {
      await clientesApi.excluir(cliente.id);
      if (editandoId === cliente.id) limparFormulario();
      setSucesso(`Cliente "${cliente.nome}" excluído.`);
      await carregar();
    } catch (e) {
      setErro(e.message);
    }
  };

  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">Clientes</h1>
          <p className="pagina-subtitulo">Cadastre os clientes que fazem pedidos.</p>
        </div>
      </header>

      <div className="pagina-mensagens">
        <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>
        <Mensagem tipo="sucesso" onFechar={() => setSucesso('')}>{sucesso}</Mensagem>
      </div>

      <div className="grade">
        <div className="card">
          <h2 className="card-titulo">{editandoId ? 'Editar cliente' : 'Novo cliente'}</h2>
          <form className="form" onSubmit={salvar}>
            <Input label="Nome" id="cliente-nome" value={form.nome} onChange={alterarCampo('nome')} required />
            <Input
              label="CPF / Documento"
              id="cliente-documento"
              value={form.documento}
              onChange={alterarCampo('documento')}
              placeholder="Somente números, 11 dígitos"
              required
            />
            <Input
              label="E-mail"
              id="cliente-email"
              type="email"
              value={form.email}
              onChange={alterarCampo('email')}
              placeholder="cliente@email.com"
              required
            />
            <Input
              label="Telefone"
              id="cliente-telefone"
              value={form.telefone}
              onChange={alterarCampo('telefone')}
              placeholder="(11) 99999-9999"
              required
            />
            <Input
              label="Endereço"
              id="cliente-endereco"
              value={form.endereco}
              onChange={alterarCampo('endereco')}
              placeholder="Rua, número, cidade"
              required
            />
            <div className="form-acoes">
              <Button isLoading={salvando}>{editandoId ? 'Salvar alterações' : 'Cadastrar cliente'}</Button>
              {editandoId && (
                <button type="button" className="btn-secundario" onClick={limparFormulario}>
                  Cancelar
                </button>
              )}
            </div>
          </form>
        </div>

        <div className="card">
          <h2 className="card-titulo">Clientes cadastrados ({clientes.length})</h2>
          {carregando ? (
            <p className="vazio">Carregando clientes...</p>
          ) : clientes.length === 0 ? (
            <p className="vazio">Nenhum cliente cadastrado ainda.</p>
          ) : (
            <div className="tabela-container">
              <table className="tabela">
                <thead>
                  <tr>
                    <th>Nome</th>
                    <th>Documento</th>
                    <th>Contato</th>
                    <th aria-label="Ações" />
                  </tr>
                </thead>
                <tbody>
                  {clientes.map((cliente) => (
                    <tr key={cliente.id}>
                      <td>
                        {cliente.nome}
                        <div className="texto-fraco">{cliente.endereco}</div>
                      </td>
                      <td>{cliente.documento}</td>
                      <td>
                        {cliente.email}
                        <div className="texto-fraco">{cliente.telefone}</div>
                      </td>
                      <td>
                        <div className="acoes">
                          <button
                            type="button"
                            className="btn-icone"
                            onClick={() => editar(cliente)}
                            title="Editar"
                            aria-label={`Editar ${cliente.nome}`}
                          >
                            <Pencil size={16} />
                          </button>
                          <button
                            type="button"
                            className="btn-icone perigo"
                            onClick={() => excluir(cliente)}
                            title="Excluir"
                            aria-label={`Excluir ${cliente.nome}`}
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
    </section>
  );
}
