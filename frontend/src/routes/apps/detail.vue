<template>
  <v-container
    fluid
    class="pa-4 position-relative"
  >
    <v-progress-linear :active="isLoading" />

    <div>
      <div
        class="d-flex align-center justify-space-between mb-4 flex-wrap ga-2"
      >
        <div class="d-flex align-center">
          <back-button
            class="mr-2"
            :to="ROUTES.APPS"
          />

          <v-skeleton-loader
            v-if="isLoading && !app.name"
            width="40"
            height="40"
            class="mr-3 rounded-lg"
          />
          <div
            v-else
            class="mr-3"
          >
            <v-img
              :class="{ 'store-icon': !app.img }"
              :src="app.img"
              width="40"
              height="40"
              aspect-ratio="1/1"
              cover
            />
          </div>

          <div>
            <v-skeleton-loader
              v-if="isLoading && !app.name"
              type="heading"
              width="220"
            />
            <h1
              v-else
              class="text-h4 font-weight-bold ma-0"
            >
              {{ app.name }}
            </h1>
          </div>
        </div>

        <div class="d-flex align-center ga-2 flex-wrap">
          <v-chip
            v-if="app.isInternal"
            color="internal"
            size="default"
            class="font-weight-medium"
          >
            {{ t("common.internal") }}
          </v-chip>

          <base-dropdown-menu v-if="app.visibility">
            <template #activator="{ props: menuProps }">
              <v-chip
                v-bind="menuProps"
                class="font-weight-medium cursor-pointer"
                :color="visibilityColor"
                size="default"
                :prepend-icon="iconVisibility"
                :append-icon="mdiChevronDown"
              >
                {{ visibilityTitle }}
              </v-chip>
            </template>

            <v-list-item
              v-for="opt in visibilityOptions"
              :key="opt.value"
              :value="opt.value"
              :active="app.visibility === opt.value"
              :prepend-icon="getVisibilityIcon(opt.value)"
              @click="onVisibilityChange(opt.value)"
            >
              <v-list-item-title class="text-caption font-weight-medium">
                {{ opt.title }}
              </v-list-item-title>
            </v-list-item>
          </base-dropdown-menu>

          <v-btn-toggle
            v-model="selectedView"
            mandatory
          >
            <v-btn
              class="mx-1"
              value="control"
            >
              <v-icon
                :icon="mdiShield"
                size="18"
              />
              <v-tooltip
                activator="parent"
                location="bottom"
              >
                {{ t("views.detail.controlView") }}
              </v-tooltip>
            </v-btn>

            <v-btn
              class="mx-1"
              value="public"
            >
              <v-icon
                :icon="mdiAccountGroup"
                size="18"
              />
              <v-tooltip
                activator="parent"
                location="bottom"
              >
                {{ t("views.detail.publicView") }}
              </v-tooltip>
            </v-btn>
          </v-btn-toggle>
        </div>
      </div>

      <div v-if="selectedView === 'control'">
        <v-tabs
          v-model="activeTab"
          color="primary"
          density="comfortable"
          class="border-b mb-4"
          show-arrows
        >
          <v-tab
            value="details"
            class="text-none font-weight-medium"
          >
            <v-icon
              :icon="mdiLayers"
              size="18"
              class="mr-2"
            />
            <span>{{ t("views.detail.title") }}</span>
          </v-tab>

          <v-tab
            v-for="proc in openProcessTabs"
            :key="proc.id"
            :value="proc.id"
            class="text-none font-weight-medium"
          >
            <v-icon
              :icon="getProcessTabOs(proc)"
              class="mr-2"
            />
            <clients-element
              :clients="proc.clientInfos"
              :fallback="getProcessTabTitle(proc)"
            />

            <v-btn
              icon
              class="ml-2 mr-n2"
              :title="t('common.actions.close')"
              :aria-label="t('common.actions.close')"
              @click.stop="closeProcessTab(proc.id)"
            >
              <v-icon
                size="18"
                :icon="mdiClose"
              />
            </v-btn>
          </v-tab>
        </v-tabs>

        <v-window v-model="activeTab">
          <v-window-item value="details">
            <app-details-tab
              :app="app"
              @open-process="openProcessTab"
              @add-process="handleAddProcess"
              @update-app="handleUpdateApp"
            />
          </v-window-item>

          <v-window-item
            v-for="proc in app.appProcesses ?? []"
            :key="proc.id"
            :value="proc.id"
          >
            <app-process-tab
              :process="proc"
              @update-process="handleUpdateProcess(proc.id, $event)"
            />
          </v-window-item>
        </v-window>
      </div>

      <div v-else>
        <app-public-view :app="app" />
      </div>
    </div>
  </v-container>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";

import {
  mdiAccountGroup,
  mdiAndroid,
  mdiApple,
  mdiChevronDown,
  mdiClose,
  mdiCogOutline,
  mdiEye,
  mdiEyeLock,
  mdiEyeLockOpen,
  mdiLayers,
  mdiShield,
} from "@mdi/js";
import { computed, onMounted, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute, useRouter } from "vue-router";

import { Visibility } from "@/api/generated/appdash-backend/models/Visibility";
import AppDetailsTab from "@/components/appcenter/apps/AppDetailsTab.vue";
import AppProcessTab from "@/components/appcenter/apps/AppProcessTab.vue";
import AppPublicView from "@/components/appcenter/apps/AppPublicView.vue";
import BackButton from "@/components/appcenter/common/element/BackBtn.vue";
import BaseDropdownMenu from "@/components/appcenter/common/element/BaseDropdownMenu.vue";
import ClientsElement from "@/components/appcenter/common/element/ClientsElement.vue";
import { useEnum } from "@/composables/useEnum";
import { ROUTES } from "@/constants";
import { useAppStore } from "@/stores/app";
import { Role } from "@/types/Role";

definePage({
  path: "/apps/:id",
  meta: {
    hasAnyRole: [Role.ADMIN, Role.BETRIEB, Role.USER],
  },
});

defineOptions({
  name: "AppsDetail",
});

export type AppProcessType = AppProcessDetailDTO;

const { t } = useI18n();
const route = useRoute();
const appStore = useAppStore();
const router = useRouter();

const appId = computed(() => {
  const id = (route.params as { id?: string | string[] }).id;
  return Number(Array.isArray(id) ? id[0] : id);
});

const cachedApp = appStore.apps.find((a) => a.id === appId.value) as
  AppDetailDTO | undefined;

const app = ref<AppDetailDTO>(
  cachedApp ?? {
    id: appId.value,
    name: "",
    isInternal: false,
    appProcesses: [],
  }
);

const isLoading = ref<boolean>(!cachedApp);
const activeTab = ref<string | number>("details");
const openProcessIds = ref<number[]>([]);

const openProcessTabs = computed<AppProcessType[]>(() => {
  const allProcesses = app.value.appProcesses ?? [];
  return openProcessIds.value
    .map((id) => allProcesses.find((p) => p.id === id))
    .filter((p): p is AppProcessType => Boolean(p));
});

const selectedView = ref<"control" | "public">("control");

const { getOptions, getTitle } = useEnum();

const visibilityOptions = computed(() => getOptions("visibility", Visibility));

const visibilityTitle = computed(() =>
  getTitle("visibility", app.value.visibility)
);

function getVisibilityColor(visibility?: string): string {
  switch (visibility?.toUpperCase()) {
    case "PUBLIC":
      return "medium-emphasis";
    case "SERVICE":
      return "warning";
    case "PRIVATE":
      return "error";
    default:
      return "secondary";
  }
}

const visibilityColor = computed(() =>
  getVisibilityColor(app.value.visibility)
);

function getVisibilityIcon(visibility?: string): string {
  switch (visibility?.toUpperCase()) {
    case "PUBLIC":
      return mdiEye;
    case "SERVICE":
      return mdiEyeLockOpen;
    case "PRIVATE":
      return mdiEyeLock;
    default:
      return mdiEye;
  }
}

const iconVisibility = computed(() => getVisibilityIcon(app.value.visibility));

async function onVisibilityChange(newVisibility: Visibility) {
  if (app.value.visibility === newVisibility) return;
  app.value.visibility = newVisibility;
  await handleUpdateApp({ visibility: newVisibility });
}

function getProcessTabOs(proc: AppProcessType): string {
  const os = proc.os?.toUpperCase();
  if (os === "IOS" || os === "APPLE") return mdiApple;
  if (os === "ANDROID") return mdiAndroid;
  return mdiCogOutline;
}

function getProcessTabTitle(proc: AppProcessType): string {
  if (proc.description?.trim()) return proc.description;
  return `Prozess #${proc.id}`;
}

function openProcessTab(proc: AppProcessType) {
  if (proc.id === undefined) return;

  if (!app.value.appProcesses) {
    app.value.appProcesses = [];
  }

  const existingIdx = app.value.appProcesses.findIndex((p) => p.id === proc.id);
  if (existingIdx === -1) {
    app.value.appProcesses.push(proc);
  } else {
    app.value.appProcesses[existingIdx] = {
      ...app.value.appProcesses[existingIdx],
      ...proc,
    };
  }

  if (!openProcessIds.value.includes(proc.id)) {
    openProcessIds.value.push(proc.id);
  }

  activeTab.value = proc.id;
}

function closeProcessTab(processId?: number) {
  if (processId === undefined) return;

  const idx = openProcessIds.value.indexOf(processId);
  if (idx !== -1) {
    openProcessIds.value.splice(idx, 1);
    if (activeTab.value === processId) {
      activeTab.value = "details";
    }
  }
}

function handleAddProcess() {
  console.debug("Add process clicked for app:", app.value.id);
}

async function handleUpdateApp(updatedFields: Partial<AppDetailDTO>) {
  if (!app.value.id) return;

  const id = app.value.id;
  const updatedApp: AppDetailDTO = {
    ...app.value,
    ...updatedFields,
    id,
  };

  app.value = updatedApp;
  await appStore.updateApp(id, updatedApp);
}

function handleUpdateProcess(
  processId: number | undefined,
  updatedFields: Partial<AppProcessType>
) {
  if (!processId || !app.value.appProcesses) return;

  const idx = app.value.appProcesses.findIndex((p) => p.id === processId);
  if (idx !== -1) {
    app.value.appProcesses[idx] = {
      ...app.value.appProcesses[idx],
      ...updatedFields,
    };
    app.value.appProcesses = [...app.value.appProcesses];
  }
}

onMounted(async () => {
  if (Number.isNaN(appId.value)) {
    redirectToNotFound();
    return;
  }

  try {
    isLoading.value = true;
    const fetchedApp = await appStore.getApp(appId.value);
    if (!fetchedApp) {
      redirectToNotFound();
      return;
    }

    app.value = fetchedApp;

    if (route.query.process && app.value.appProcesses) {
      const proc = app.value.appProcesses.find(
        (p) => p.id === Number(route.query.process)
      );
      if (proc) openProcessTab(proc);
    }
  } catch {
    redirectToNotFound();
  } finally {
    isLoading.value = false;
  }
});

function redirectToNotFound() {
  router.replace({
    name: "/[...catchAll]",
    params: { catchAll: route.path.substring(1) },
  });
}

watch(activeTab, (newTab) => {
  const query = { ...route.query };

  if (newTab && newTab !== "details") {
    query.process = String(newTab);
  } else {
    delete query.process;
  }

  router.replace({ query });
});
</script>

<style scoped>
.store-icon {
  border: 2px dashed rgba(var(--v-theme-on-surface), 0.3);
}

:deep(.v-tab .v-btn__overlay) {
  border-top-left-radius: inherit;
  border-top-right-radius: inherit;
}
</style>
