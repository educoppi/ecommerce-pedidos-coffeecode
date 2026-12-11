import { useState } from 'react';
import Input from '../components/Input';
import Button from '../components/Button';
import Mensagem from '../components/Mensagem';
import CamposCliente from '../components/CamposCliente';
import { clientesApi } from '../services/api';
import { CLIENTE_VAZIO } from '../utils/cliente';

/*
  O cliente se identifica pelo CPF (se já tem cadastro) ou cria uma conta.
  Obs.: o Back-end ainda não tem senha/autenticação, então o CPF basta para entrar.
*/
export default function Identificacao({ onEntrar, descricao }) {
  const [modo, setModo] = useState('entrar');
  const [documento, setDocumento] = useState('');
  const [form, setForm] = useState(CLIENTE_VAZIO);
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState('');

  const trocarModo = (novo) => {
    setModo(novo);
    setErro('');
  };

  const entrar = async (e) => {
    e.preventDefault();
    setErro('');
    if (!documento.trim()) {
      setErro('Informe o seu CPF.');
      return;
    }
    setEnviando(true);
    try {
      onEntrar(await clientesApi.buscarPorDocumento(documento));
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  };

  const criarConta = async (e) => {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      onEntrar(await clientesApi.criar(form));
    } catch (e) {
      setErro(e.message);
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="form">
      {descricao && <p className="pagina-subtitulo" style={{ margin: 0 }}>{descricao}</p>}

      <div className="segmentos" role="tablist" aria-label="Identificação">
        <button
          type="button"
          role="tab"
          aria-selected={modo === 'entrar'}
          className={modo === 'entrar' ? 'ativo' : ''}
          onClick={() => trocarModo('entrar')}
        >
          Já sou cliente
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={modo === 'criar'}
          className={modo === 'criar' ? 'ativo' : ''}
          onClick={() => trocarModo('criar')}
        >
          Criar conta
        </button>
      </div>

      <Mensagem tipo="erro" onFechar={() => setErro('')}>{erro}</Mensagem>

      {modo === 'entrar' ? (
        <form className="form" onSubmit={entrar}>
          <Input
            label="CPF"
            id="loja-entrar-cpf"
            value={documento}
            onChange={(e) => setDocumento(e.target.value)}
            placeholder="Somente números"
            autoComplete="off"
          />
          <Button isLoading={enviando}>Entrar</Button>
        </form>
      ) : (
        <form className="form" onSubmit={criarConta}>
          <CamposCliente
            form={form}
            onAlterar={(campo, valor) => setForm((atual) => ({ ...atual, [campo]: valor }))}
            prefixoId="loja-conta"
          />
          <Button isLoading={enviando}>Criar conta</Button>
        </form>
      )}
    </div>
  );
}
