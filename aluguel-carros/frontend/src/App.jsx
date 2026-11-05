import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './AuthContext'
import Layout from './components/Layout'
import Login from './pages/Login'
import Cadastro from './pages/Cadastro'
import Pedidos from './pages/Pedidos'
import Automoveis from './pages/Automoveis'
import Perfil from './pages/Perfil'

// Sem login, o usuário é enviado para a tela de login
function Protegida({ children }) {
  const { usuario, carregando } = useAuth()
  if (carregando) return null
  return usuario ? children : <Navigate to="/login" />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/cadastro" element={<Cadastro />} />
      <Route element={<Protegida><Layout /></Protegida>}>
        <Route path="/pedidos" element={<Pedidos />} />
        <Route path="/automoveis" element={<Automoveis />} />
        <Route path="/perfil" element={<Perfil />} />
      </Route>
      <Route path="*" element={<Navigate to="/pedidos" />} />
    </Routes>
  )
}
