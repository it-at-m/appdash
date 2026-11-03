import type { PiniaPluginContext } from "pinia";

import { logger } from "@/plugins/logger";

export function piniaLogger({ store }: PiniaPluginContext) {
  if (!import.meta.env.DEV) return;

  const storeLogger = logger.withTag(`Store:${store.$id}`);

  store.$onAction(({ name, args, after, onError }) => {
    const startTime = performance.now();
    storeLogger.debug(`▶ Action [${name}] started with args:`, args);

    after((result) => {
      const duration = (performance.now() - startTime).toFixed(2);
      storeLogger.debug(
        `✔ Action [${name}] finished (${duration}ms)`,
        result ?? ""
      );
    });

    onError((error) => {
      const duration = (performance.now() - startTime).toFixed(2);
      storeLogger.error(
        `✖ Action [${name}] failed after ${duration}ms:`,
        error
      );
    });
  });
}
