import { API_BASE_URL } from "$lib/api";
import { writable } from 'svelte/store';

export const auth = writable({ token: null, user: null });

export function setAuth(token: string, user: any, userId: any) {
    if (typeof window !== 'undefined') {
        localStorage.setItem('token', token);
        localStorage.setItem('user', JSON.stringify(user));
        localStorage.setItem('userId', userId);
    }
}

export function getAuth() {
    if (typeof window !== 'undefined') {
        const token = localStorage.getItem('token');
        const user = localStorage.getItem('user');
        const userId = localStorage.getItem('userId');
        return { token, user: user ? JSON.parse(user) : null, userId };
    }
    return { token: null, user: null, userId: null };
}

// src/lib/api/auth.ts
export async function loginUser(email: string, password: string) {
	const res = await fetch(`${API_BASE_URL}/auth/login`, {
		method: 'POST',
		headers: { 'Content-Type': 'application/json' },
		body: JSON.stringify({ email, password })
	});

    const data = await res.json();

    if (!res.ok) throw new Error(data.message || 'Login failed');

    setAuth(data.token, { email }, data.userId);
    return data;
}

export async function register(email: string, password: string) {
    const res = await fetch(`${API_BASE_URL}/auth/register`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
    });

    const data = await res.json();

    if (!res.ok) throw new Error(data.message || 'Registration failed');

    setAuth(data.token, { email }, data.userId);
    return data;
}

