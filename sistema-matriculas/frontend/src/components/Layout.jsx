import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'

export default function Layout() {
  const { usuario, perfil, logout } = useAuth()
  const navigate = useNavigate()

  const sair = async () => {
    await logout()
    navigate('/login')
  }

  return (
    <>
      <header className="topo">
        <strong>Sistema de Matrículas</strong>
        <nav>
          {perfil === 'ALUNO' && <NavLink to="/matriculas">Matrículas</NavLink>}
          {perfil === 'PROFESSOR' && <NavLink to="/disciplinas">Minhas disciplinas</NavLink>}
          {perfil === 'SECRETARIA' && (
            <>
              <NavLink to="/disciplinas">Disciplinas</NavLink>
              <NavLink to="/cursos">Cursos</NavLink>
              <NavLink to="/usuarios">Alunos e professores</NavLink>
              <NavLink to="/periodo">Período e cobranças</NavLink>
            </>
          )}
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
