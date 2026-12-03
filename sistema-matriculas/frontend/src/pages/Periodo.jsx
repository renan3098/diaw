import { useEffect, useState } from 'react'
import { api } from '../api'

const moeda = (v) => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

/** Secretaria: abre/encerra o período de matrículas e vê as notificações enviadas ao sistema de cobranças. */
export default function Periodo() {
  const [periodo, setPeriodo] = useState(null)
  const [cobrancas, setCobrancas] = useState([])
  const [semestre, setSemestre] = useState('')
  const [erro, setErro] = useState('')

  const carregar = () => {
    api.get('/periodo').then(setPeriodo)
    api.get('/cobrancas').then(setCobrancas)
  }
  useEffect(carregar, [])

  const executar = async (acao) => {
    setErro('')
    try {
      await acao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  if (!periodo) return null

  return (
    <section>
      <h2>Período de matrículas</h2>
      {erro && <p className="erro">{erro}</p>}

      <div className="cartao">
        <p>Semestre <strong>{periodo.semestre}</strong>: período <strong>{periodo.aberto ? 'ABERTO' : 'FECHADO'}</strong></p>
        {periodo.aberto ? (
          <>
            <p>Ao encerrar, disciplinas com pelo menos 3 alunos ficam ativas e as demais são canceladas.</p>
            <button className="perigo" onClick={() => executar(() => api.post('/periodo/encerrar'))}>Encerrar matrículas</button>
          </>
        ) : (
          <form className="linha" onSubmit={(e) => {
            e.preventDefault()
            executar(async () => { await api.post('/periodo/abrir', { semestre }); setSemestre('') })
          }}>
            <input required placeholder="Semestre (ex.: 2027/2)" value={semestre} onChange={(e) => setSemestre(e.target.value)} />
            <button type="submit">Abrir matrículas</button>
          </form>
        )}
      </div>

      <h3>Notificações ao sistema de cobranças ({periodo.semestre})</h3>
      <table>
        <thead><tr><th>Aluno</th><th>Disciplinas cobradas</th><th>Valor total</th><th>Notificado em</th></tr></thead>
        <tbody>
          {cobrancas.map((c) => (
            <tr key={c.id}>
              <td>{c.alunoNome}</td>
              <td>{c.quantidadeDisciplinas}</td>
              <td>{moeda(c.valorTotal)}</td>
              <td>{new Date(c.notificadoEm).toLocaleString('pt-BR')}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {cobrancas.length === 0 && <p>Nenhuma notificação enviada neste semestre.</p>}
    </section>
  )
}
