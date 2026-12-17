import { createContext, useContext, useState, type ReactNode } from 'react'
import { api, tokenStore } from '../api/client'

interface AuthCtx {
  isAuthed: boolean
  login: (e: string, p: string) => Promise<void>
  register: (e: string, p: string) => Promise<void>
  logout: () => void
}
const Ctx = createContext<AuthCtx | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [isAuthed, setAuthed] = useState(() => !!tokenStore.get())
  const login = async (e: string, p: string) => {
    tokenStore.set((await api.login(e, p)).token)
    setAuthed(true)
  }
  const register = async (e: string, p: string) => {
    tokenStore.set((await api.register(e, p)).token)
    setAuthed(true)
  }
  const logout = () => { tokenStore.clear(); setAuthed(false) }
  return <Ctx.Provider value={{ isAuthed, login, register, logout }}>{children}</Ctx.Provider>
}

export function useAuth() {
  const ctx = useContext(Ctx)
  if (!ctx) throw new Error('useAuth 必须在 AuthProvider 内使用')
  return ctx
}