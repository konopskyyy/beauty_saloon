import { fetchUtils } from 'react-admin';
import simpleRestProvider from 'ra-data-simple-rest';
import { csrfHeaders } from './session';

const httpClient = (url: string, options: fetchUtils.Options = {}) => {
  const headers = csrfHeaders();
  if (options.headers) {
    new Headers(options.headers).forEach((value, key) => headers.set(key, value));
  }
  return fetchUtils.fetchJson(url, {
    ...options,
    headers,
    credentials: 'same-origin',
  });
};

export const dataProvider = simpleRestProvider('/api/admin', httpClient);
