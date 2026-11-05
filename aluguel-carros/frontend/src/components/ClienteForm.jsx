import { useState } from 'react'

const VAZIO = { login: '', senha: '', nome: '', endereco: '', rg: '', cpf: '', profissao: '', rendimentos: [] }

/** Formulário de cliente, usado no cadastro e em "Meu cadastro". */
export default function ClienteForm({ inicial, edicao = false, textoBotao, onSalvar }) {
  const [dados, setDados] = useState({ ...VAZIO, ...inicial, senha: '' })
  const [erro, setErro] = useState('')

  const campo = (nome) => ({
    value: dados[nome] ?? '',
    onChange: (e) => setDados({ ...dados, [nome]: e.target.value }),
  })

  const mudarRendimento = (i, nome, valor) => {
    const rendimentos = [...dados.rendimentos]
    rendimentos[i] = { ...rendimentos[i], [nome]: valor }
    setDados({ ...dados, rendimentos })
  }

  const enviar = async (e) => {
    e.preventDefault()
    setErro('')
    try {
      await onSalvar(dados)
    } catch (err) {
      setErro(err.message)
    }
  }

  return (
    <form className="formulario" onSubmit={enviar}>
      <label>Login<input required disabled={edicao} {...campo('login')} /></label>
      <label>Senha{edicao && ' (deixe em branco para manter)'}<input type="password" required={!edicao} {...campo('senha')} /></label>
      <label>Nome<input required {...campo('nome')} /></label>
      <label>RG<input required {...campo('rg')} /></label>
      <label>CPF<input required {...campo('cpf')} /></label>
      <label>Endereço<input {...campo('endereco')} /></label>
      <label>Profissão<input {...campo('profissao')} /></label>

      <p><strong>Rendimentos</strong> (máximo 3)</p>
      {dados.rendimentos.map((r, i) => (
        <div className="linha" key={i}>
          <input required placeholder="Empregador" value={r.entidadeEmpregadora}
                 onChange={(e) => mudarRendimento(i, 'entidadeEmpregadora', e.target.value)} />
          <input required type="number" placeholder="Valor" value={r.valor}
                 onChange={(e) => mudarRendimento(i, 'valor', e.target.value)} />
          <button type="button" className="secundario"
                  onClick={() => setDados({ ...dados, rendimentos: dados.rendimentos.filter((_, j) => j !== i) })}>
            Remover
          </button>
        </div>
      ))}
      {dados.rendimentos.length < 3 && (
        <button type="button" className="secundario"
                onClick={() => setDados({ ...dados, rendimentos: [...dados.rendimentos, { entidadeEmpregadora: '', valor: '' }] })}>
          + Rendimento
        </button>
      )}

      {erro && <p className="erro">{erro}</p>}
      <button type="submit">{textoBotao}</button>
    </form>
  )
}
