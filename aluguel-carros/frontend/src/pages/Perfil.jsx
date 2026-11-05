import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../AuthContext'
import ClienteForm from '../components/ClienteForm'

/** CRUD do cliente: consultar, alterar e excluir o próprio cadastro. */
export default function Perfil() {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()
  const [cliente, setCliente] = useState(null)
  const [mensagem, setMensagem] = useState('')

  useEffect(() => {
    api.get(`/clientes/${usuario.id}`).then(setCliente)
  }, [usuario.id])

  const salvar = async (dados) => {
    setCliente(await api.put(`/clientes/${usuario.id}`, dados))
    setMensagem('Cadastro atualizado!')
  }

  const excluir = async () => {
    if (!window.confirm('Excluir sua conta?')) return
    try {
      await api.del(`/clientes/${usuario.id}`)
      await logout()
      navigate('/login')
    } catch (e) {
      setMensagem(e.message)
    }
  }

  if (!cliente) return null

  return (
    <section className="estreito">
      <h2>Meu cadastro</h2>
      {mensagem && <p className="aviso">{mensagem}</p>}
      <div className="cartao">
        <ClienteForm key={cliente.id} inicial={cliente} edicao textoBotao="Salvar" onSalvar={salvar} />
      </div>
      <button className="perigo" onClick={excluir}>Excluir minha conta</button>
    </section>
  )
}
