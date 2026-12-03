import { useEffect, useState } from 'react'
import { api } from '../api'

const moeda = (v) => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

/** Tela do aluno: matricular-se e cancelar matrículas durante o período aberto. */
export default function Matriculas() {
  const [periodo, setPeriodo] = useState(null)
  const [disciplinas, setDisciplinas] = useState([])
  const [minhas, setMinhas] = useState([])
  const [erro, setErro] = useState('')

  const carregar = () => {
    api.get('/periodo').then(setPeriodo)
    api.get('/disciplinas').then(setDisciplinas)
    api.get('/matriculas').then(setMinhas)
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

  const contar = (tipo) => minhas.filter((m) => m.tipo === tipo).length
  const matriculado = (id) => minhas.some((m) => m.disciplinaId === id)

  return (
    <section>
      <h2>Matrículas {periodo && `- ${periodo.semestre}`}</h2>
      {periodo && (
        <p className={periodo.aberto ? 'aviso' : 'erro'}>
          Período de matrículas {periodo.aberto ? 'aberto' : 'fechado'}.
        </p>
      )}
      {erro && <p className="erro">{erro}</p>}

      <h3>Minhas matrículas</h3>
      <p>Obrigatórias: {contar('OBRIGATORIA')}/4 · Optativas: {contar('OPTATIVA')}/2</p>
      <table>
        <thead><tr><th>Disciplina</th><th>Tipo</th><th></th></tr></thead>
        <tbody>
          {minhas.map((m) => (
            <tr key={m.id}>
              <td>{m.disciplinaNome}</td>
              <td>{m.tipo === 'OBRIGATORIA' ? 'Obrigatória' : 'Optativa'}</td>
              <td>
                {periodo?.aberto && (
                  <button className="perigo" onClick={() => executar(() => api.del(`/matriculas/${m.id}`))}>Cancelar</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {minhas.length === 0 && <p>Você ainda não está matriculado em nenhuma disciplina.</p>}

      <h3>Disciplinas oferecidas</h3>
      <table>
        <thead><tr><th>Disciplina</th><th>Professor</th><th>Valor</th><th>Inscritos</th><th>Status</th><th></th></tr></thead>
        <tbody>
          {disciplinas.map((d) => (
            <tr key={d.id}>
              <td>{d.nome}</td>
              <td>{d.professorNome}</td>
              <td>{moeda(d.valor)}</td>
              <td>{d.inscritos}/60</td>
              <td><span className={`status ${d.status}`}>{d.status}</span></td>
              <td className="acoes">
                {periodo?.aberto && d.aceitaMatricula && !matriculado(d.id) && (
                  <>
                    <button onClick={() => executar(() => api.post('/matriculas', { disciplinaId: d.id, tipo: 'OBRIGATORIA' }))}>Obrigatória</button>
                    <button className="secundario" onClick={() => executar(() => api.post('/matriculas', { disciplinaId: d.id, tipo: 'OPTATIVA' }))}>Optativa</button>
                  </>
                )}
                {matriculado(d.id) && 'Matriculado'}
                {!d.aceitaMatricula && !matriculado(d.id) && 'Inscrições encerradas'}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
