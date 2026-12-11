const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

export function formatarMoeda(valor) {
  return moeda.format(Number(valor ?? 0));
}

/* Converte "2026-12-10" (LocalDate do Java) em "10/12/2026" sem problemas de fuso horário. */
export function formatarData(data) {
  if (!data) return '';
  const [ano, mes, dia] = data.split('-');
  return `${dia}/${mes}/${ano}`;
}

/* Data de hoje no fuso local, no formato "aaaa-mm-dd" usado pelos campos de data. */
export function hojeISO() {
  const agora = new Date();
  agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
  return agora.toISOString().slice(0, 10);
}
