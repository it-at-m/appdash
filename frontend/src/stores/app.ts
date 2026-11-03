import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { AppRevisionDTO } from "@/api/generated/appdash-backend/models/AppRevisionDTO";
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import { defineStore } from "pinia";
import { ref } from "vue";

import { ApiFactory } from "@/api/ApiFactory";
import { AppsApi } from "@/api/generated/appdash-backend/apis/AppsApi";
import { ProcessesApi } from "@/api/generated/appdash-backend/apis/ProcessesApi";
import { logger } from "@/plugins/logger";
import { useNotificationStore } from "@/stores/notification";

const log = logger.withTag("AppStore");

const appsApi = ApiFactory.getInstance(AppsApi);
const processesApi = ApiFactory.getInstance(ProcessesApi);

export const useAppStore = defineStore("appStore", () => {
  const apps = ref<AppSummaryDTO[]>([]);
  const currentApp = ref<AppDetailDTO | null>(null);

  const isLoading = ref<boolean>(false);
  const error = ref<string | null>(null);

  const notificationStore = useNotificationStore();

  async function runWithLoading<T>(
    action: () => Promise<T>,
    errorMessage: string,
    successMessage?: string
  ): Promise<T | null> {
    isLoading.value = true;
    error.value = null;

    try {
      const response = await action();
      if (successMessage) {
        notificationStore.success(successMessage);
      }
      return response;
    } catch (err) {
      error.value = errorMessage;
      log.error(errorMessage, err);
      notificationStore.error(errorMessage, "App-Service");
      return null;
    } finally {
      isLoading.value = false;
    }
  }

  function mutateProcesses(
    appId: number,
    updateFn: (processes: AppProcessDetailDTO[]) => AppProcessDetailDTO[]
  ) {
    if (currentApp.value?.id === appId) {
      currentApp.value.appProcesses = updateFn(
        currentApp.value.appProcesses ?? []
      );
    }

    const targetApp = apps.value.find((a) => a.id === appId);
    if (targetApp && Array.isArray(targetApp.appProcesses)) {
      targetApp.appProcesses = updateFn(
        targetApp.appProcesses as AppProcessDetailDTO[]
      );
    }
  }

  async function getAllApps(page = 0, size = 20): Promise<AppSummaryDTO[]> {
    const response = await runWithLoading(
      () => appsApi.getAllApps({ page, size }),
      "Fehler beim Laden der App-Liste."
    );

    if (response) {
      apps.value = response;
      log.debug(`Loaded ${response.length} apps (page ${page})`);
      return response;
    }
    return [];
  }

  async function getApp(id: number): Promise<AppDetailDTO | null> {
    const response = await runWithLoading(
      () => appsApi.getAppById({ id }),
      `App mit ID ${id} konnte nicht geladen werden.`
    );

    if (response) {
      currentApp.value = response;
      log.debug(`Loaded app [id: ${id}, name: ${response.name}]`);
    }
    return response;
  }

  async function createApp(
    appDetailDTO: AppDetailDTO
  ): Promise<AppDetailDTO | null> {
    const response = await runWithLoading(
      () => appsApi.createApp({ appDetailDTO }),
      "App konnte nicht erstellt werden.",
      `App "${appDetailDTO.name}" erfolgreich erstellt.`
    );

    if (response) {
      await getAllApps();
    }
    return response;
  }

  async function updateApp(
    id: number,
    appDetailDTO: AppDetailDTO
  ): Promise<AppDetailDTO | null> {
    const response = await runWithLoading(
      () => appsApi.updateApp({ id, appDetailDTO }),
      "App konnte nicht aktualisiert werden.",
      `App "${appDetailDTO.name}" erfolgreich aktualisiert.`
    );

    if (response) {
      currentApp.value = response;
      const index = apps.value.findIndex((a) => a.id === id);
      if (index !== -1) {
        apps.value[index] = response;
      }
    }
    return response;
  }

  async function deleteApp(id: number): Promise<boolean> {
    const response = await runWithLoading(
      () => appsApi.deleteApp({ id }),
      "App konnte nicht gelöscht werden.",
      "App erfolgreich gelöscht."
    );

    if (response !== null) {
      await getAllApps();
      return true;
    }
    return false;
  }

  async function createProcess(
    appId: number,
    appProcessDetailDTO: AppProcessDetailDTO
  ): Promise<AppProcessDetailDTO | null> {
    const response = await runWithLoading(
      () => processesApi.createAppProcess({ appId, appProcessDetailDTO }),
      "Prozess konnte nicht angelegt werden.",
      "Prozess erfolgreich angelegt."
    );

    if (response) {
      mutateProcesses(appId, (list) => [...list, response]);
    }
    return response;
  }

  async function updateProcess(
    appId: number,
    processId: number,
    appProcessDetailDTO: AppProcessDetailDTO
  ): Promise<AppProcessDetailDTO | null> {
    const response = await runWithLoading(
      () =>
        processesApi.updateAppProcess({
          appId,
          processId,
          appProcessDetailDTO,
        }),
      "Prozess konnte nicht aktualisiert werden.",
      "Prozess erfolgreich aktualisiert."
    );

    if (response) {
      mutateProcesses(appId, (list) =>
        list.map((p) => (p.id === processId ? { ...p, ...response } : p))
      );
    }
    return response;
  }

  async function deleteProcess(
    appId: number,
    processId: number
  ): Promise<boolean> {
    const response = await runWithLoading(
      () => processesApi.deleteAppProcess({ appId, processId }),
      "Prozess konnte nicht gelöscht werden.",
      "Prozess gelöscht."
    );

    if (response !== null) {
      mutateProcesses(appId, (list) => list.filter((p) => p.id !== processId));
      return true;
    }
    return false;
  }

  async function getAppHistory(id: number): Promise<AppRevisionDTO[]> {
    const response = await runWithLoading(
      () => appsApi.getAppHistory({ id }),
      `Änderungshistorie für App mit ID ${id} konnte nicht geladen werden.`
    );
    return response ?? [];
  }

  return {
    apps,
    currentApp,
    isLoading,
    error,
    getAllApps,
    getApp,
    createApp,
    updateApp,
    deleteApp,
    createProcess,
    updateProcess,
    deleteProcess,
    getAppHistory,
  };
});
