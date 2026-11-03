<template>
  <v-form
    id="create-app-form"
    ref="formRef"
    v-model="isFormValid"
    @submit.prevent="handleSubmit"
  >
    <teleport to="body">
      <v-btn
        form="create-app-form"
        type="submit"
        size="large"
        density="comfortable"
        variant="elevated"
        :disabled="!canSubmit"
        :loading="isSubmitting"
        class="app-floating-submit"
      >
        {{ t("views.create.app.submit") }}
      </v-btn>
    </teleport>

    <base-widget-card
      :title="t('views.create.app.sectionSetup')"
      :icon="mdiCog"
      :default-height="false"
      class="mb-4"
    >
      <v-row density="compact">
        <v-col
          v-for="mode in setupModes"
          :key="mode.value"
        >
          <v-card
            link
            class="option-card pa-3 fill-height"
            :class="{
              'option-card--gradient-active':
                setupMode === 'auto' && mode.value === 'auto',
              'option-card--active':
                setupMode === 'manual' && mode.value === 'manual',
            }"
            :theme="
              setupMode === 'auto' && mode.value === 'auto' ? 'dark' : undefined
            "
            @click="setSetupMode(mode.value)"
          >
            <div class="d-flex align-center fill-height">
              <v-avatar
                :color="
                  setupMode === mode.value
                    ? mode.value === 'auto'
                      ? 'white'
                      : 'primary'
                    : undefined
                "
                variant="tonal"
                size="40"
                class="mr-3 flex-shrink-0"
              >
                <v-icon :icon="mode.icon" />
              </v-avatar>

              <div class="flex-grow-1 min-width-0">
                <div
                  class="text-subtitle-2 font-weight-bold mb-1"
                  :class="{
                    'text-white': setupMode === 'auto' && mode.value === 'auto',
                  }"
                >
                  {{ mode.title }}
                </div>
                <div
                  class="text-caption"
                  :class="
                    setupMode === 'auto' && mode.value === 'auto'
                      ? 'text-white text-opacity-80'
                      : 'text-medium-emphasis'
                  "
                >
                  {{ mode.desc }}
                </div>
              </div>

              <div class="flex-shrink-0 ml-1">
                <v-icon
                  :icon="mdiCheckCircle"
                  :color="setupMode === 'auto' ? 'white' : 'primary'"
                  :style="{
                    visibility: setupMode === mode.value ? 'visible' : 'hidden',
                  }"
                  aria-hidden="true"
                />
              </div>
            </div>
          </v-card>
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
        v-if="setupMode === 'auto'"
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
        <v-col :md="false">
          <v-text-field
            v-model="form.name"
            :label="t('views.create.app.appNameLabel')"
            :rules="[rules.required]"
          />
        </v-col>

        <template v-if="setupMode === 'manual'">
          <v-col>
            <v-text-field
              v-model="form.bundleId"
              :label="t('views.detail.appTab.info.bundleId')"
              :placeholder="t('views.detail.appTab.info.bundleIdPlaceholder')"
            />
          </v-col>
          <v-col>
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

        <v-col v-if="setupMode === 'manual'">
          <v-switch
            v-model="form.isInternal"
            color="internal"
            :label="t('common.internal')"
            inset
            hide-details="auto"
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
        <v-col :md="false">
          <v-autocomplete
            v-model="form.selectedClientKeys"
            :label="t('views.detail.processTab.info.client')"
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
              :disabled="setupMode === 'auto'"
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
              :label="t('common.pilot')"
              hide-details
            />
            <v-switch
              v-model="form.isCritical"
              color="critical"
              :label="t('common.critical')"
              hide-details
            />
          </v-col>
        </template>
      </v-row>
    </base-widget-card>
  </v-form>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { InfoMappingDTO } from "@/api/generated/appdash-backend/models/InfoMappingDTO";
import type { VForm } from "vuetify/components";

import {
  mdiAirplaneTakeoff,
  mdiApple,
  mdiCheckCircle,
  mdiCog,
  mdiGooglePlay,
  mdiInformation,
  mdiStorefront,
  mdiTuneVariant,
} from "@mdi/js";
import { computed, reactive, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import { Category } from "@/api/generated/appdash-backend/models/Category";
import { Client } from "@/api/generated/appdash-backend/models/Client";
import { Mbuc } from "@/api/generated/appdash-backend/models/Mbuc";
import { OS } from "@/api/generated/appdash-backend/models/OS";
import { Priority } from "@/api/generated/appdash-backend/models/Priority";
import { Status } from "@/api/generated/appdash-backend/models/Status";
import { Visibility } from "@/api/generated/appdash-backend/models/Visibility";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import { useEnum } from "@/composables/useEnum";
import { ROUTES } from "@/constants";
import { useAppStore } from "@/stores/app";
import { toFirstLetterUppercase } from "@/util/formatter";

interface FormState {
  name: string;
  storeUrl: string;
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

const PLAY_STORE_REGEX =
  /play\.google\.com\/store\/apps\/details\?(?:[^&]*&)*id=([a-z0-9._]+)/i;
const APP_STORE_REGEX =
  /(?:apps|itunes)\.apple\.com\/(?:[a-z]{2}(?:-[a-z]{2})?\/)?app\/(?:([^/]+)\/)?id(\d+)/i;

const { t } = useI18n();
const router = useRouter();
const appStore = useAppStore();
const { getOptions } = useEnum();

const DEFAULT_CATEGORY = Category.DEFAULT ?? Object.values(Category)[0];
const DEFAULT_MBUC = Mbuc.USE ?? Object.values(Mbuc)[0];
const DEFAULT_VISIBILITY = Visibility.PUBLIC ?? Object.values(Visibility)[0];
const DEFAULT_PRIORITY = Priority.DEFAULT ?? Object.values(Priority)[0];
const DEFAULT_OS = OS.ANDROID ?? Object.values(OS)[0];
const DEFAULT_STATUS = Status.PLANNED ?? Object.values(Status)[0];

const categoryOptions = computed(() => getOptions("category", Category));
const mbucOptions = computed(() => getOptions("mbuc", Mbuc));
const visibilityOptions = computed(() => getOptions("visibility", Visibility));
const osOptions = computed(() => getOptions("os", OS));
const statusOptions = computed(() => getOptions("status", Status));
const clientOptions = computed(() => getOptions("client", Client));

const formRef = ref<VForm | null>(null);
const isFormValid = ref(false);
const isSubmitting = ref(false);
const setupMode = ref<"auto" | "manual">("auto");
const detectedOs = ref<OS | null>(null);

const setupModes = computed(() => [
  {
    value: "auto" as const,
    title: t("views.create.app.setupAutoTitle"),
    desc: t("views.create.app.setupAutoDesc"),
    icon: mdiStorefront,
  },
  {
    value: "manual" as const,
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
  category: DEFAULT_CATEGORY,
  mbuc: DEFAULT_MBUC,
  visibility: DEFAULT_VISIBILITY,
  priority: DEFAULT_PRIORITY,
  isInternal: false,
  selectedClientKeys: [],
  processOs: DEFAULT_OS,
  processStatus: DEFAULT_STATUS,
  isPilot: false,
  isCritical: false,
});

const canSubmit = computed(() => {
  if (!form.name.trim()) return false;
  if (setupMode.value === "auto") {
    return Boolean(form.storeUrl.trim() && detectedOs.value);
  }
  return true;
});

const isClientSelectionEnabled = computed(() =>
  setupMode.value === "auto"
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
    setupMode.value === "auto" && detectedOs.value
      ? detectedOs.value
      : form.processOs,
  set: (val: OS) => {
    form.processOs = val;
  },
});

function setSetupMode(mode: "auto" | "manual") {
  if (setupMode.value === mode) return;
  setupMode.value = mode;
  if (mode === "manual" && detectedOs.value) {
    form.processOs = detectedOs.value;
  }
  formRef.value?.resetValidation();
}

function onStoreUrlChanged(url: string | null) {
  if (!url) {
    detectedOs.value = null;
    form.bundleId = "";
    form.appstoreId = "";
    return;
  }

  const trimmed = url.trim();
  const playMatch = trimmed.match(PLAY_STORE_REGEX);
  if (playMatch) {
    detectedOs.value = OS.ANDROID;
    form.processOs = OS.ANDROID;
    form.bundleId = playMatch[1] ?? "";
    form.appstoreId = "";

    if (!form.name && form.bundleId) {
      const parts = form.bundleId.split(".");
      const raw = parts[parts.length - 1] ?? form.bundleId;
      form.name = toFirstLetterUppercase(raw);
    }
    return;
  }

  const appleMatch = trimmed.match(APP_STORE_REGEX);
  if (appleMatch) {
    detectedOs.value = OS.IOS;
    form.processOs = OS.IOS;
    form.appstoreId = appleMatch[2] ?? "";
    form.bundleId = "";

    const slug = appleMatch[1];
    if (!form.name && slug) {
      form.name = slug
        .replaceAll("-", " ")
        .replace(/\b\w/g, (c) => c.toUpperCase());
    }
    return;
  }

  detectedOs.value = null;
}

const rules = {
  required: (v: unknown) =>
    (v !== null && v !== undefined && String(v).trim().length > 0) ||
    t("common.validationRequired"),
  storeUrl: (v: string) =>
    !v ||
    PLAY_STORE_REGEX.test(v) ||
    APP_STORE_REGEX.test(v) ||
    t("views.create.validationStoreUrl"),
};

async function handleSubmit() {
  const result = await formRef.value?.validate();
  if (!result?.valid || !canSubmit.value) return;

  isSubmitting.value = true;

  const payload: AppDetailDTO = {
    name: form.name.trim(),
    bundleId: form.bundleId?.trim() || undefined,
    appstoreId: form.appstoreId?.trim() || undefined,
    category: form.category,
    mbuc: form.mbuc,
    visibility: form.visibility,
    priority: form.priority,
    isInternal: form.isInternal,
    appProcesses: [],
  };

  if (hasProcess.value) {
    const clientInfos: InfoMappingDTO[] = form.selectedClientKeys.map(
      (key) => ({
        key,
        value: clientOptions.value.find((c) => c.value === key)?.title ?? key,
      })
    );

    payload.appProcesses = [
      {
        os: effectiveProcessOs.value,
        status: form.processStatus,
        isPilot: form.isPilot,
        isCritical: form.isCritical,
        clientInfos,
      },
    ];
  }

  try {
    const created = await appStore.createApp(payload);
    if (created) {
      await router.push(ROUTES.APPS);
    }
  } finally {
    isSubmitting.value = false;
  }
}
</script>

<style scoped>
.app-floating-submit {
  position: fixed;
  top: 78px;
  right: 16px;
  z-index: 2000;
  transition:
    background-color 0.2s ease,
    opacity 0.2s ease;
}

.option-card {
  border-radius: 12px;
  border: 2px solid rgba(var(--v-theme-on-surface), 0.16);
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease;
}

.option-card:hover {
  border-color: rgba(var(--v-theme-on-surface), 0.38);
}

.option-card--active {
  border-color: rgb(var(--v-theme-primary)) !important;
  background-color: rgba(var(--v-theme-primary), 0.08);
}

.option-card--gradient-active {
  border: 2px solid transparent;
  background-image:
    linear-gradient(
      rgba(var(--v-theme-primary), 0.08),
      rgba(var(--v-theme-primary), 0.08)
    ),
    linear-gradient(
      135deg,
      rgb(var(--v-theme-submarineBlue)) 0%,
      rgb(var(--v-theme-sunsetOrange)) 100%
    );
  background-origin: padding-box, border-box;
  background-clip: padding-box, border-box;
  color-scheme: dark;
}
</style>
