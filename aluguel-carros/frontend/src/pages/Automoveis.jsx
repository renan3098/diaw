import { useEffect, useState } from 'react'
import { api } from '../api'
import { useAuth } from '../AuthContext'

const NOVO = { matricula: '', ano: '', marca: '', modelo: '', placa: '' }

export default function Automoveis() {
  const { usuario } = useAuth()
  const [automoveis, setAutomoveis] = useState([])
  const [form, setForm] = useState(NOVO)
  const [erro, setErro] = useState('')

  const carregar = () => api.get('/automoveis').then(setAutomoveis).catch((e) => setErro(e.message))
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
      await api.post('/automoveis', { ...form, ano: Number(form.ano) })
      setForm(NOVO)
    })
  }

  const campo = (nome) => ({ value: form[nome], onChange: (e) => setForm({ ...form, [nome]: e.target.value }) })

  return (
    <section>
      <h2>Automóveis</h2>

      <form className="cartao linha" onSubmit={salvar}>
        <input required placeholder="Matrícula" {...campo('matricula')} />
        <input required placeholder="Marca" {...campo('marca')} />
        <input required placeholder="Modelo" {...campo('modelo')} />
        <input required type="number" placeholder="Ano" {...campo('ano')} />
        <input required placeholder="Placa" {...campo('placa')} />
        <button type="submit">Cadastrar</button>
      </form>

      {erro && <p className="erro">{erro}</p>}

      <table>
        <thead>
          <tr><th>Automóvel</th><th>Ano</th><th>Placa</th><th>Matrícula</th><th>Proprietário</th><th></th></tr>
        </thead>
        <tbody>
          {automoveis.map((a) => (
            <tr key={a.id}>
              <td>{a.marca} {a.modelo}</td>
              <td>{a.ano}</td>
              <td>{a.placa}</td>
              <td>{a.matricula}</td>
              <td>{a.proprietario.nome} <small>({a.tipoProprietario.toLowerCase()})</small></td>
              <td>
                {a.proprietario.id === usuario.id && (
                  <button className="perigo" onClick={() => executar(() => api.del(`/automoveis/${a.id}`))}>Excluir</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
