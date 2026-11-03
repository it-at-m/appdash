import type { App } from "vue";

import { logger } from "@/plugins/logger";
import { useNotificationStore } from "@/stores/notification";

let lastErrorTime = 0;
const ERROR_NOTIFICATION_THROTTLE_MS = 3000;

export function setupErrorHandler(app: App) {
  app.config.errorHandler = (err, instance, info) => {
    logger.error("Unhandled Vue Error:", err, "Lifecycle/Info:", info);

    const now = Date.now();
    if (now - lastErrorTime > ERROR_NOTIFICATION_THROTTLE_MS) {
      lastErrorTime = now;
      try {
        const notificationStore = useNotificationStore();
        notificationStore.error(
          "Ein unerwarteter Fehler ist aufgetreten. Bitte laden Sie die Seite neu.",
          "Systemfehler"
        );
      } catch {
        logger.debug("Failed to dispatch error notification via Pinia store.");
      }
    }
  };

  window.addEventListener("unhandledrejection", (event) => {
    logger.error("Unhandled Promise Rejection:", event.reason);
  });
}
