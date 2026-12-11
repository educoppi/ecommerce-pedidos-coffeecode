import Input from './Input';

/* Campos do cadastro de cliente (usados no painel e na loja). onAlterar(campo, valor). */
export default function CamposCliente({ form, onAlterar, prefixoId = 'cliente' }) {
  const alterar = (campo) => (e) => onAlterar(campo, e.target.value);

  return (
    <>
      <Input label="Nome" id={`${prefixoId}-nome`} value={form.nome} onChange={alterar('nome')} required />
      <Input
        label="CPF / Documento"
        id={`${prefixoId}-documento`}
        value={form.documento}
        onChange={alterar('documento')}
        placeholder="Somente números, 11 dígitos"
        required
      />
      <Input
        label="E-mail"
        id={`${prefixoId}-email`}
        type="email"
        value={form.email}
        onChange={alterar('email')}
        placeholder="cliente@email.com"
        required
      />
      <Input
        label="Telefone"
        id={`${prefixoId}-telefone`}
        value={form.telefone}
        onChange={alterar('telefone')}
        placeholder="(11) 99999-9999"
        required
      />
      <Input
        label="Endereço"
        id={`${prefixoId}-endereco`}
        value={form.endereco}
        onChange={alterar('endereco')}
        placeholder="Rua, número, cidade"
        required
      />
    </>
  );
}
