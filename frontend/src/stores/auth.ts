import { defineStore } from 'pinia';
import { authApi } from '../api/modules';
import type { AuthUser } from '../types';

const STORAGE_KEY = 'health-detection-user';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: loadUser()
  }),
  actions: {
    async login(username: string, password: string) {
      const user = await authApi.login({ username, password });
      this.setUser(user);
    },
    async register(username: string, password: string, realName?: string, phone?: string) {
      const user = await authApi.register({ username, password, realName, phone });
      this.setUser(user);
    },
    async logout() {
      const token = this.user?.token;
      this.user = null;
      localStorage.removeItem(STORAGE_KEY);
      if (token) {
        try {
          await authApi.logout();
        } catch {
          // 撤销失败不影响本地退出；token 也会在过期后自动失效。
        }
      }
    },
    setUser(user: AuthUser) {
      this.user = user;
      localStorage.setItem(STORAGE_KEY, JSON.stringify(user));
    }
  }
});

function loadUser(): AuthUser | null {
  const raw = localStorage.getItem(STORAGE_KEY);
  if (!raw) {
    return null;
  }
  try {
    return JSON.parse(raw) as AuthUser;
  } catch {
    localStorage.removeItem(STORAGE_KEY);
    return null;
  }
}

