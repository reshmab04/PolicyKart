import React, { createContext, useContext, useState, useEffect, ReactNode } from 'react';
import api, { saveToken, removeToken, getToken } from '../services/api';

interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
}

interface AuthContextType {
  user: User | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => Promise<void>;
}

const AuthContext = createContext<AuthContextType>({
  user: null,
  loading: true,
  login: async () => {},
  logout: async () => {},
});

export const useAuth = () => useContext(AuthContext);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    checkAuth();
  }, []);

  const checkAuth = async () => {
    try {
      const token = await getToken();
      if (token) {
        const stored = await getStoredUser();
        if (stored) setUser(stored);
      }
    } catch {} finally {
      setLoading(false);
    }
  };

  const getStoredUser = async (): Promise<User | null> => {
    try {
      const { Platform } = require('react-native');
      if (Platform.OS === 'web') {
        const data = localStorage.getItem('mobile_user');
        return data ? JSON.parse(data) : null;
      }
      const SecureStore = require('expo-secure-store');
      const data = await SecureStore.getItemAsync('user');
      return data ? JSON.parse(data) : null;
    } catch { return null; }
  };

  const storeUser = async (u: User) => {
    const { Platform } = require('react-native');
    if (Platform.OS === 'web') {
      localStorage.setItem('mobile_user', JSON.stringify(u));
    } else {
      const SecureStore = require('expo-secure-store');
      await SecureStore.setItemAsync('user', JSON.stringify(u));
    }
  };

  const login = async (email: string, password: string) => {
    const res = await api.post('/auth/login', { email, password });
    const data = res.data?.data;
    if (!data?.token) throw new Error('Login failed');
    await saveToken(data.token);
    const u: User = {
      id: data.id,
      email: data.email,
      firstName: data.firstName,
      lastName: data.lastName,
      role: data.role,
    };
    await storeUser(u);
    setUser(u);
  };

  const logout = async () => {
    await removeToken();
    const { Platform } = require('react-native');
    if (Platform.OS === 'web') {
      localStorage.removeItem('mobile_user');
    } else {
      const SecureStore = require('expo-secure-store');
      await SecureStore.deleteItemAsync('user');
    }
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
