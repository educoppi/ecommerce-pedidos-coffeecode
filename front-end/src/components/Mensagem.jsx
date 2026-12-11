import { useEffect, useRef } from 'react';
import { CircleCheck, X } from 'lucide-react';
import './Mensagem.css';

/* Caixa de aviso de erro ou sucesso. tipo: 'erro' | 'sucesso' */
export default function Mensagem({ tipo = 'erro', children, onFechar }) {
  const caixa = useRef(null);

  // Quando um novo aviso aparece, rola a página até ele (o formulário pode estar mais abaixo)
  useEffect(() => {
    if (children && caixa.current) {
      caixa.current.scrollIntoView({ block: 'nearest' });
    }
  }, [children]);

  if (!children) return null;
  return (
    <div ref={caixa} className={`mensagem mensagem-${tipo}`} role={tipo === 'erro' ? 'alert' : 'status'}>
      {tipo === 'sucesso' && <CircleCheck size={18} />}
      <span>{children}</span>
      {onFechar && (
        <button type="button" className="mensagem-fechar" onClick={onFechar} aria-label="Fechar aviso">
          <X size={16} />
        </button>
      )}
    </div>
  );
}
