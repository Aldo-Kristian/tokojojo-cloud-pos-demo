import type { RequestHandler } from "express";

const API_PRODUCTION_CSP =
  "default-src 'none'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'";

/**
 * Baseline headers for every API response. The public edge (nginx) adds HSTS
 * and the SPA Content-Security-Policy; this middleware keeps the API safe even
 * if it is reached directly on localhost during operations or testing.
 */
export function securityHeadersMiddleware(options: {
  isProduction: boolean;
}): RequestHandler {
  return (_request, response, next) => {
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-Frame-Options", "DENY");
    response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
    response.setHeader(
      "Permissions-Policy",
      "camera=(), microphone=(), geolocation=()",
    );
    if (options.isProduction) {
      response.setHeader("Content-Security-Policy", API_PRODUCTION_CSP);
    }
    next();
  };
}
