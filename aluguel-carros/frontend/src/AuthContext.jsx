import { createContext, useContext, useEffect, useState } from 'react'
import { api } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(null)
  const [carregando, setCarregando] = useState(true)

  // Verifica se já existe uma sessão aberta
  useEffect(() => {
    api.get('/auth/me')
      .then(setUsuario)
      .catch(() => setUsuario(null))
      .finally(() => setCarregando(false))
  }, [])

  const login = async (login, senha) => setUsuario(await api.post('/auth/login', { login, senha }))

  const logout = async () => {
    await api.post('/auth/logout').catch(() => {})
    setUsuario(null)
  }

  const isAgente = usuario?.perfil === 'AGENTE'

  return (
    <AuthContext.Provider value={{ usuario, carregando, login, logout, isAgente }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
