/* Estado inicial do formulário de pagamento (usado no painel e na loja). */
export const PAGAMENTO_INICIAL = {
  tipo: 'PIX',
  tipoChavePix: 'EMAIL',
  chavePix: '',
  codigoDeBarras: '',
  dataDeVencimento: '',
  numeroCartao: '',
  bandeira: '',
  parcelas: '1',
  banco: '',
  conta: '',
  saldoDisponivel: '',
};

/* Envia ao Back-end apenas os campos da forma de pagamento escolhida. */
export function montarPagamento(p) {
  switch (p.tipo) {
    case 'PIX':
      return { tipo: p.tipo, tipoChavePix: p.tipoChavePix, chavePix: p.chavePix };
    case 'BOLETO':
      return { tipo: p.tipo, codigoDeBarras: p.codigoDeBarras, dataDeVencimento: p.dataDeVencimento };
    case 'CARTAO_CREDITO':
      return { tipo: p.tipo, numeroCartao: p.numeroCartao, bandeira: p.bandeira, parcelas: Number(p.parcelas) };
    case 'DEBITO_EM_CONTA':
      return { tipo: p.tipo, banco: p.banco, conta: p.conta, saldoDisponivel: Number(p.saldoDisponivel) };
    default:
      return { tipo: p.tipo };
  }
}
