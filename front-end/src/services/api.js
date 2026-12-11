/*
  Camada de integração com o Back-end (Spring Boot).
  Em desenvolvimento, o Vite encaminha /api para http://localhost:8080 (ver vite.config.js).
*/
const BASE_URL = import.meta.env.VITE_API_URL ?? '/api';

async function requisitar(caminho, { method = 'GET', body } = {}) {
  let resposta;
  try {
    resposta = await fetch(`${BASE_URL}${caminho}`, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new Error('Não foi possível conectar ao servidor. Verifique se o Back-end está rodando.');
  }

  if (resposta.status === 204) {
    return null;
  }

  const dados = await resposta.json().catch(() => null);

  if (!resposta.ok) {
    // O Back-end devolve { status, erro, mensagem, dataHora } nos erros de negócio
    if (dados?.mensagem) {
      throw new Error(dados.mensagem);
    }
    if (resposta.status >= 500) {
      throw new Error('Erro no servidor. Verifique se o Back-end está rodando na porta 8080.');
    }
    throw new Error(`Erro ${resposta.status} ao chamar a API.`);
  }

  return dados;
}

export const produtosApi = {
  listar: () => requisitar('/produtos'),
  buscar: (id) => requisitar(`/produtos/${id}`),
  criar: (produto) => requisitar('/produtos', { method: 'POST', body: produto }),
  atualizar: (id, produto) => requisitar(`/produtos/${id}`, { method: 'PUT', body: produto }),
  excluir: (id) => requisitar(`/produtos/${id}`, { method: 'DELETE' }),
};

export const clientesApi = {
  listar: () => requisitar('/clientes'),
  buscar: (id) => requisitar(`/clientes/${id}`),
  buscarPorDocumento: (documento) => requisitar(`/clientes/documento/${encodeURIComponent(documento.trim())}`),
  criar: (cliente) => requisitar('/clientes', { method: 'POST', body: cliente }),
  atualizar: (id, cliente) => requisitar(`/clientes/${id}`, { method: 'PUT', body: cliente }),
  excluir: (id) => requisitar(`/clientes/${id}`, { method: 'DELETE' }),
};

export const pedidosApi = {
  listar: (clienteId) => requisitar(clienteId ? `/pedidos?clienteId=${clienteId}` : '/pedidos'),
  buscar: (id) => requisitar(`/pedidos/${id}`),
  criar: (pedido) => requisitar('/pedidos', { method: 'POST', body: pedido }),
};
