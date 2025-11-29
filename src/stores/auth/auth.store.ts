import { defineStore } from 'pinia';
import { toast } from 'vue-sonner';

import {
  getAuthToken,
  getCurrentUser
} from '@/lib/auth';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: getCurrentUser(),
    token: getAuthToken(),
    loading: false,
    error: null as string | null,
  }),

  getters: {
    isAuthenticated: (state) => !!state.token && !!state.user,
    currentUser: (state) => state.user,
  },

  actions: {
    // Refresh user and token from localStorage
    refreshAuth() {
      this.user = getCurrentUser();
      this.token = getAuthToken();
      console.log('🔄 Auth refreshed:', { user: this.user, hasToken: !!this.token });
    },

    async logout() {
      try {
        this.loading = true;

        // Clear both token and user from localStorage
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        this.user = null;
        this.token = null;

        toast.success('Logout successful');
        this.error = null;
      } catch (error) {
        this.error = error instanceof Error ? error.message : 'Unknown error';
        toast.error(`Error saat logout: ${this.error}`);
      } finally {
        this.loading = false;
      }
    },

  },
});
