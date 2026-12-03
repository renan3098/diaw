import { useEffect, useState } from 'react'
import { api } from '../api'
import { useAuth } from '../AuthContext'

const NOVA = { nome: '', valor: '', cursoId: '', professorId: '' }
const moeda = (v) => Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

/** Professor: vê as próprias disciplinas e os alunos. Secretaria: cadastra disciplinas e vê todas. */
export default function Disciplinas() {
  const { usuario, perfil } = useAuth()
  const secretaria = perfil === 'SECRETARIA'
  const [disciplinas, setDisciplinas] = useState([])
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [form, setForm] = useState(NOVA)
  const [aberta, setAberta] = useState(null) // { disciplina, alunos }
  const [erro, setErro] = useState('')

  const carregar = () => api.get('/disciplinas').then(setDisciplinas)

  useEffect(() => {
    carregar()
    if (secretaria) {
      api.get('/cursos').then(setCursos)
      api.get('/professores').then(setProfessores)
    }
  }, [secretaria])

  const executar = async (acao) => {
    setErro('')
    try {
      await acao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  const salvar = (e) => {
    e.preventDefault()
    executar(async () => {
      await api.post('/disciplinas', { ...form, valor: Number(form.valor) })
      setForm(NOVA)
    })
  }

  const verAlunos = async (d) => setAberta({ disciplina: d, alunos: await api.get(`/disciplinas/${d.id}/alunos`) })

  const lista = secretaria ? disciplinas : disciplinas.filter((d) => d.professorId === usuario.id)
  const campo = (nome) => ({ value: form[nome], onChange: (e) => setForm({ ...form, [nome]: e.target.value }) })

  return (
    <section>
      <h2>{secretaria ? 'Disciplinas' : 'Minhas disciplinas'}</h2>

      {secretaria && (
        <form className="cartao linha" onSubmit={salvar}>
          <input required placeholder="Nome" {...campo('nome')} />
          <input required type="number" placeholder="Valor (R$)" {...campo('valor')} />
          <select required {...campo('cursoId')}>
            <option value="">Curso</option>
            {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
          <select required {...campo('professorId')}>
            <option value="">Professor</option>
            {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
          </select>
          <button type="submit">Cadastrar</button>
        </form>
      )}

      {erro && <p className="erro">{erro}</p>}

      <table>
        <thead>
          <tr><th>Disciplina</th><th>Curso</th>{secretaria && <th>Professor</th>}<th>Valor</th><th>Inscritos</th><th>Status</th><th></th></tr>
        </thead>
        <tbody>
          {lista.map((d) => (
            <tr key={d.id}>
              <td>{d.nome}</td>
              <td>{d.cursoNome}</td>
              {secretaria && <td>{d.professorNome}</td>}
              <td>{moeda(d.valor)}</td>
              <td>{d.inscritos}/60</td>
              <td><span className={`status ${d.status}`}>{d.status}</span></td>
              <td className="acoes">
                <button className="secundario" onClick={() => verAlunos(d)}>Ver alunos</button>
                {secretaria && (
                  <button className="perigo" onClick={() => executar(() => api.del(`/disciplinas/${d.id}`))}>Excluir</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {aberta && (
        <div className="cartao">
          <h3>Alunos matriculados em {aberta.disciplina.nome}</h3>
          {aberta.alunos.length === 0 ? <p>Nenhum aluno matriculado.</p> : (
            <ul>
              {aberta.alunos.map((m) => (
                <li key={m.id}>{m.alunoNome} ({m.tipo === 'OBRIGATORIA' ? 'obrigatória' : 'optativa'})</li>
              ))}
            </ul>
          )}
          <button className="secundario" onClick={() => setAberta(null)}>Fechar</button>
        </div>
      )}
    </section>
  )
}
