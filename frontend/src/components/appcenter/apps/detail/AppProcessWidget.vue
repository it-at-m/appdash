<template>
  <base-widget-card
    :title="t('views.detail.appTab.processes.title')"
    :icon="mdiAirplaneTakeoff"
  >
    <template #append>
      <widget-header-actions
        :is-editing="isAdding"
        :can-save="canSave"
        :loading="isSaving"
        :readonly="!canEdit"
        :count="sortedProcesses.length"
        @add="startAdd"
        @save="saveProcess"
        @cancel="cancelAdd"
      />
    </template>

    <div
      v-if="isAdding"
      class="flex-grow-1 overflow-y-auto px-3 py-2"
    >
      <v-form
        ref="processForm"
        v-model="isFormValid"
        class="d-flex flex-column"
        @submit.prevent="saveProcess"
      >
        <div class="text-medium-emphasis mb-2">
          {{ t("common.actions.add") }}
        </div>

        <v-autocomplete
          v-model="newProcessForm.selectedClientKeys"
          :label="t('views.detail.processTab.info.clientInfos')"
          :items="clientOptions"
          multiple
          clearable
          class="mb-2"
          :rules="[rules.requiredClients]"
        />

        <v-select
          v-model="newProcessForm.os"
          :label="t('views.detail.processTab.info.os')"
          :items="osOptions"
          class="mb-2"
          :rules="[rules.required]"
        />

        <v-select
          v-model="newProcessForm.status"
          :label="t('views.detail.processTab.info.status')"
          :items="statusOptions"
          class="mb-2"
          :rules="[rules.required]"
        />

        <div class="d-flex align-center ga-4 mb-2">
          <v-switch
            v-model="newProcessForm.isPilot"
            color="pilot"
            :label="t('views.detail.processTab.info.isPilot')"
          />

          <v-switch
            v-model="newProcessForm.isCritical"
            color="critical"
            :label="t('views.detail.processTab.info.isCritical')"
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
      :icon="mdiAirplaneTakeoff"
      :text="t('views.detail.appTab.processes.empty')"
      class="align-center fill-height"
    >
      <v-btn
        v-if="canEdit"
        :prepend-icon="mdiPlus"
        density="comfortable"
        size="large"
        @click="startAdd"
      >
        {{ t("common.actions.add") }}
      </v-btn>
    </widget-empty-state>

    <save-leave-dialog :dirty="hasUnsavedChanges" />
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { Client } from "@/api/generated/appdash-backend/models/Client";
import type { OS } from "@/api/generated/appdash-backend/models/OS";
import type { Status } from "@/api/generated/appdash-backend/models/Status";
import type { VForm } from "vuetify/components";

import { mdiAirplaneTakeoff, mdiPlus } from "@mdi/js";
import { computed, nextTick, reactive, ref, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import ProcessElement from "@/components/appcenter/common/element/ProcessElement.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useEnum } from "@/composables/useEnum";
import { useValidationRules } from "@/composables/useValidationRules";
import { EnumName, PROCESS_DEFAULTS } from "@/constants";
import { useProcessStore } from "@/stores/process";
import { toClientInfoMappings } from "@/util/appHelpers";

interface NewProcessState {
  os?: OS;
  status?: Status;
  selectedClientKeys: Client[];
  isPilot: boolean;
  isCritical: boolean;
}

const { app, canEdit = true } = defineProps<{
  app: AppDetailDTO;
  canEdit?: boolean;
}>();

const emit = defineEmits<{
  "open-process": [proc: AppProcessDetailDTO];
}>();

const { t, locale } = useI18n();
const { getOptions } = useEnum();
const processStore = useProcessStore();

const osOptions = computed(() => getOptions(EnumName.OS));
const statusOptions = computed(() => getOptions(EnumName.STATUS));
const clientOptions = computed(() => getOptions(EnumName.CLIENT));
const collator = computed(
  () => new Intl.Collator(locale.value, { sensitivity: "base" })
);

const isAdding = ref(false);
const isSaving = ref(false);
const formRef = useTemplateRef<VForm>("processForm");
const isFormValid = ref<boolean | null>(null);

const newProcessForm = reactive<NewProcessState>({
  os: undefined,
  status: undefined,
  selectedClientKeys: [],
  isPilot: false,
  isCritical: false,
});

const sortedProcesses = computed(() => {
  const processes = app.appProcesses;
  if (!processes?.length) return [];

  const cmp = collator.value;

  return [...processes].sort((a, b) => {
    const osComparison = cmp.compare(a.os ?? "", b.os ?? "");
    if (osComparison !== 0) return osComparison;

    const clientA = a.clientInfos?.[0]?.value ?? a.clientInfos?.[0]?.key ?? "";
    const clientB = b.clientInfos?.[0]?.value ?? b.clientInfos?.[0]?.key ?? "";
    const clientComparison = cmp.compare(clientA, clientB);
    if (clientComparison !== 0) return clientComparison;

    return (a.id ?? 0) - (b.id ?? 0);
  });
});

const canSave = computed(() => {
  return (
    Boolean(newProcessForm.os) &&
    Boolean(newProcessForm.status) &&
    newProcessForm.selectedClientKeys.length > 0 &&
    isFormValid.value !== false
  );
});

const hasUnsavedChanges = computed(
  () =>
    isAdding.value &&
    (newProcessForm.os !== PROCESS_DEFAULTS.OS ||
      newProcessForm.status !== PROCESS_DEFAULTS.STATUS ||
      newProcessForm.selectedClientKeys.length > 0 ||
      newProcessForm.isPilot ||
      newProcessForm.isCritical)
);

function startAdd() {
  if (!canEdit) return;
  newProcessForm.os = PROCESS_DEFAULTS.OS;
  newProcessForm.status = PROCESS_DEFAULTS.STATUS;
  newProcessForm.selectedClientKeys = [];
  newProcessForm.isPilot = false;
  newProcessForm.isCritical = false;
  isAdding.value = true;
  void nextTick(() => {
    formRef.value?.resetValidation();
  });
}

function cancelAdd() {
  isAdding.value = false;
}

async function saveProcess() {
  const appId = app.id;
  if (!canSave.value || appId == null || isSaving.value) return;

  const result = await formRef.value?.validate();
  if (!result?.valid) return;

  const newProcess: AppProcessDetailDTO = {
    os: newProcessForm.os,
    status: newProcessForm.status,
    isPilot: newProcessForm.isPilot,
    isCritical: newProcessForm.isCritical,
    clientInfos: toClientInfoMappings(
      newProcessForm.selectedClientKeys,
      clientOptions.value
    ),
  };

  isSaving.value = true;
  try {
    const created = await processStore.createProcess(appId, newProcess);
    if (created) {
      emit("open-process", created);
      isAdding.value = false;
    }
  } finally {
    isSaving.value = false;
  }
}

watch(
  () => app.id,
  () => {
    if (isAdding.value) cancelAdd();
  }
);

const { required, requiredArray } = useValidationRules();
const rules = {
  required,
  requiredClients: requiredArray,
};
</script>
