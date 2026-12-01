
import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";

const AUTH_COOKIE = "codebase_auth";

export function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;

  // Check whether the user has the frontend auth cookie
  const isAuthed = request.cookies.get(AUTH_COOKIE)?.value === "1";

  // Allow GitHub OAuth callback without cheecking the cookie.
  // The callback page  will verify the backend session.
  if (pathname.startsWith("/auth/callback")) {
    return NextResponse.next();
  }

  // Protect dashboard and chat pages
  if (pathname.startsWith("/dashboard") ||  pathname.startsWith("/chat")) {
    if (!isAuthed) {
      const loginUrl = request.nextUrl.clone();

      loginUrl.pathname = "/login";
      loginUrl.searchParams.set("next", pathname);

      return NextResponse.redirect(loginUrl);
    }
  }

  // Redirect already logged-in users away from login page
  if (pathname === "/login" && isAuthed) {
    const dashboardUrl = request.nextUrl.clone();

    dashboardUrl.pathname = "/dashboard";
    dashboardUrl.search = "";

    return NextResponse.redirect(dashboardUrl);
  }

  return NextResponse.next();
}

export const config = {
  matcher: [
    "/dashboard/:path*",
    "/chat/:path*",
    "/login",
    "/auth/callback",
  ],
};
