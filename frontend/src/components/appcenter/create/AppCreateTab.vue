<template>
  <v-form
    id="create-app-form"
    ref="formRef"
    @submit.prevent="handleSubmit"
  >
    <base-widget-card
      :title="t('views.create.app.sectionSetup')"
      :icon="mdiCog"
      :default-height="false"
      class="mb-4"
    >
      <v-row>
        <v-col
          v-for="mode in setupModes"
          :key="mode.value"
          cols="12"
          sm="6"
        >
          <selectable-option-card
            :title="mode.title"
            :description="mode.desc"
            :icon="mode.icon"
            :selected="setupMode === mode.value"
            :variant="
              mode.value === AppSetupMode.AUTO
                ? OptionCardVariant.GRADIENT
                : OptionCardVariant.DEFAULT
            "
            @select="setSetupMode(mode.value)"
          />
        </v-col>
      </v-row>
    </base-widget-card>

    <base-widget-card
      :title="t('views.create.app.sectionApp')"
      :icon="mdiInformation"
      :default-height="false"
      class="mb-4"
    >
      <v-text-field
        v-if="setupMode === AppSetupMode.AUTO"
        v-model="form.storeUrl"
        :label="t('views.create.app.storeUrlLabel')"
        :placeholder="t('views.create.app.storeUrlPlaceholder')"
        class="mb-3"
        :rules="[rules.required, rules.storeUrl]"
        clearable
        @update:model-value="onStoreUrlChanged"
      >
        <template #prepend>
          <div
            class="d-flex align-center justify-center"
            style="width: 32px; height: 32px"
          >
            <v-icon
              v-if="detectedOs"
              :icon="detectedOs === OS.ANDROID ? mdiGooglePlay : mdiApple"
              size="26"
              color="primary"
            />
            <v-icon
              v-else
              :icon="mdiStorefront"
              class="text-disabled"
            />
          </div>
        </template>
      </v-text-field>

      <v-row density="compact">
        <v-col>
          <v-text-field
            v-model="form.name"
            :label="t('views.create.app.appNameLabel')"
            :rules="[rules.required]"
          />
        </v-col>

        <template v-if="setupMode === AppSetupMode.MANUAL">
          <v-col md="6">
            <v-text-field
              v-model="form.bundleId"
              :label="t('views.detail.appTab.info.bundleId')"
              :placeholder="t('views.detail.appTab.info.bundleIdPlaceholder')"
            />
          </v-col>
          <v-col md="6">
            <v-text-field
              v-model="form.appstoreId"
              :label="t('views.detail.appTab.info.appstoreId')"
              :placeholder="t('views.detail.appTab.info.appstoreIdPlaceholder')"
            />
          </v-col>
        </template>

        <v-col md="4">
          <v-select
            v-model="form.category"
            :label="t('views.detail.appTab.info.category')"
            :items="categoryOptions"
            :rules="[rules.required]"
          />
        </v-col>

        <v-col md="4">
          <v-select
            v-model="form.mbuc"
            :label="t('views.detail.appTab.info.mbuc')"
            :items="mbucOptions"
            :rules="[rules.required]"
          />
        </v-col>

        <v-col md="4">
          <v-select
            v-model="form.visibility"
            :label="t('views.detail.appTab.info.visibility')"
            :items="visibilityOptions"
            :rules="[rules.required]"
          />
        </v-col>

        <v-col v-if="setupMode === AppSetupMode.MANUAL">
          <v-switch
            v-model="form.isInternal"
            color="internal"
            :label="t('views.detail.appTab.info.isInternal')"
          />
        </v-col>
      </v-row>
    </base-widget-card>

    <base-widget-card
      :title="t('views.create.app.sectionProcess')"
      :icon="mdiAirplaneTakeoff"
      :default-height="false"
      class="mb-4"
    >
      <v-row density="compact">
        <v-col>
          <v-autocomplete
            v-model="form.selectedClientKeys"
            :label="t('views.detail.processTab.info.clientInfos')"
            :items="clientOptions"
            multiple
            clearable
            :disabled="!isClientSelectionEnabled"
          />
        </v-col>

        <template v-if="hasProcess">
          <v-col md="4">
            <v-select
              v-model="effectiveProcessOs"
              :label="t('views.detail.processTab.info.os')"
              :items="osOptions"
              :disabled="setupMode === AppSetupMode.AUTO"
              :rules="[rules.required]"
            />
          </v-col>

          <v-col md="4">
            <v-select
              v-model="form.processStatus"
              :label="t('views.detail.processTab.info.status')"
              :items="statusOptions"
              :rules="[rules.required]"
            />
          </v-col>

          <v-col
            md="4"
            class="d-flex align-center ga-4"
          >
            <v-switch
              v-model="form.isPilot"
              color="pilot"
              :label="t('views.detail.processTab.info.isPilot')"
              hide-details
            />
            <v-switch
              v-model="form.isCritical"
              color="critical"
              :label="t('views.detail.processTab.info.isCritical')"
              hide-details
            />
          </v-col>
        </template>
      </v-row>
    </base-widget-card>

    <save-leave-dialog :dirty="hasUnsavedChanges" />
  </v-form>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { Category } from "@/api/generated/appdash-backend/models/Category";
import type { Client } from "@/api/generated/appdash-backend/models/Client";
import type { Mbuc } from "@/api/generated/appdash-backend/models/Mbuc";
import type { Priority } from "@/api/generated/appdash-backend/models/Priority";
import type { Status } from "@/api/generated/appdash-backend/models/Status";
import type { Visibility } from "@/api/generated/appdash-backend/models/Visibility";
import type { VForm } from "vuetify/components";

import {
  mdiAirplaneTakeoff,
  mdiApple,
  mdiCog,
  mdiGooglePlay,
  mdiInformation,
  mdiStorefront,
  mdiTuneVariant,
} from "@mdi/js";
import { computed, reactive, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import { OS } from "@/api/generated/appdash-backend/models/OS";
import SelectableOptionCard, {
  OptionCardVariant,
} from "@/components/appcenter/common/element/SelectableOptionCard.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useEnum } from "@/composables/useEnum";
import { useValidationRules } from "@/composables/useValidationRules";
import {
  APP_DEFAULTS,
  AppSetupMode,
  EnumName,
  PROCESS_DEFAULTS,
  ROUTES,
} from "@/constants";
import { useAppStore } from "@/stores/app";
import {
  isValidStoreUrl,
  parseStoreUrl,
  toClientInfoMappings,
} from "@/util/appHelpers";

const emit = defineEmits<{
  "update:canSubmit": [value: boolean];
  "update:isSubmitting": [value: boolean];
}>();

interface FormState {
  name: string;
  storeUrl: string | null;
  bundleId: string;
  appstoreId: string;
  category: Category;
  mbuc: Mbuc;
  visibility: Visibility;
  priority: Priority;
  isInternal: boolean;
  selectedClientKeys: Client[];
  processOs: OS;
  processStatus: Status;
  isPilot: boolean;
  isCritical: boolean;
}

const { t } = useI18n();
const router = useRouter();
const appStore = useAppStore();
const { getOptions } = useEnum();
const { required } = useValidationRules();

const categoryOptions = computed(() => getOptions(EnumName.CATEGORY));
const mbucOptions = computed(() => getOptions(EnumName.MBUC));
const visibilityOptions = computed(() => getOptions(EnumName.VISIBILITY));
const osOptions = computed(() => getOptions(EnumName.OS));
const statusOptions = computed(() => getOptions(EnumName.STATUS));
const clientOptions = computed(() => getOptions(EnumName.CLIENT));

const formRef = ref<VForm | null>(null);
const isSubmitting = ref(false);
const isSubmitted = ref(false);
const setupMode = ref<AppSetupMode>(AppSetupMode.AUTO);
const detectedOs = ref<OS | null>(null);

const setupModes = computed(() => [
  {
    value: AppSetupMode.AUTO,
    title: t("views.create.app.setupAutoTitle"),
    desc: t("views.create.app.setupAutoDesc"),
    icon: mdiStorefront,
  },
  {
    value: AppSetupMode.MANUAL,
    title: t("views.create.app.setupManualTitle"),
    desc: t("views.create.app.setupManualDesc"),
    icon: mdiTuneVariant,
  },
]);

const form = reactive<FormState>({
  name: "",
  storeUrl: "",
  bundleId: "",
  appstoreId: "",
  category: APP_DEFAULTS.CATEGORY,
  mbuc: APP_DEFAULTS.MBUC,
  visibility: APP_DEFAULTS.VISIBILITY,
  priority: APP_DEFAULTS.PRIORITY,
  isInternal: false,
  selectedClientKeys: [],
  processOs: PROCESS_DEFAULTS.OS,
  processStatus: PROCESS_DEFAULTS.STATUS,
  isPilot: false,
  isCritical: false,
});

const hasUnsavedChanges = computed(
  () =>
    !isSubmitted.value &&
    (form.name.trim() !== "" ||
      (form.storeUrl ?? "").trim() !== "" ||
      form.bundleId.trim() !== "" ||
      form.appstoreId.trim() !== "" ||
      form.selectedClientKeys.length > 0 ||
      form.category !== APP_DEFAULTS.CATEGORY ||
      form.mbuc !== APP_DEFAULTS.MBUC ||
      form.visibility !== APP_DEFAULTS.VISIBILITY ||
      form.priority !== APP_DEFAULTS.PRIORITY ||
      form.isInternal !== (setupMode.value === AppSetupMode.MANUAL) ||
      form.processOs !== PROCESS_DEFAULTS.OS ||
      form.processStatus !== PROCESS_DEFAULTS.STATUS ||
      form.isPilot ||
      form.isCritical)
);

const canSubmit = computed(() => {
  if (!form.name.trim()) return false;
  if (setupMode.value === AppSetupMode.AUTO) {
    return Boolean((form.storeUrl ?? "").trim() && detectedOs.value);
  }
  return true;
});

watch(
  canSubmit,
  (val) => {
    emit("update:canSubmit", val);
  },
  { immediate: true }
);

watch(
  isSubmitting,
  (val) => {
    emit("update:isSubmitting", val);
  },
  { immediate: true }
);

const isClientSelectionEnabled = computed(() =>
  setupMode.value === AppSetupMode.AUTO
    ? detectedOs.value !== null
    : form.name.trim().length > 0
);

watch(isClientSelectionEnabled, (enabled) => {
  if (!enabled) form.selectedClientKeys = [];
});

const hasProcess = computed(
  () => isClientSelectionEnabled.value && form.selectedClientKeys.length > 0
);

const effectiveProcessOs = computed({
  get: () =>
    setupMode.value === AppSetupMode.AUTO && detectedOs.value
      ? detectedOs.value
      : form.processOs,
  set: (val: OS) => {
    form.processOs = val;
  },
});

function setSetupMode(mode: AppSetupMode) {
  if (setupMode.value === mode) return;
  setupMode.value = mode;
  form.isInternal = mode === AppSetupMode.MANUAL;
  if (mode === AppSetupMode.MANUAL && detectedOs.value) {
    form.processOs = detectedOs.value;
  }
  formRef.value?.resetValidation();
}

function onStoreUrlChanged(url: string | null) {
  const parsed = parseStoreUrl(url);
  if (!parsed) {
    detectedOs.value = null;
    form.bundleId = "";
    form.appstoreId = "";
    return;
  }

  detectedOs.value = parsed.os;
  form.processOs = parsed.os;
  form.bundleId = parsed.bundleId;
  form.appstoreId = parsed.appstoreId;

  if (!form.name.trim() && parsed.suggestedName) {
    form.name = parsed.suggestedName;
  }
}

const rules = {
  required,
  storeUrl: (v: string | null | undefined) =>
    isValidStoreUrl(v) || t("views.create.validationStoreUrl"),
};

async function handleSubmit() {
  if (isSubmitting.value) return;

  isSubmitting.value = true;
  try {
    const result = await formRef.value?.validate();
    if (!result?.valid || !canSubmit.value) return;

    const payload: AppDetailDTO = {
      name: form.name.trim(),
      bundleId: form.bundleId.trim() || undefined,
      appstoreId: form.appstoreId.trim() || undefined,
      category: form.category,
      mbuc: form.mbuc,
      visibility: form.visibility,
      priority: form.priority,
      isInternal: form.isInternal,
      appProcesses: [],
    };

    if (hasProcess.value) {
      payload.appProcesses = [
        {
          os: effectiveProcessOs.value,
          status: form.processStatus,
          isPilot: form.isPilot,
          isCritical: form.isCritical,
          clientInfos: toClientInfoMappings(
            form.selectedClientKeys,
            clientOptions.value
          ),
        },
      ];
    }

    const created = await appStore.createApp(payload);
    if (created) {
      isSubmitted.value = true;
      await router.push(ROUTES.APPS);
    }
  } finally {
    isSubmitting.value = false;
  }
}
</script>
