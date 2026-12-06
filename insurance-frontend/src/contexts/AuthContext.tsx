import { createContext, useContext, useState, useEffect, useCallback, type ReactNode } from 'react';
import { authService } from '@/services/authService';
import type { User, UserRole, LoginRequest, RegisterRequest } from '@/types';

interface AuthContextValue {
  user: User | null;
  loading: boolean;
  authenticated: boolean;
  login: (data: LoginRequest) => Promise<string | null>;
  register: (data: RegisterRequest) => Promise<string | null>;
  logout: () => void;
  hasRole: (...roles: UserRole[]) => boolean;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const savedUser = localStorage.getItem('user');
    if (token && savedUser) {
      try {
        setUser(JSON.parse(savedUser));
      } catch {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
      }
    }
    setLoading(false);
  }, []);

  const login = useCallback(async (data: LoginRequest): Promise<string | null> => {
    try {
      const response = await authService.login(data);
      const auth = response.data.data;
      localStorage.setItem('token', auth.token);
      const userData: User = {
        id: auth.id,
        email: auth.email,
        firstName: auth.firstName,
        lastName: auth.lastName,
        role: auth.role,
        active: true,
      };
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
      return null;
    } catch (err: any) {
      return err.response?.data?.message || 'Login failed';
    }
  }, []);

  const register = useCallback(async (data: RegisterRequest): Promise<string | null> => {
    try {
      const response = await authService.register(data);
      const auth = response.data.data;
      localStorage.setItem('token', auth.token);
      const userData: User = {
        id: auth.id,
        email: auth.email,
        firstName: auth.firstName,
        lastName: auth.lastName,
        role: auth.role,
        active: true,
      };
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
      return null;
    } catch (err: any) {
      return err.response?.data?.message || 'Registration failed';
    }
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  }, []);

  const hasRole = useCallback(
    (...roles: UserRole[]) => !!user && roles.includes(user.role),
    [user]
  );

  return (
    <AuthContext.Provider
      value={{ user, loading, authenticated: !!user, login, register, logout, hasRole }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
