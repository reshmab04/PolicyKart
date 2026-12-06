import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import api from '@/services/api';

describe('API client', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('has correct baseURL configured', () => {
    expect(api.defaults.baseURL).toBe('/api');
  });

  it('has 120s timeout configured', () => {
    expect(api.defaults.timeout).toBe(120000);
  });

  it('has JSON content type header', () => {
    expect(api.defaults.headers['Content-Type']).toBe('application/json');
  });

  it('request interceptor adds Authorization header when token exists', async () => {
    localStorage.setItem('token', 'test-jwt-token');

    const config = { headers: {} as Record<string, string> };
    const interceptor = api.interceptors.request['handlers'][0];
    const result = interceptor.fulfilled(config);

    expect(result.headers.Authorization).toBe('Bearer test-jwt-token');
  });

  it('request interceptor does not add Authorization header when no token', async () => {
    const config = { headers: {} as Record<string, string> };
    const interceptor = api.interceptors.request['handlers'][0];
    const result = interceptor.fulfilled(config);

    expect(result.headers.Authorization).toBeUndefined();
  });
});
