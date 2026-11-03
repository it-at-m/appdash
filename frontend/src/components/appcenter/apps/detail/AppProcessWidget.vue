<template>
  <base-widget-card
    :title="t('views.detail.appTab.processes.title')"
    :icon="mdiAirplaneTakeoff"
  >
    <template #append>
      <widget-header-actions
        :is-editing="isAdding"
        :can-save="canSave"
        :count="sortedProcesses.length"
        @add="startAdd"
        @save="saveProcess"
        @cancel="cancelAdd"
      />
    </template>

    <div
      v-if="isAdding"
      class="flex-grow-1 overflow-y-auto px-2 pb-2"
    >
      <v-form
        ref="formRef"
        v-model="isFormValid"
        class="d-flex flex-column fill-height"
        @submit.prevent="saveProcess"
      >
        <div class="text-caption font-weight-bold text-medium-emphasis mb-2">
          {{ t("common.actions.add") }}
        </div>

        <v-autocomplete
          v-model="newProcessForm.selectedClientKeys"
          :label="t('views.detail.processTab.info.client')"
          :items="clientOptions"
          item-title="title"
          item-value="value"
          multiple
          clearable
          class="mb-2"
          :rules="[rules.requiredClients]"
        />

        <v-select
          v-model="newProcessForm.os"
          :label="t('views.detail.processTab.info.os')"
          :items="osOptions"
          item-title="title"
          item-value="value"
          class="mb-2"
          :rules="[rules.required]"
        />

        <v-select
          v-model="newProcessForm.status"
          :label="t('views.detail.processTab.info.status')"
          :items="statusOptions"
          item-title="title"
          item-value="value"
          class="mb-2"
          :rules="[rules.required]"
        />

        <div class="d-flex align-center ga-4 mb-2">
          <v-switch
            v-model="newProcessForm.isPilot"
            color="pilot"
            :label="t('common.pilot')"
          />

          <v-switch
            v-model="newProcessForm.isCritical"
            color="critical"
            :label="t('common.critical')"
          />
        </div>
      </v-form>
    </div>

    <div
      v-else-if="sortedProcesses.length"
      class="flex-grow-1 overflow-y-auto px-2 pb-2"
    >
      <process-element
        v-for="proc in sortedProcesses"
        :key="proc.id"
        :process="proc"
        @click="emit('open-process', proc)"
      />
    </div>

    <widget-empty-state
      v-else
      :icon="mdiCheckboxBlankOff"
      :text="t('views.detail.appTab.processes.empty')"
    >
      <v-btn
        color="primary"
        class="text-none"
        :prepend-icon="mdiPlus"
        @click="startAdd"
      >
        {{ t("common.actions.add") }}
      </v-btn>
    </widget-empty-state>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { InfoMappingDTO } from "@/api/generated/appdash-backend/models/InfoMappingDTO";
import type { AppProcessType } from "@/routes/apps/detail.vue";
import type { VForm } from "vuetify/components";

import { mdiAirplaneTakeoff, mdiCheckboxBlankOff, mdiPlus } from "@mdi/js";
import { computed, reactive, ref } from "vue";
import { useI18n } from "vue-i18n";

import { Client } from "@/api/generated/appdash-backend/models/Client";
import { OS } from "@/api/generated/appdash-backend/models/OS";
import { Status } from "@/api/generated/appdash-backend/models/Status";
import ProcessElement from "@/components/appcenter/common/element/ProcessElement.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import { useEnum } from "@/composables/useEnum";
import { useAppStore } from "@/stores/app";

interface NewProcessState {
  os?: OS;
  status?: Status;
  selectedClientKeys: Client[];
  isPilot: boolean;
  isCritical: boolean;
}

const props = defineProps<{
  app: AppDetailDTO;
}>();

const emit = defineEmits<{
  "open-process": [proc: AppProcessType];
  "update-app": [updated: Partial<AppDetailDTO>];
  "update:app": [updated: Partial<AppDetailDTO>];
}>();

const { t } = useI18n();
const { getOptions } = useEnum();
const appStore = useAppStore();

const effectiveApp = computed<AppDetailDTO>(() => {
  const current = appStore.currentApp;
  if (current !== null && current.id === props.app?.id) {
    return current;
  }
  return props.app;
});

const osOptions = computed(() => getOptions("os", OS));
const statusOptions = computed(() => getOptions("status", Status));
const clientOptions = computed(() => getOptions("client", Client));

const isAdding = ref(false);
const formRef = ref<VForm | null>(null);
const isFormValid = ref(false);

const newProcessForm = reactive<NewProcessState>({
  os: undefined,
  status: undefined,
  selectedClientKeys: [],
  isPilot: false,
  isCritical: false,
});

const sortedProcesses = computed(() => {
  if (!effectiveApp.value.appProcesses) return [];

  return [...effectiveApp.value.appProcesses].sort((a, b) => {
    const osA = a.os ?? "";
    const osB = b.os ?? "";
    const osComparison = osA.localeCompare(osB);
    if (osComparison !== 0) return osComparison;

    const clientA = a.clientInfos?.[0]?.value ?? a.clientInfos?.[0]?.key ?? "";
    const clientB = b.clientInfos?.[0]?.value ?? b.clientInfos?.[0]?.key ?? "";
    const clientComparison = clientA.localeCompare(clientB);
    if (clientComparison !== 0) return clientComparison;

    const idA = String(a.id ?? "");
    const idB = String(b.id ?? "");
    return idA.localeCompare(idB, undefined, { numeric: true });
  });
});

const canSave = computed(() => {
  return (
    Boolean(newProcessForm.os) &&
    Boolean(newProcessForm.status) &&
    newProcessForm.selectedClientKeys.length > 0 &&
    isFormValid.value
  );
});

function startAdd() {
  newProcessForm.os = OS.ANDROID;
  newProcessForm.status = Status.PLANNED;
  newProcessForm.selectedClientKeys = [];
  newProcessForm.isPilot = false;
  newProcessForm.isCritical = false;
  isAdding.value = true;
  formRef.value?.resetValidation();
}

function cancelAdd() {
  isAdding.value = false;
}

async function saveProcess() {
  const appId = effectiveApp.value.id;
  if (!canSave.value || !appId) return;

  const result = await formRef.value?.validate();
  if (!result?.valid) return;

  const clientInfos: InfoMappingDTO[] = newProcessForm.selectedClientKeys.map(
    (key) => {
      const match = clientOptions.value.find((c) => c.value === key);
      return {
        key,
        value: match ? match.title : key,
      };
    }
  );

  const newProcess: AppProcessDetailDTO = {
    os: newProcessForm.os,
    status: newProcessForm.status,
    isPilot: newProcessForm.isPilot,
    isCritical: newProcessForm.isCritical,
    clientInfos,
  };

  const created = await appStore.createProcess(appId, newProcess);
  if (created) {
    emit("open-process", created);
    const updatedData: Partial<AppDetailDTO> = {
      ...effectiveApp.value,
      appProcesses: effectiveApp.value.appProcesses,
    };
    emit("update-app", updatedData);
    emit("update:app", updatedData);
  }

  isAdding.value = false;
}

const rules = {
  required: (v: unknown) =>
    (v !== null && v !== undefined && String(v).trim().length > 0) ||
    t("common.validationRequired"),
  requiredClients: (v: Client[]) =>
    (Array.isArray(v) && v.length > 0) || t("common.validationRequired"),
};
</script>
