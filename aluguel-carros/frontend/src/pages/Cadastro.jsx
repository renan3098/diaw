import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import ClienteForm from '../components/ClienteForm'

export default function Cadastro() {
  const navigate = useNavigate()

  const cadastrar = async (dados) => {
    await api.post('/auth/cadastro', dados)
    navigate('/login', { state: { mensagem: 'Cadastro realizado! Agora faça login.' } })
  }

  return (
    <div className="pagina-login">
      <div className="cartao">
        <h1>Cadastro de cliente</h1>
        <ClienteForm textoBotao="Cadastrar" onSalvar={cadastrar} />
        <p><Link to="/login">Voltar ao login</Link></p>
      </div>
    </div>
  )
}
