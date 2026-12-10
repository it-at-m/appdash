import { ApiError, SessionExpiredError } from "@/api/ApiError";
import { STATUS_INDICATORS } from "@/constants";
import i18n from "@/plugins/i18n";

const SESSION_RELOAD_COOLDOWN_MS = 2000;
let lastSessionReloadAt = 0;

/**
 * Checks whether a response indicates an expired gateway session (an
 * opaqueredirect to SSO login or HTTP 401), triggers a page reload (throttled
 * so concurrent requests do not spam reloads), and throws
 * {@link SessionExpiredError} to halt downstream error/404 handling.
 */
export function handleSessionExpiredResponse(response: Response): void {
  if (response.type === "opaqueredirect" || response.status === 401) {
    const now = Date.now();
    if (now - lastSessionReloadAt > SESSION_RELOAD_COOLDOWN_MS) {
      lastSessionReloadAt = now;
      location.reload();
    }
    throw new SessionExpiredError();
  }
}

/**
 * Returns a default GET-Config for fetch
 */
export function getConfig(): RequestInit {
  return {
    headers: getSecurityHeaders(),
    mode: "cors",
    credentials: "same-origin",
    redirect: "manual",
  };
}

/**
 * Returns a default POST-Config for fetch
 * @param body Optional body to be transferred
 */
// eslint-disable-next-line
export function postConfig(body: any): RequestInit {
  return {
    method: "POST",
    body: body ? JSON.stringify(body) : undefined,
    headers: { ...getSecurityHeaders(), ...getHeaders() },
    mode: "cors",
    credentials: "same-origin",
    redirect: "manual",
  };
}

/**
 * Returns a default PUT-Config for fetch
 * If available, the version of the entity to be updated is included in this as an "If-Match" header.
 * @param body Optional body to be transferred
 */
// eslint-disable-next-line
export function putConfig(body: any): RequestInit {
  const appendHeaders: HeadersInit = body.version
    ? { "If-Match": body.version }
    : {};

  return {
    method: "PUT",
    body: body ? JSON.stringify(body) : undefined,
    headers: { ...getSecurityHeaders(), ...getHeaders(), ...appendHeaders },
    mode: "cors",
    credentials: "same-origin",
    redirect: "manual",
  };
}

/**
 * Returns a default PATCH-Config for fetch
 * If available, the version of the entity to be updated is included in this as an "If-Match" header.
 * @param body Optional body to be transferred
 */
// eslint-disable-next-line
export function patchConfig(body: any): RequestInit {
  const appendHeaders: HeadersInit = body.version
    ? { "If-Match": body.version }
    : {};

  return {
    method: "PATCH",
    body: body ? JSON.stringify(body) : undefined,
    headers: { ...getSecurityHeaders(), ...getHeaders(), ...appendHeaders },
    mode: "cors",
    credentials: "same-origin",
    redirect: "manual",
  };
}

/**
 * Returns a default DELETE-Config for fetch
 */
export function deleteConfig(): RequestInit {
  return {
    method: "DELETE",
    headers: getSecurityHeaders(),
    mode: "cors",
    credentials: "same-origin",
    redirect: "manual",
  };
}

/**
 * Covers the default handling of a response. This includes:
 *
 * - Error with missing authorizations --> HTTP 403
 * - Reload the app at session timeout --> HTTP 3xx
 * - Default error for all HTTP codes nicht 2xx
 *
 * @param response The response from the fetch command to be checked.
 * @param errorMessage The error message to be displayed for an HTTP code != 2xx.
 */
export function defaultResponseHandler(
  response: Response,
  errorMessage = i18n.global.t("common.error.unexpected")
): void {
  handleSessionExpiredResponse(response);

  if (!response.ok) {
    if (response.status === 403) {
      throw new ApiError({
        level: STATUS_INDICATORS.ERROR,
        message: i18n.global.t("common.error.forbidden"),
      });
    }
    throw new ApiError({
      level: STATUS_INDICATORS.WARNING,
      message: errorMessage,
    });
  }
}

/**
 * Default catch handler for all service requests.
 * Currently only throws an ApiError
 * @param error The error object from fetch command
 * @param errorMessage The error message to be included in the ApiError object.
 */
export function defaultCatchHandler(
  error: Error,
  errorMessage = i18n.global.t("common.error.unexpected")
): PromiseLike<never> {
  throw new ApiError({
    level: STATUS_INDICATORS.WARNING,
    message: errorMessage,
  });
}

/**
 * Builds the headers for request ({@link patchConfig} and {@link putConfig}) with fetch-utils directly.
 * @returns {HeadersInit}
 */
function getHeaders(): HeadersInit {
  const headers: HeadersInit = {};
  headers["Content-Type"] = "application/json";
  return headers;
}

/**
 * Builds the security relevant headers.
 * @returns {HeadersInit}
 */
export function getSecurityHeaders(): HeadersInit {
  const headers: HeadersInit = {};
  const csrfCookie = getXSRFToken();
  if (csrfCookie !== "") {
    headers["X-XSRF-TOKEN"] = csrfCookie;
  }
  return headers;
}

/**
 * Returns the XSRF-TOKEN.
 * @returns {string|string}
 */
function getXSRFToken(): string {
  const help = document.cookie.match(
    "(^|;)\\s*" + "XSRF-TOKEN" + "\\s*=\\s*([^;]+)"
  );
  return (help ? help.pop() : "") as string;
}
