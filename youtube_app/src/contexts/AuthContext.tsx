import { createContext, useContext, useEffect, useState } from 'react';
import { getCurrentUser, logout as apiLogout, login as apiLogin, register as apiRegister, type User } from '../api/auth';

interface AuthContextType {
  user: User | null;
  loading: boolean;
  setUser: (user: User | null) => void;
  login: (email: string, password: string) => Promise<void>;
  register: (userName: string, email: string, password: string, confirmPassword: string) => Promise<void>;
  logout: () => Promise<void>;
}

export const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getCurrentUser()
      .then(res => {
        if (res.data.success && res.data.user) {
          setUser(res.data.user);
        }
      })
      .finally(() => setLoading(false));
  }, []);

  const login = async (email: string, password: string) => {
    const res = await apiLogin(email, password);
    if (res.data.success && res.data.user) {
      setUser(res.data.user);
    } else {
      throw new Error(res.data.message || 'Login failed');
    }
  };

  const register = async (userName: string, email: string, password: string, confirmPassword: string) => {
    const res = await apiRegister(userName, email, password, confirmPassword);
    if (res.data.success && res.data.user) {
      setUser(res.data.user);
    } else {
      throw new Error(res.data.message || 'Registration failed');
    }
  };

  const logout = async () => {
    try {
      await apiLogout();
      setUser(null);
    } catch (error) {
      console.error('Logout failed:', error);
      // Even if API logout fails, we might want to clear local state
      setUser(null);
    }
  };

  return (
    <AuthContext.Provider value={{ user, loading, setUser, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}