import type { Role } from "@/types/Role";

import { mdiShieldLock } from "@mdi/js";
import { createRouter, createWebHistory } from "vue-router";
import { routes as fileBasedRoutes } from "vue-router/auto-routes";

import { hasAnyRole } from "@/composables/useHasAnyRole";
import { ROUTES, STATUS_INDICATORS } from "@/constants";
import i18n from "@/plugins/i18n";
import { logger } from "@/plugins/logger";
import { useNotificationStore } from "@/stores/notification";
import { useUserInfoStore } from "@/stores/userinfo";

const log = logger.withTag("Router");

const routes = [{ path: "/", redirect: "/home" }, ...fileBasedRoutes];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

router.beforeEach(async (to, from) => {
  const userInfoStore = useUserInfoStore();
  const notificationStore = useNotificationStore();

  if (!userInfoStore.userInfo) {
    try {
      await userInfoStore.fetchUserInfo();
    } catch (err) {
      log.debug("Failed to load user info:", err);
    }
  }

  if (
    !to.meta.hasAnyRole ||
    hasAnyRole(to.meta.hasAnyRole as Role | Role[], userInfoStore.currentRoles)
  ) {
    return true;
  }

  notificationStore.push({
    color: STATUS_INDICATORS.ERROR,
    text: "Du hast nicht die erforderlichen Berechtigungen, um diese Seite anzuzeigen.",
    icon: mdiShieldLock,
  });

  // If already navigating within app, cancel navigation to stay on current page
  if (from.name) {
    return false;
  }

  // Prevent infinite redirect loop if home itself is restricted
  if (to.path === ROUTES.HOME) {
    return false;
  }

  // Direct initial access to restricted page -> send to home
  return { path: ROUTES.HOME };
});

router.onError((error, to) => {
  const chunkFailedMessages = [
    "Failed to fetch dynamically imported module",
    "Importing a module script failed",
    "error loading dynamically imported module",
  ];

  const isChunkError = chunkFailedMessages.some((msg) =>
    error?.message?.toLowerCase().includes(msg.toLowerCase())
  );

  if (isChunkError) {
    const retryKey = `retry-route-${to.fullPath}`;

    if (!sessionStorage.getItem(retryKey)) {
      sessionStorage.setItem(retryKey, "true");
      log.warn("New deployment detected. Reloading page for:", to.fullPath);
      window.location.href = to.fullPath;
      return;
    }

    log.error("Navigation failed after reload attempt:", error);
  } else {
    log.error("Unhandled routing error on path:", to.fullPath, error);
  }
});

interface ComponentWithOptions {
  name?: string;
  __name?: string;
}

function isComponentWithOptions(
  target: unknown
): target is ComponentWithOptions {
  return (
    (typeof target === "object" || typeof target === "function") &&
    target !== null
  );
}

router.afterEach((to) => {
  sessionStorage.removeItem(`retry-route-${to.fullPath}`);

  const { t } = i18n.global;

  const comp = to.matched.at(-1)?.components?.default;

  let pageTitle = "";

  if (typeof to.meta.titleKey === "string") {
    pageTitle = t(to.meta.titleKey);
  } else if (isComponentWithOptions(comp)) {
    pageTitle =
      comp.name ??
      (comp.__name
        ? comp.__name.charAt(0).toUpperCase() + comp.__name.slice(1)
        : "");
  }

  const appName = t("app.name.full");

  document.title = pageTitle ? `${pageTitle} - ${appName}` : appName;
});

export default router;
