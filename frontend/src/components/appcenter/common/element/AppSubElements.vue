<template>
  <div class="d-flex align-center">
    <v-chip
      v-if="app.isInternal"
      class="mr-3 font-weight-medium"
      color="internal"
      :title="t('views.detail.appTab.info.isInternal')"
    >
      {{ t("views.detail.appTab.info.isInternal") }}
    </v-chip>

    <div
      v-if="updates && versionInfo"
      class="d-flex align-center mr-3 text-no-wrap"
      :title="t('views.updates.typeTitle', { type: updateTypeTitle })"
    >
      <p class="text-medium-emphasis my-0 mr-1">
        {{ versionInfo.prevLatestVersion }}
      </p>
      <v-icon
        :icon="mdiArrowRight"
        :color="
          updateType === UpdateType.MAJOR
            ? THEME_COLORS.ERROR
            : THEME_COLORS.SUCCESS
        "
      />
      <p class="text-medium-emphasis my-0 ml-1">
        {{ versionInfo.latestVersion }}
      </p>
    </div>

    <p
      v-if="!updates && resolvedEKey"
      class="text-medium-emphasis text-truncate mr-3 my-0"
      :title="resolvedEKey"
    >
      {{ resolvedEKey }}
    </p>

    <visibility-icon
      v-if="app.visibility && isPrivileged && !compact"
      class="mr-3"
      :visibility="app.visibility"
    />

    <priority-icon
      v-if="app.priority && isPrivileged && !compact"
      class="mr-3"
      :priority="app.priority"
    />

    <v-menu
      v-if="processes.length > 0"
      open-on-hover
      :open-delay="0"
      :close-delay="150"
      :close-on-content-click="false"
      max-width="500"
    >
      <template #activator="{ props: menuProps }">
        <div
          v-bind="menuProps"
          class="d-flex align-center cursor-pointer"
          @click.stop
        >
          <v-icon
            v-if="processes.length > 1"
            :icon="mdiDotsHorizontal"
          />
          <status-icon
            v-else-if="primaryStatus"
            :status="primaryStatus"
          />
          <v-icon
            v-else
            :icon="mdiHelpCircleOutline"
            :color="STATUS_INDICATORS.ERROR"
          />
        </div>
      </template>

      <v-card class="pa-3">
        <div class="d-flex align-center mb-2">
          <span class="text-caption font-weight-bold">
            {{ t("views.detail.appTab.processes.title") }}
          </span>
          <v-chip
            variant="tonal"
            color="primary"
            rounded="lg"
            class="font-weight-bold mx-2"
          >
            {{ processes.length }}
          </v-chip>
        </div>
        <process-element
          v-for="proc in processes"
          :key="proc.id"
          :process="proc"
          @click="onProcessClick(proc)"
        />
      </v-card>
    </v-menu>

    <v-icon
      v-else
      :icon="mdiProgressAlert"
      :color="STATUS_INDICATORS.ERROR"
    />
  </div>
</template>

<script setup lang="ts">
import type { AppProcessSummaryDTO } from "@/api/generated/appdash-backend/models/AppProcessSummaryDTO";
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import {
  mdiArrowRight,
  mdiDotsHorizontal,
  mdiHelpCircleOutline,
  mdiProgressAlert,
} from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import { UpdateType } from "@/api/generated/appdash-backend/models/UpdateType";
import PriorityIcon from "@/components/appcenter/common/element/PriorityIcon.vue";
import ProcessElement from "@/components/appcenter/common/element/ProcessElement.vue";
import StatusIcon from "@/components/appcenter/common/element/StatusIcon.vue";
import VisibilityIcon from "@/components/appcenter/common/element/VisibilityIcon.vue";
import { useEnum } from "@/composables/useEnum";
import { usePermissions } from "@/composables/usePermissions";
import { EnumName, ROUTES, STATUS_INDICATORS, THEME_COLORS } from "@/constants";
import { formatEKey } from "@/util/formatter";

interface VersionInfo {
  prevLatestVersion: string;
  latestVersion: string;
}

function getVersionInfo(target: AppSummaryDTO): VersionInfo | null {
  if (
    "prevLatestVersion" in target &&
    "latestVersion" in target &&
    typeof target.prevLatestVersion === "string" &&
    typeof target.latestVersion === "string" &&
    target.prevLatestVersion.length > 0 &&
    target.latestVersion.length > 0
  ) {
    return {
      prevLatestVersion: target.prevLatestVersion,
      latestVersion: target.latestVersion,
    };
  }
  return null;
}

const {
  app,
  updates = false,
  compact = false,
} = defineProps<{
  app: AppSummaryDTO;
  updates?: boolean;
  compact?: boolean;
}>();

const { t } = useI18n();
const { getTitle } = useEnum();
const router = useRouter();

const { isPrivileged } = usePermissions();

const versionInfo = computed(() => getVersionInfo(app));

const resolvedEKey = computed(() => formatEKey(app.id) || "");

const processes = computed<AppProcessSummaryDTO[]>(() => {
  return app.appProcesses ?? [];
});

const primaryStatus = computed(() => {
  return processes.value[0]?.status;
});

function onProcessClick(proc: AppProcessSummaryDTO) {
  if (!app.id) return;

  void router.push({
    path: `${ROUTES.APPS}/${app.id}`,
    query: proc.id !== undefined ? { process: String(proc.id) } : undefined,
  });
}

function getUpdateType(oldVer?: string, newVer?: string): UpdateType {
  if (!oldVer || !newVer) return UpdateType.INITIAL;

  const oldParts = oldVer.split(".");
  const newParts = newVer.split(".");

  for (let i = 0; i < Math.min(oldParts.length, newParts.length); i++) {
    if (oldParts[i] !== newParts[i]) {
      return i === 0 ? UpdateType.MAJOR : UpdateType.MINOR;
    }
  }

  return UpdateType.MINOR;
}

const updateType = computed(() =>
  getUpdateType(
    versionInfo.value?.prevLatestVersion,
    versionInfo.value?.latestVersion
  )
);

const updateTypeTitle = computed(() =>
  getTitle(EnumName.UPDATE_TYPE, updateType.value)
);
</script>
