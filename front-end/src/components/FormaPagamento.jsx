import Input from './Input';
import Select from './Select';
import { formatarMoeda, hojeISO } from '../utils/formatar';

/*
  Campos da forma de pagamento (PIX, Boleto, Cartão ou Débito).
  onAlterar(campo, valor) é chamado a cada mudança; total é usado para mostrar o valor das parcelas.
*/
export default function FormaPagamento({ pagamento, onAlterar, total = 0 }) {
  const alterar = (campo) => (e) => onAlterar(campo, e.target.value);

  return (
    <>
      <Select label="Forma de pagamento" id="pagamento-tipo" value={pagamento.tipo} onChange={alterar('tipo')}>
        <option value="PIX">PIX</option>
        <option value="BOLETO">Boleto</option>
        <option value="CARTAO_CREDITO">Cartão de crédito</option>
        <option value="DEBITO_EM_CONTA">Débito em conta</option>
      </Select>

      {pagamento.tipo === 'PIX' && (
        <>
          <Select label="Tipo de chave" id="pix-tipo" value={pagamento.tipoChavePix} onChange={alterar('tipoChavePix')}>
            <option value="EMAIL">E-mail</option>
            <option value="CPF">CPF</option>
            <option value="TELEFONE">Telefone</option>
            <option value="ALEATORIA">Chave aleatória</option>
          </Select>
          <Input label="Chave PIX" id="pix-chave" value={pagamento.chavePix} onChange={alterar('chavePix')} required />
        </>
      )}

      {pagamento.tipo === 'BOLETO' && (
        <>
          <Input
            label="Código de barras"
            id="boleto-codigo"
            value={pagamento.codigoDeBarras}
            onChange={alterar('codigoDeBarras')}
            required
          />
          <Input
            label="Vencimento"
            id="boleto-vencimento"
            type="date"
            min={hojeISO()}
            value={pagamento.dataDeVencimento}
            onChange={alterar('dataDeVencimento')}
            required
          />
        </>
      )}

      {pagamento.tipo === 'CARTAO_CREDITO' && (
        <>
          <Input
            label="Número do cartão"
            id="cartao-numero"
            inputMode="numeric"
            autoComplete="off"
            value={pagamento.numeroCartao}
            onChange={alterar('numeroCartao')}
            placeholder="Somente para simulação"
            required
          />
          <div className="form-linha">
            <Input
              label="Bandeira"
              id="cartao-bandeira"
              value={pagamento.bandeira}
              onChange={alterar('bandeira')}
              placeholder="Ex.: VISA"
              required
            />
            <Select label="Parcelas" id="cartao-parcelas" value={pagamento.parcelas} onChange={alterar('parcelas')}>
              {Array.from({ length: 12 }, (_, i) => i + 1).map((n) => (
                <option key={n} value={n}>
                  {n}x {total > 0 ? `de ${formatarMoeda(total / n)}` : ''}
                </option>
              ))}
            </Select>
          </div>
        </>
      )}

      {pagamento.tipo === 'DEBITO_EM_CONTA' && (
        <>
          <div className="form-linha">
            <Input label="Banco" id="debito-banco" value={pagamento.banco} onChange={alterar('banco')} required />
            <Input label="Conta" id="debito-conta" value={pagamento.conta} onChange={alterar('conta')} required />
          </div>
          <Input
            label="Saldo disponível (R$)"
            id="debito-saldo"
            type="number"
            min="0"
            step="0.01"
            value={pagamento.saldoDisponivel}
            onChange={alterar('saldoDisponivel')}
            required
          />
        </>
      )}
    </>
  );
}
