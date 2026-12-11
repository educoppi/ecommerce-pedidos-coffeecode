# Front-end — CoffeeCode Gestão de Pedidos

Interface em React + Vite que consome a API REST do Back-end (Spring Boot).

O sistema tem duas áreas:

## Loja do cliente — http://localhost:5173/#/loja

Aberta pelo botão **Abrir loja** no menu do painel. O cliente consegue:

- **Produtos** — ver a vitrine, buscar produtos e adicioná-los ao carrinho.
- **Carrinho** — alterar quantidades, remover itens e finalizar a compra (PIX, Boleto, Cartão ou Débito).
- **Entrar / Criar conta** — identificar-se pelo CPF ou se cadastrar (o Back-end ainda não tem senha).
- **Meus pedidos** — histórico das próprias compras, com os itens de cada pedido.
- **Minha conta** — atualizar os dados, sair ou excluir a conta.

O carrinho e o cliente identificado ficam salvos no navegador (localStorage).

## Painel administrativo — http://localhost:5173

- **Novo pedido** (tela inicial) — escolhe o cliente, adiciona produtos ao carrinho e finaliza com PIX, Boleto, Cartão de Crédito ou Débito em Conta.
- **Pedidos** — histórico com filtro por cliente; clique em um pedido para ver os itens.
- **Produtos** — cadastro, edição e desativação (exclusão lógica) de produtos.
- **Clientes** — cadastro, edição e exclusão de clientes.

## Como rodar

1. Suba o Back-end (porta 8080) — veja o README da raiz.
2. Na pasta `front-end`:

```bash
npm install
npm run dev
```

3. Acesse http://localhost:5173

O Vite encaminha as chamadas `/api` para `http://localhost:8080` (ver `vite.config.js`).
Se o Back-end estiver em outra porta, rode com a variável `BACKEND_URL`, por exemplo:

```powershell
$env:BACKEND_URL="http://localhost:8081"; npm run dev
```

## Estrutura

```
src/
├── components/   # Button, Input, Select, Mensagem, Layout (menu lateral),
│                 # FormaPagamento, TabelaPedidos, CamposCliente, ComprovantePedido
├── hooks/        # useHash (rotas da loja) e useLoginForm (Login, fora de uso por enquanto)
├── loja/         # Loja do cliente: Vitrine, Carrinho, MeusPedidos, MinhaConta, Identificacao
├── pages/        # Painel: NovoPedido, Pedidos, Produtos, Clientes (+ Login, fora de uso)
├── services/     # api.js — todas as chamadas ao Back-end
└── utils/        # formatação, dados de pagamento e de cliente
```
