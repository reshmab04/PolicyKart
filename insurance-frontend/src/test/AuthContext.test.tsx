import { describe, it, expect, beforeEach, vi } from 'vitest';
import { render, screen, act, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { AuthProvider, useAuth } from '@/contexts/AuthContext';

vi.mock('@/services/authService', () => ({
  authService: {
    login: vi.fn(),
    register: vi.fn(),
    me: vi.fn(),
  },
}));

function TestConsumer() {
  const { user, authenticated, loading, logout, hasRole } = useAuth();
  return (
    <div>
      <span data-testid="loading">{String(loading)}</span>
      <span data-testid="authenticated">{String(authenticated)}</span>
      <span data-testid="user">{user ? user.email : 'none'}</span>
      <span data-testid="isAdmin">{String(hasRole('ADMIN'))}</span>
      <button onClick={logout}>Logout</button>
    </div>
  );
}

describe('AuthContext', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  it('starts unauthenticated when no token in storage', async () => {
    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByTestId('loading')).toHaveTextContent('false');
    });
    expect(screen.getByTestId('authenticated')).toHaveTextContent('false');
    expect(screen.getByTestId('user')).toHaveTextContent('none');
  });

  it('restores user from localStorage on mount', async () => {
    const savedUser = {
      id: 1, email: 'admin@cis.com', firstName: 'Admin',
      lastName: 'User', role: 'ADMIN', active: true,
    };
    localStorage.setItem('token', 'fake-token');
    localStorage.setItem('user', JSON.stringify(savedUser));

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByTestId('loading')).toHaveTextContent('false');
    });
    expect(screen.getByTestId('authenticated')).toHaveTextContent('true');
    expect(screen.getByTestId('user')).toHaveTextContent('admin@cis.com');
    expect(screen.getByTestId('isAdmin')).toHaveTextContent('true');
  });

  it('logout clears user and storage', async () => {
    const savedUser = {
      id: 1, email: 'admin@cis.com', firstName: 'Admin',
      lastName: 'User', role: 'ADMIN', active: true,
    };
    localStorage.setItem('token', 'fake-token');
    localStorage.setItem('user', JSON.stringify(savedUser));

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByTestId('authenticated')).toHaveTextContent('true');
    });

    await userEvent.click(screen.getByText('Logout'));

    expect(screen.getByTestId('authenticated')).toHaveTextContent('false');
    expect(localStorage.getItem('token')).toBeNull();
    expect(localStorage.getItem('user')).toBeNull();
  });

  it('handles corrupted user JSON in localStorage', async () => {
    localStorage.setItem('token', 'fake-token');
    localStorage.setItem('user', 'not-valid-json');

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByTestId('loading')).toHaveTextContent('false');
    });
    expect(screen.getByTestId('authenticated')).toHaveTextContent('false');
    expect(localStorage.getItem('token')).toBeNull();
  });

  it('useAuth throws outside AuthProvider', () => {
    expect(() => {
      render(<TestConsumer />);
    }).toThrow('useAuth must be used within AuthProvider');
  });

  it('hasRole returns false for non-matching role', async () => {
    const savedUser = {
      id: 2, email: 'customer@test.com', firstName: 'Test',
      lastName: 'User', role: 'CUSTOMER', active: true,
    };
    localStorage.setItem('token', 'fake-token');
    localStorage.setItem('user', JSON.stringify(savedUser));

    render(
      <AuthProvider>
        <TestConsumer />
      </AuthProvider>
    );

    await waitFor(() => {
      expect(screen.getByTestId('loading')).toHaveTextContent('false');
    });
    expect(screen.getByTestId('isAdmin')).toHaveTextContent('false');
  });
});
