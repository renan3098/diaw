import { useEffect, useState } from 'react'
import { api } from '../api'

/** Secretaria: cadastro de cursos (nome e créditos). */
export default function Cursos() {
  const [cursos, setCursos] = useState([])
  const [form, setForm] = useState({ nome: '', creditos: '' })
  const [erro, setErro] = useState('')

  const carregar = () => api.get('/cursos').then(setCursos)
  useEffect(() => { carregar() }, [])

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
      await api.post('/cursos', { nome: form.nome, creditos: Number(form.creditos) })
      setForm({ nome: '', creditos: '' })
    })
  }

  return (
    <section>
      <h2>Cursos</h2>
      <form className="cartao linha" onSubmit={salvar}>
        <input required placeholder="Nome do curso" value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} />
        <input required type="number" placeholder="Créditos" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} />
        <button type="submit">Cadastrar</button>
      </form>
      {erro && <p className="erro">{erro}</p>}
      <table>
        <thead><tr><th>Curso</th><th>Créditos</th><th></th></tr></thead>
        <tbody>
          {cursos.map((c) => (
            <tr key={c.id}>
              <td>{c.nome}</td>
              <td>{c.creditos}</td>
              <td><button className="perigo" onClick={() => executar(() => api.del(`/cursos/${c.id}`))}>Excluir</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
