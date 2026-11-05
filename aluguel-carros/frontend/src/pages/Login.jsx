import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Login() {
  const { usuario, login } = useAuth()
  const navigate = useNavigate()
  const { state } = useLocation()
  const [dados, setDados] = useState({ login: '', senha: '' })
  const [erro, setErro] = useState('')

  if (usuario) return <Navigate to="/pedidos" />

  const entrar = async (e) => {
    e.preventDefault()
    setErro('')
    try {
      await login(dados.login, dados.senha)
      navigate('/pedidos')
    } catch (err) {
      setErro(err.message)
    }
  }

  return (
    <div className="pagina-login">
      <form className="cartao formulario" onSubmit={entrar}>
        <h1>Aluguel de Carros</h1>
        {state?.mensagem && <p className="aviso">{state.mensagem}</p>}
        <label>Login<input required value={dados.login} onChange={(e) => setDados({ ...dados, login: e.target.value })} /></label>
        <label>Senha<input required type="password" value={dados.senha} onChange={(e) => setDados({ ...dados, senha: e.target.value })} /></label>
        {erro && <p className="erro">{erro}</p>}
        <button type="submit">Entrar</button>
        <p>Não tem conta? <Link to="/cadastro">Cadastre-se</Link></p>
      </form>
    </div>
  )
}
