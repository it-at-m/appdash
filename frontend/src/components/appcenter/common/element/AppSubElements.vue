<template>
  <div class="d-flex align-center">
    <v-chip
      v-if="app.isInternal"
      class="mr-3 font-weight-medium"
      color="internal"
      :title="t('common.internal')"
    >
      {{ t("common.internal") }}
    </v-chip>

    <div
      v-if="updates && hasVersions"
      class="d-flex align-center mr-3 text-no-wrap"
      :title="`${updateType} Update`"
    >
      <p class="text-medium-emphasis my-0 mr-1">
        {{ versionApp.prevLatestVersion }}
      </p>
      <v-icon
        :icon="mdiArrowRight"
        :color="updateType === 'Major' ? 'error' : 'success'"
      />
      <p class="text-medium-emphasis my-0 ml-1">
        {{ versionApp.latestVersion }}
      </p>
    </div>

    <div
      v-if="isAdmin && !updates && !compact && hasEKeyMissing"
      class="d-flex align-center mr-3"
      title="Fehlender E-Key erkannt"
    >
      <v-icon
        :icon="mdiAlertCircleOutline"
        color="error"
      />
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
            color="error"
          />
        </div>
      </template>

      <v-card class="pa-3">
        <div class="d-flex align-center mb-2">
          <span class="text-caption font-weight-bold">
            {{ t("views.detail.appTab.processes.title") }}
          </span>
          <v-chip
            size="small"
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
      color="error"
    />
  </div>
</template>

<script setup lang="ts">
import type { AppProcessSummaryDTO } from "@/api/generated/appdash-backend/models/AppProcessSummaryDTO";
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import {
  mdiAlertCircleOutline,
  mdiArrowRight,
  mdiDotsHorizontal,
  mdiHelpCircleOutline,
  mdiProgressAlert,
} from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import PriorityIcon from "@/components/appcenter/common/element/PriorityIcon.vue";
import ProcessElement from "@/components/appcenter/common/element/ProcessElement.vue";
import StatusIcon from "@/components/appcenter/common/element/StatusIcon.vue";
import VisibilityIcon from "@/components/appcenter/common/element/VisibilityIcon.vue";
import { usePermissions } from "@/composables/usePermissions";
import { ROUTES } from "@/constants";

interface AppWithVersions extends AppSummaryDTO {
  prevLatestVersion?: string;
  latestVersion?: string;
}

const props = withDefaults(
  defineProps<{
    app: AppSummaryDTO;
    updates?: boolean;
    compact?: boolean;
  }>(),
  {
    updates: false,
    compact: false,
  }
);

const { t } = useI18n();
const router = useRouter();

const { isAdmin, isPrivileged } = usePermissions();

const versionApp = computed(() => props.app as AppWithVersions);
const resolvedEKey = computed(() => props.app.eKey || "");
const hasEKeyMissing = computed(() => !resolvedEKey.value);

const processes = computed<AppProcessSummaryDTO[]>(() => {
  return props.app.appProcesses ?? [];
});

const primaryStatus = computed(() => {
  return processes.value[0]?.status;
});

function onProcessClick(proc: AppProcessSummaryDTO) {
  if (props.app.id) {
    router.push({
      path: `${ROUTES.APPS}/${props.app.id}`,
      query: proc.id ? { process: proc.id } : undefined,
    });
  }
}

const hasVersions = computed(() => {
  return Boolean(
    versionApp.value.prevLatestVersion && versionApp.value.latestVersion
  );
});

function getUpdateType(oldVer?: string, newVer?: string) {
  if (!oldVer || !newVer) return "Initial";

  const oldParts = oldVer.split(".");
  const newParts = newVer.split(".");

  for (let i = 0; i < Math.min(oldParts.length, newParts.length); i++) {
    if (oldParts[i] !== newParts[i]) {
      return i === 0 ? "Major" : "Minor";
    }
  }

  return "Minor";
}

const updateType = computed(() => {
  return getUpdateType(
    versionApp.value.prevLatestVersion,
    versionApp.value.latestVersion
  );
});
</script>
