import type { LayoutServerLoad } from "./$types";

export const load: LayoutServerLoad = async ({ locals }) => {
  // `locals.user` is set in hooks.server.ts
  return {
    user: locals.user ?? null
  };
};
