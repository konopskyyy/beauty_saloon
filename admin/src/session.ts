export interface SessionUser {
  authenticated: boolean;
  email: string | null;
  firstName: string | null;
  lastName: string | null;
  role: 'USER' | 'ADMIN' | null;
  authorities: string[];
  csrfToken: string | null;
}

let csrfToken: string | null = null;

export function currentCsrfToken(): string | null {
  return csrfToken;
}

export async function fetchSession(): Promise<SessionUser> {
  const response = await fetch('/api/auth/session', {
    credentials: 'same-origin',
    headers: { Accept: 'application/json' },
  });
  if (!response.ok) {
    throw new Error('Nie udało się pobrać sesji');
  }
  const session = (await response.json()) as SessionUser;
  csrfToken = session.csrfToken;
  return session;
}

export function csrfHeaders(extra: Record<string, string> = {}): Headers {
  const headers = new Headers(extra);
  headers.set('Accept', 'application/json');
  if (csrfToken) {
    headers.set('X-XSRF-TOKEN', csrfToken);
  }
  return headers;
}
