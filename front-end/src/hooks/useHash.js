import { useSyncExternalStore } from 'react';

function assinar(aoMudar) {
  window.addEventListener('hashchange', aoMudar);
  return () => window.removeEventListener('hashchange', aoMudar);
}

const lerHash = () => window.location.hash;

/* Devolve o trecho da URL depois do "#" (ex.: "#/loja/carrinho") e atualiza quando ele muda. */
export default function useHash() {
  return useSyncExternalStore(assinar, lerHash);
}
