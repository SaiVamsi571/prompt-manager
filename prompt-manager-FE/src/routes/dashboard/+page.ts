import { requireAuth } from '$lib/utils/authGuard';
export const ssr = false;
export async function load() {
    return requireAuth();
}
