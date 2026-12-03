import { useEffect, useState } from 'react'
import { api } from '../api'

const NOVO = { login: '', senha: '', nome: '', cursoId: '' }

/** Secretaria: cadastro de alunos e professores. */
export default function Usuarios() {
  const [alunos, setAlunos] = useState([])
  const [professores, setProfessores] = useState([])
  const [cursos, setCursos] = useState([])
  const [aluno, setAluno] = useState(NOVO)
  const [professor, setProfessor] = useState(NOVO)
  const [erro, setErro] = useState('')

  const carregar = () => {
    api.get('/alunos').then(setAlunos)
    api.get('/professores').then(setProfessores)
  }

  useEffect(() => {
    carregar()
    api.get('/cursos').then(setCursos)
  }, [])

  const executar = async (acao) => {
    setErro('')
    try {
      await acao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  const campos = (dados, setDados) => (nome) => ({
    value: dados[nome],
    onChange: (e) => setDados({ ...dados, [nome]: e.target.value }),
  })
  const campoAluno = campos(aluno, setAluno)
  const campoProfessor = campos(professor, setProfessor)

  return (
    <section>
      <h2>Alunos e professores</h2>
      {erro && <p className="erro">{erro}</p>}

      <h3>Alunos</h3>
      <form className="cartao linha" onSubmit={(e) => {
        e.preventDefault()
        executar(async () => { await api.post('/alunos', aluno); setAluno(NOVO) })
      }}>
        <input required placeholder="Nome" {...campoAluno('nome')} />
        <input required placeholder="Login" {...campoAluno('login')} />
        <input required type="password" placeholder="Senha" {...campoAluno('senha')} />
        <select required {...campoAluno('cursoId')}>
          <option value="">Curso</option>
          {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
        </select>
        <button type="submit">Cadastrar</button>
      </form>
      <table>
        <thead><tr><th>Nome</th><th>Login</th><th>Curso</th><th></th></tr></thead>
        <tbody>
          {alunos.map((a) => (
            <tr key={a.id}>
              <td>{a.nome}</td>
              <td>{a.login}</td>
              <td>{a.cursoNome}</td>
              <td><button className="perigo" onClick={() => executar(() => api.del(`/alunos/${a.id}`))}>Excluir</button></td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>Professores</h3>
      <form className="cartao linha" onSubmit={(e) => {
        e.preventDefault()
        executar(async () => { await api.post('/professores', professor); setProfessor(NOVO) })
      }}>
        <input required placeholder="Nome" {...campoProfessor('nome')} />
        <input required placeholder="Login" {...campoProfessor('login')} />
        <input required type="password" placeholder="Senha" {...campoProfessor('senha')} />
        <button type="submit">Cadastrar</button>
      </form>
      <table>
        <thead><tr><th>Nome</th><th>Login</th><th></th></tr></thead>
        <tbody>
          {professores.map((p) => (
            <tr key={p.id}>
              <td>{p.nome}</td>
              <td>{p.login}</td>
              <td><button className="perigo" onClick={() => executar(() => api.del(`/professores/${p.id}`))}>Excluir</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
