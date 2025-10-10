import { auth } from '$lib/stores/auth';
import { redirect } from '@sveltejs/kit';

export function requireAuth() {
    let token;
    auth.subscribe(a => token = a.token)();

    if (!token) throw redirect(302, '/login');

    return { token };
}
