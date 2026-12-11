# Front-end — CoffeeCode Gestão de Pedidos

Interface em React + Vite que consome a API REST do Back-end (Spring Boot).

## Telas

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
├── components/   # Button, Input, Select, Mensagem, Layout (menu lateral)
├── hooks/        # useLoginForm (da tela de Login, fora de uso por enquanto)
├── pages/        # NovoPedido, Pedidos, Produtos, Clientes (+ Login, fora de uso)
├── services/     # api.js — todas as chamadas ao Back-end
└── utils/        # formatação de moeda e data
```
