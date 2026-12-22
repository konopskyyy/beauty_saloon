import { AuthProvider } from 'react-admin';
import { csrfHeaders, fetchSession } from './session';

export const authProvider: AuthProvider = {
  async login({ username, password }) {
    await fetchSession();
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      credentials: 'same-origin',
      headers: csrfHeaders({ 'Content-Type': 'application/json' }),
      body: JSON.stringify({ email: username, password }),
    });
    if (!response.ok) {
      throw new Error('Nieprawidłowy adres e-mail lub hasło');
    }
    await fetchSession();
  },

  async logout() {
    await fetch('/api/auth/logout', {
      method: 'POST',
      credentials: 'same-origin',
      headers: csrfHeaders(),
    });
  },

  async checkAuth() {
    const session = await fetchSession();
    if (!session.authenticated) {
      throw new Error('Wymagane logowanie');
    }
  },

  async checkError({ status }) {
    if (status === 401 || status === 403) {
      throw new Error('Sesja wygasła lub brak uprawnień');
    }
  },

  async getIdentity() {
    const session = await fetchSession();
    return {
      id: session.email ?? '',
      fullName: `${session.firstName ?? ''} ${session.lastName ?? ''}`.trim() || (session.email ?? ''),
    };
  },

  async getPermissions() {
    const session = await fetchSession();
    return session.authorities;
  },
};
