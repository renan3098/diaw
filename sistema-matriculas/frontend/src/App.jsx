import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Layout from './components/Layout'
import Login from './pages/Login'
import Matriculas from './pages/Matriculas'
import Disciplinas from './pages/Disciplinas'
import Cursos from './pages/Cursos'
import Usuarios from './pages/Usuarios'
import Periodo from './pages/Periodo'

// Página inicial de cada perfil
const INICIO = { ALUNO: '/matriculas', PROFESSOR: '/disciplinas', SECRETARIA: '/disciplinas' }

// Sem login, o usuário é enviado para a tela de login
function Protegida({ children }) {
  const { usuario, carregando } = useAuth()
  if (carregando) return null
  return usuario ? children : <Navigate to="/login" />
}

function Inicio() {
  const { perfil } = useAuth()
  return <Navigate to={INICIO[perfil] ?? '/login'} />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<Protegida><Layout /></Protegida>}>
        <Route path="/matriculas" element={<Matriculas />} />
        <Route path="/disciplinas" element={<Disciplinas />} />
        <Route path="/cursos" element={<Cursos />} />
        <Route path="/usuarios" element={<Usuarios />} />
        <Route path="/periodo" element={<Periodo />} />
      </Route>
      <Route path="*" element={<Protegida><Inicio /></Protegida>} />
    </Routes>
  )
}
