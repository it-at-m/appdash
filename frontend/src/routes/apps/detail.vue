<template>
  <not-found-state v-if="isNotFound" />

  <v-container
    v-else
    class="pa-4"
  >
    <div>
      <app-detail-header
        v-model:selected-view="selectedView"
        :app="app"
        :is-initial-loading="isInitialLoading"
        :is-admin="isAdmin"
        :is-privileged="isPrivileged"
        @change-visibility="onVisibilityChange"
      />

      <div v-if="isPrivileged && selectedView === DetailViewMode.CONTROL">
        <v-tabs
          v-model="activeTab"
          density="comfortable"
          class="border-b mb-4"
          show-arrows
        >
          <v-tab
            value="details"
            :prepend-icon="mdiLayers"
            class="font-weight-medium"
          >
            <span>{{ t("views.detail.title") }}</span>
          </v-tab>

          <v-tab
            v-for="proc in openProcessTabs"
            :key="proc.id"
            :value="proc.id"
            :prepend-icon="getProcessOsIcon(proc.os)"
            class="font-weight-medium"
          >
            <span class="text-truncate">
              <clients-element
                :clients="proc.clientInfos"
                :fallback="getProcessTabTitle(proc)"
              />
            </span>

            <v-btn
              :icon="mdiClose"
              class="ml-2 mr-n2"
              :title="t('common.actions.close')"
              :aria-label="t('common.actions.close')"
              @click.stop="closeProcessTab(proc.id)"
            />
          </v-tab>
        </v-tabs>

        <v-tabs-window v-model="activeTab">
          <v-tabs-window-item value="details">
            <app-details-tab
              :app="app"
              :is-admin="isAdmin"
              :save-app="handleUpdateApp"
              @open-process="openProcessTab"
              @update:app="handleUpdateApp"
            />
          </v-tabs-window-item>

          <v-tabs-window-item
            v-for="proc in openProcessTabs"
            :key="proc.id"
            :value="proc.id"
          >
            <app-process-tab
              :app-id="app.id"
              :process="proc"
              :is-admin="isAdmin"
              :current-username="currentUsername"
              :save-process="
                (updated, options) =>
                  handleUpdateProcess(proc.id, updated, options)
              "
              @update:process="handleUpdateProcess(proc.id, $event)"
            />
          </v-tabs-window-item>
        </v-tabs-window>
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
import type { Visibility } from "@/api/generated/appdash-backend/models/Visibility";
import type { SaveUpdateOptions } from "@/composables/useApiAction";

import { mdiClose, mdiLayers } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute, useRouter } from "vue-router";

import AppDetailsTab from "@/components/appcenter/apps/AppDetailsTab.vue";
import AppProcessTab from "@/components/appcenter/apps/AppProcessTab.vue";
import AppPublicView from "@/components/appcenter/apps/AppPublicView.vue";
import AppDetailHeader from "@/components/appcenter/apps/detail/AppDetailHeader.vue";
import ClientsElement from "@/components/appcenter/common/element/ClientsElement.vue";
import NotFoundState from "@/components/common/NotFoundState.vue";
import { usePermissions } from "@/composables/usePermissions";
import { DetailViewMode } from "@/constants";
import { useAppStore } from "@/stores/app";
import { useAppHistoryStore } from "@/stores/appHistory";
import { useProcessStore } from "@/stores/process";
import { useUserInfoStore } from "@/stores/userinfo";
import { Role } from "@/types/Role";
import { getProcessOsIcon } from "@/util/timeline";

definePage({
  path: "/apps/:id",
  meta: {
    titleKey: "views.detail.title",
    hasAnyRole: [Role.ADMIN, Role.BETRIEB, Role.USER],
  },
});

defineOptions({
  name: "AppsDetail",
});

export type AppProcessType = AppProcessDetailDTO;

const { t } = useI18n();
const route = useRoute();
const router = useRouter();
const appStore = useAppStore();
const historyStore = useAppHistoryStore();
const processStore = useProcessStore();
const userInfoStore = useUserInfoStore();
const { isAdmin, isPrivileged } = usePermissions();

const currentUsername = computed(
  () => userInfoStore.userInfo?.preferred_username || ""
);

const appId = computed(() => {
  const param = "id" in route.params ? route.params.id : undefined;
  const raw = Array.isArray(param) ? param[0] : param;
  if (!raw) return Number.NaN;
  const parsed = Number(raw);
  return Number.isInteger(parsed) && parsed > 0 ? parsed : Number.NaN;
});

const app = computed<AppDetailDTO>(() => {
  if (appStore.currentApp?.id === appId.value) {
    return appStore.currentApp;
  }
  const cached = appStore.apps.find((a) => a.id === appId.value) as
    AppDetailDTO | undefined;
  return (
    cached ?? {
      id: Number.isNaN(appId.value) ? undefined : appId.value,
      name: "",
      isInternal: false,
      appProcesses: [],
    }
  );
});

const isInitialLoading = ref(false);
const isNotFound = ref(false);
const activeTab = ref<string | number>("details");
const openProcessIds = ref<number[]>([]);
const selectedView = ref<DetailViewMode>(
  isPrivileged.value ? DetailViewMode.CONTROL : DetailViewMode.PUBLIC
);

let activeLoadId = 0;

const openProcessTabs = computed<AppProcessDetailDTO[]>(() => {
  const processMap = new Map<number, AppProcessDetailDTO>();
  for (const proc of app.value.appProcesses ?? []) {
    if (proc.id != null) {
      processMap.set(proc.id, proc);
    }
  }
  return openProcessIds.value
    .map((id) => processMap.get(id))
    .filter((p): p is AppProcessDetailDTO => p !== undefined);
});

async function onVisibilityChange(newVisibility: Visibility) {
  if (!isAdmin.value || app.value.visibility === newVisibility) return;
  await handleUpdateApp({ visibility: newVisibility });
}

function getProcessTabTitle(proc: AppProcessDetailDTO): string {
  return t("common.element.processTitle", { id: proc.id });
}

function openProcessTab(proc: AppProcessDetailDTO) {
  if (proc.id == null) return;

  if (!openProcessIds.value.includes(proc.id)) {
    openProcessIds.value.push(proc.id);
  }

  activeTab.value = proc.id;
}

function closeProcessTab(processId?: number) {
  if (processId == null) return;

  const idx = openProcessIds.value.indexOf(processId);
  if (idx !== -1) {
    openProcessIds.value.splice(idx, 1);
    if (activeTab.value === processId) {
      activeTab.value = "details";
    }
  }
}

async function handleUpdateApp(
  updatedFields: Partial<AppDetailDTO>,
  options?: SaveUpdateOptions
): Promise<boolean> {
  if (!isAdmin.value || app.value.id == null) return false;

  const payload: AppDetailDTO = { ...app.value, ...updatedFields };
  delete payload.appProcesses;
  return Boolean(await appStore.updateApp(app.value.id, payload, options));
}

async function handleUpdateProcess(
  processId: number | undefined,
  updatedFields: Partial<AppProcessDetailDTO>,
  options?: SaveUpdateOptions
): Promise<boolean> {
  if (!isAdmin.value || processId == null || app.value.id == null) return false;

  const existing = (app.value.appProcesses ?? []).find(
    (p) => p.id === processId
  );
  if (!existing) return false;

  const statusChanged =
    updatedFields.status !== undefined &&
    updatedFields.status !== existing.status;

  return Boolean(
    await processStore.updateProcess(
      app.value.id,
      processId,
      {
        ...existing,
        ...updatedFields,
      },
      {
        invalidateTimeline: statusChanged,
        ...options,
      }
    )
  );
}

async function loadApp(id: number) {
  const loadId = ++activeLoadId;
  const requestedProcessId =
    typeof route.query.process === "string"
      ? Number(route.query.process)
      : Number.NaN;

  isNotFound.value = false;
  isInitialLoading.value = true;
  openProcessIds.value = [];
  activeTab.value = "details";

  if (Number.isNaN(id)) {
    isInitialLoading.value = false;
    isNotFound.value = true;
    return;
  }

  try {
    if (isPrivileged.value) {
      historyStore.invalidate(id);
    }
    const result = await appStore.getApp(id);
    if (loadId !== activeLoadId) return;

    if (!result.ok) {
      if (result.status === 404) {
        isNotFound.value = true;
      }
      return;
    }

    const fetchedApp = result.data;

    if (
      isPrivileged.value &&
      !Number.isNaN(requestedProcessId) &&
      fetchedApp.appProcesses
    ) {
      const proc = fetchedApp.appProcesses.find(
        (p) => p.id === requestedProcessId
      );
      if (proc) openProcessTab(proc);
    } else if (!isPrivileged.value && route.query.process !== undefined) {
      const query = { ...route.query };
      delete query.process;
      void router.replace({ query });
    }
  } finally {
    if (loadId === activeLoadId) {
      isInitialLoading.value = false;
    }
  }
}

watch(
  isPrivileged,
  (privileged) => {
    if (!privileged) {
      selectedView.value = DetailViewMode.PUBLIC;
      openProcessIds.value = [];
      activeTab.value = "details";
      if (route.query.process !== undefined) {
        const query = { ...route.query };
        delete query.process;
        void router.replace({ query });
      }
    }
  },
  { immediate: true }
);

watch(
  appId,
  (newId) => {
    void loadApp(newId);
  },
  { immediate: true }
);

watch(
  () => app.value.appProcesses,
  (processes) => {
    if (!openProcessIds.value.length) return;
    const validIds = new Set(
      (processes ?? [])
        .map((p) => p.id)
        .filter((id): id is number => id != null)
    );
    const filtered = openProcessIds.value.filter((id) => validIds.has(id));
    if (filtered.length !== openProcessIds.value.length) {
      openProcessIds.value = filtered;
      if (
        typeof activeTab.value === "number" &&
        !validIds.has(activeTab.value)
      ) {
        activeTab.value = "details";
      }
    }
  }
);

watch(activeTab, (newTab) => {
  if (isInitialLoading.value) return;

  const currentProcess =
    typeof route.query.process === "string" ? route.query.process : undefined;
  const nextProcess =
    newTab && newTab !== "details" ? String(newTab) : undefined;

  if (currentProcess === nextProcess) return;

  const query = { ...route.query };
  if (nextProcess) {
    query.process = nextProcess;
  } else {
    delete query.process;
  }

  void router.replace({ query });
});
</script>
