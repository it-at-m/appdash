import type { App } from "vue";

import { setupErrorHandler } from "@/plugins/errorHandler";
import i18n from "@/plugins/i18n";
import pinia from "@/plugins/pinia";
import router from "@/plugins/router";
import rules from "@/plugins/rules";
import vuetify from "@/plugins/vuetify";

export function registerPlugins(app: App) {
  app.use(pinia).use(router).use(i18n).use(vuetify).use(rules);

  setupErrorHandler(app);
}
