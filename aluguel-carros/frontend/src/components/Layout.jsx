import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Layout() {
  const { usuario, isAgente, logout } = useAuth()
  const navigate = useNavigate()

  const sair = async () => {
    await logout()
    navigate('/login')
  }

  return (
    <>
      <header className="topo">
        <strong>Aluguel de Carros</strong>
        <nav>
          <NavLink to="/pedidos">Pedidos</NavLink>
          <NavLink to="/automoveis">Automóveis</NavLink>
          {!isAgente && <NavLink to="/perfil">Meu cadastro</NavLink>}
        </nav>
        <span>{usuario.nome}</span>
        <button className="secundario" onClick={sair}>Sair</button>
      </header>
      <main className="conteudo">
        <Outlet />
      </main>
    </>
  )
}
