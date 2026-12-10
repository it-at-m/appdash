import { STATUS_INDICATORS } from "@/constants";
import i18n from "@/plugins/i18n";

export class ApiError extends Error {
  level: string;
  constructor({
    level = STATUS_INDICATORS.ERROR,
    message = i18n.global.t("common.error.unexpected"),
  }: {
    level?: string;
    message?: string;
  }) {
    // Passes the remaining parameters (including vendor-specific parameters) to the error constructor
    super(message);

    // Retains the correct stack trace for the point at which the error was triggered
    this.stack = new Error().stack;

    // Specific information
    this.level = level;
    this.message = message;
  }
}

export class SessionExpiredError extends Error {
  constructor(message = i18n.global.t("common.error.unexpected")) {
    super(message);
    this.name = "SessionExpiredError";
  }
}

export function isSessionExpiredError(error: unknown): boolean {
  if (error instanceof SessionExpiredError) {
    return true;
  }
  if (error instanceof Error && "cause" in error) {
    return isSessionExpiredError(error.cause);
  }
  return false;
}
