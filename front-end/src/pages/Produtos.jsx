import { useEffect, useState } from 'react';
import { Pencil, Trash } from 'lucide-react';
import Input from '../components/Input';
import Button from '../components/Button';
import Mensagem from '../components/Mensagem';
import { produtosApi } from '../services/api';
import { formatarMoeda } from '../utils/formatar';
import './paginas.css';

const FORM_VAZIO = { codigo: '', nome: '', descricao: '', preco: '', quantidadeEmEstoque: '' };

export default function Produtos() {
  const [produtos, setProdutos] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [form, setForm] = useState(FORM_VAZIO);
  const [editandoId, setEditandoId] = useState(null);
  const [salvando, setSalvando] = useState(false);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  useEffect(() => {
    produtosApi
      .listar()
      .then(setProdutos)
      .catch((e) => setErro(e.message))
      .finally(() => setCarregando(false));
  }, []);

  /* Recarrega a lista depois de cadastrar, editar ou excluir. */
  const carregar = async () => setProdutos(await produtosApi.listar());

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

    const dados = {
      codigo: form.codigo,
      nome: form.nome,
      descricao: form.descricao,
      preco: Number(form.preco),
      quantidadeEmEstoque: Number(form.quantidadeEmEstoque),
    };

    try {
      if (editandoId) {
        await produtosApi.atualizar(editandoId, dados);
        setSucesso(`Produto "${dados.nome}" atualizado.`);
      } else {
        await produtosApi.criar(dados);
        setSucesso(`Produto "${dados.nome}" cadastrado.`);
      }
      limparFormulario();
      await carregar();
    } catch (e) {
      setErro(e.message);
    } finally {
      setSalvando(false);
    }
  };

  const editar = (produto) => {
    setErro('');
    setSucesso('');
    setEditandoId(produto.id);
    setForm({
      codigo: produto.codigo,
      nome: produto.nome,
      descricao: produto.descricao,
      preco: String(produto.preco),
      quantidadeEmEstoque: String(produto.quantidadeEmEstoque),
    });
  };

  const excluir = async (produto) => {
    const confirmou = window.confirm(
      `Desativar o produto "${produto.nome}"?\nEle sai do catálogo, mas continua aparecendo nos pedidos antigos.`
    );
    if (!confirmou) return;

    setErro('');
    setSucesso('');
    try {
      await produtosApi.excluir(produto.id);
      if (editandoId === produto.id) limparFormulario();
      setSucesso(`Produto "${produto.nome}" desativado.`);
      await carregar();
    } catch (e) {
      setErro(e.message);
    }
  };

  return (
    <section>
      <header className="pagina-cabecalho">
        <div>
          <h1 className="pagina-titulo">Produtos</h1>
          <p className="pagina-subtitulo">Cadastre e mantenha o catálogo e o estoque.</p>
        </div>
      </header>

      <div className="pagina-mensagens">
        <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>
        <Mensagem tipo="sucesso" onFechar={() => setSucesso('')}>{sucesso}</Mensagem>
      </div>

      <div className="grade">
        <div className="card">
          <h2 className="card-titulo">{editandoId ? 'Editar produto' : 'Novo produto'}</h2>
          <form className="form" onSubmit={salvar}>
            <Input
              label="Código"
              id="produto-codigo"
              value={form.codigo}
              onChange={alterarCampo('codigo')}
              placeholder="Ex.: NB-01"
              disabled={Boolean(editandoId)}
              required
            />
            <Input
              label="Nome"
              id="produto-nome"
              value={form.nome}
              onChange={alterarCampo('nome')}
              placeholder="Ex.: Notebook Pro"
              required
            />
            <Input
              label="Descrição"
              id="produto-descricao"
              value={form.descricao}
              onChange={alterarCampo('descricao')}
              placeholder="Ex.: 16GB RAM, SSD 512GB"
              required
            />
            <div className="form-linha">
              <Input
                label="Preço (R$)"
                id="produto-preco"
                type="number"
                min="0.01"
                step="0.01"
                value={form.preco}
                onChange={alterarCampo('preco')}
                required
              />
              <Input
                label="Estoque"
                id="produto-estoque"
                type="number"
                min="0"
                step="1"
                value={form.quantidadeEmEstoque}
                onChange={alterarCampo('quantidadeEmEstoque')}
                required
              />
            </div>
            <div className="form-acoes">
              <Button isLoading={salvando}>{editandoId ? 'Salvar alterações' : 'Cadastrar produto'}</Button>
              {editandoId && (
                <button type="button" className="btn-secundario" onClick={limparFormulario}>
                  Cancelar
                </button>
              )}
            </div>
          </form>
        </div>

        <div className="card">
          <h2 className="card-titulo">Catálogo ({produtos.length})</h2>
          {carregando ? (
            <p className="vazio">Carregando produtos...</p>
          ) : produtos.length === 0 ? (
            <p className="vazio">Nenhum produto cadastrado ainda.</p>
          ) : (
            <div className="tabela-container">
              <table className="tabela">
                <thead>
                  <tr>
                    <th>Código</th>
                    <th>Produto</th>
                    <th className="num">Preço</th>
                    <th className="num">Estoque</th>
                    <th aria-label="Ações" />
                  </tr>
                </thead>
                <tbody>
                  {produtos.map((produto) => (
                    <tr key={produto.id}>
                      <td>{produto.codigo}</td>
                      <td>
                        {produto.nome}
                        <div className="texto-fraco">{produto.descricao}</div>
                      </td>
                      <td className="num">{formatarMoeda(produto.preco)}</td>
                      <td className="num">
                        {produto.quantidadeEmEstoque <= 3 ? (
                          <span className="badge badge-estoque-baixo">{produto.quantidadeEmEstoque}</span>
                        ) : (
                          produto.quantidadeEmEstoque
                        )}
                      </td>
                      <td>
                        <div className="acoes">
                          <button
                            type="button"
                            className="btn-icone"
                            onClick={() => editar(produto)}
                            title="Editar"
                            aria-label={`Editar ${produto.nome}`}
                          >
                            <Pencil size={16} />
                          </button>
                          <button
                            type="button"
                            className="btn-icone perigo"
                            onClick={() => excluir(produto)}
                            title="Desativar"
                            aria-label={`Desativar ${produto.nome}`}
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
