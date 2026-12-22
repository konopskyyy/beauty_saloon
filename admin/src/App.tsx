import { Admin, Resource, useLogin } from 'react-admin';
import { useState, type FormEvent } from 'react';
import { authProvider } from './authProvider';
import { dataProvider } from './dataProvider';
import { Dashboard } from './dashboard';
import { AiAccountCreate, AiAccountEdit, AiAccountList, AiAccountShow } from './aiAccounts';
import { UserCreate, UserEdit, UserList, UserShow } from './users';

const theme = {
  palette: {
    primary: { main: '#8a5a44' },
    secondary: { main: '#3a2d27' },
    background: { default: '#f6f1ea', paper: '#fffaf5' },
  },
  typography: {
    fontFamily: '"Manrope", system-ui, sans-serif',
  },
};

const loginStyles: Record<string, React.CSSProperties> = {
  page: {
    minHeight: '100vh',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    background: 'linear-gradient(180deg, #f6f1ea 0%, #f2ebe2 100%)',
    padding: '24px',
    fontFamily: '"Manrope", system-ui, sans-serif',
  },
  card: {
    width: '100%',
    maxWidth: '400px',
    background: '#fffaf5',
    border: '1px solid #ead8ca',
    borderRadius: '24px',
    padding: '40px 36px',
    boxShadow: '0 16px 50px rgba(74, 52, 40, 0.08)',
  },
  eyebrow: {
    fontSize: '11px',
    letterSpacing: '0.18em',
    textTransform: 'uppercase',
    color: '#8a5a44',
    marginBottom: '14px',
  },
  title: {
    fontFamily: 'Georgia, serif',
    fontSize: '36px',
    margin: '0 0 10px',
    color: '#2a211c',
  },
  field: { marginBottom: '18px' },
  label: { display: 'block', fontSize: '13px', fontWeight: 600, marginBottom: '8px', color: '#3f342e' },
  input: {
    width: '100%',
    padding: '14px 16px',
    fontSize: '15px',
    borderRadius: '12px',
    border: '1px solid #dccfc0',
    background: '#fff',
    boxSizing: 'border-box',
  },
  button: {
    width: '100%',
    padding: '15px 20px',
    fontSize: '15px',
    fontWeight: 600,
    color: '#fffaf6',
    background: '#8a5a44',
    border: 'none',
    borderRadius: '12px',
    cursor: 'pointer',
  },
  error: {
    marginTop: '16px',
    padding: '12px 14px',
    borderRadius: '10px',
    background: '#f6eee7',
    color: '#6a4a3a',
    fontSize: '13px',
  },
};

const BrandedLogin = () => {
  const login = useLogin();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await login({ username: email, password });
    } catch {
      setError('Nieprawidłowy adres e-mail lub hasło.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div style={loginStyles.page}>
      <main style={loginStyles.card}>
        <div style={loginStyles.eyebrow}>Beauty Saloon</div>
        <h1 style={loginStyles.title}>Panel administratora</h1>
        <form onSubmit={handleSubmit}>
          <div style={loginStyles.field}>
            <label style={loginStyles.label} htmlFor="admin-email">Adres e-mail</label>
            <input
              id="admin-email"
              style={loginStyles.input}
              type="email"
              autoComplete="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />
          </div>
          <div style={loginStyles.field}>
            <label style={loginStyles.label} htmlFor="admin-password">Hasło</label>
            <input
              id="admin-password"
              style={loginStyles.input}
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              required
            />
          </div>
          <button style={loginStyles.button} type="submit" disabled={submitting}>
            {submitting ? 'Logowanie…' : 'Zaloguj się'}
          </button>
        </form>
        {error ? (
          <div style={loginStyles.error} role="alert">{error}</div>
        ) : null}
      </main>
    </div>
  );
};

export const App = () => (
  <Admin
    dataProvider={dataProvider}
    authProvider={authProvider}
    loginPage={BrandedLogin}
    dashboard={Dashboard}
    theme={theme}
  >
    <Resource
      name="users"
      list={UserList}
      show={UserShow}
      edit={UserEdit}
      create={UserCreate}
      options={{ label: 'Użytkownicy' }}
    />
    <Resource
      name="ai-accounts"
      list={AiAccountList}
      show={AiAccountShow}
      edit={AiAccountEdit}
      create={AiAccountCreate}
      options={{ label: 'Konta AI' }}
    />
  </Admin>
);
