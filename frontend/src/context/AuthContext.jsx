import { createContext, useContext, useState, useCallback, useEffect } from 'react'
import API from "../services/api"

const AuthContext = createContext(null)

const MOCK_USERS = [
  { id: '1', name: 'Admin User',   email: 'admin@votewave.com', password: 'admin123',  role: 'admin',  hasVoted: false },
  { id: '2', name: 'Arjun Rawat',  email: 'arjun@example.com',  password: 'password1', role: 'voter',  hasVoted: false },
  { id: '3', name: 'Meera Joshi',  email: 'meera@example.com',  password: 'password2', role: 'voter',  hasVoted: true  },
]

export function AuthProvider({ children }) {
  const [user, setUser]     = useState(null)   
  const [toast, setToast]   = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      try {
        setUser(JSON.parse(savedUser))
      } catch (err) {
        console.error('Failed to parse saved user', err)
        localStorage.removeItem('user')
      }
    }
    setLoading(false)
  }, [])

  const showToast = useCallback((msg, type = 'success') => {
    setToast({ msg, type })
    setTimeout(() => setToast(null), 2800)
  }, [])

  const login = async (email, password) => {
    try {
      const res = await API.post("/auth/login", { email, password });
      const { token, user } = res.data;

      setUser(user);
      localStorage.setItem('user', JSON.stringify(user));
      localStorage.setItem('token', token);

      return { ok: true, role: user.role };
    } catch (err) {
      const errorMsg = err.response?.data?.message || "Invalid credentials";
      return { ok: false, error: errorMsg };
    }
  };

  const register = async (name, email, password) => {
    try {
      const res = await API.post("/auth/register", {
        name,
        email,
        password,
      });
      const { token, user } = res.data;

      setUser(user);
      localStorage.setItem('user', JSON.stringify(user));
      localStorage.setItem('token', token);

      return { ok: true };
    } catch (err) {
      const errorMsg = err.response?.data?.message || "Registration failed";
      return { ok: false, error: errorMsg };
    }
  };

  const logout = () => {
    setUser(null);
    localStorage.removeItem('user');
    localStorage.removeItem('token');
  };

  const markVoted = useCallback(() => {
    setUser(prev => {
      const updated = { ...prev, hasVoted: true }
      localStorage.setItem('user', JSON.stringify(updated))
      return updated
    })
  }, [])

  return (
    <AuthContext.Provider value={{ user, login, register, logout, markVoted, toast, showToast, loading }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
