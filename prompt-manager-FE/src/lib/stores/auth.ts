import { writable } from 'svelte/store';

export const auth = writable({
    token: localStorage.getItem('token') || null,
    user: null
});

export function setAuth(token: string, user: any) {
    localStorage.setItem('token', token);
    auth.set({ token, user });
}

export function clearAuth() {
    localStorage.removeItem('token');
    auth.set({ token: null, user: null });
}
