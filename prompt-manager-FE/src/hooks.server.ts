import jwt from "jsonwebtoken";
import { JWT_SECRET } from "$env/static/private";

// src/hooks.server.ts
export async function handle({ event, resolve }) {
  const token = event.cookies.get("token");
  let user = null;

  if (token) {
    try {
      user = jwt.verify(token, JWT_SECRET);
    } catch (err) {
      event.cookies.delete("token", { path: "/" });
    }
  }

  event.locals.user = user;

  const publicRoutes = ["/login", "/register"];
  const isPublic = publicRoutes.some((r) => event.url.pathname.startsWith(r));

  // protect routes
  if (!user && !isPublic) {
    return Response.redirect(new URL("/login", event.url));
  }

  const response = await resolve(event);

  // prevent caching for authenticated routes
  if (user) {
    response.headers.set("Cache-Control", "no-store");
  }

  return response;
}
