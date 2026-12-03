import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Login() {
  const { usuario, login } = useAuth()
  const navigate = useNavigate()
  const [dados, setDados] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState('')

  if (usuario) return <Navigate to="/" />

  const entrar = async (e) => {
    e.preventDefault()
    setErro('')
    try {
      await login(dados.login, dados.senha)
      navigate('/')
    } catch (err) {
      setErro(err.message)
    }
  }

  return (
    <div className="pagina-login">
      <form className="cartao formulario" onSubmit={entrar}>
        <h1>Sistema de Matrículas</h1>
        <label>Login<input required value={dados.login} onChange={(e) => setDados({ ...dados, login: e.target.value })} /></label>
        <label>Senha<input required type="password" value={dados.senha} onChange={(e) => setDados({ ...dados, senha: e.target.value })} /></label>
        {erro && <p className="erro">{erro}</p>}
        <button type="submit">Entrar</button>
      </form>
    </div>
  )
}
