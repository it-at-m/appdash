<template>
  <base-widget-card
    :title="t('views.detail.appTab.info.title')"
    :icon="mdiInformationBox"
  >
    <template
      v-if="canEdit"
      #append
    >
      <widget-header-actions
        :mode="HeaderActionMode.EDIT"
        :is-editing="isEditing"
        :can-save="canSave"
        :loading="isSaving"
        @edit="startEditing"
        @save="saveInfo"
        @cancel="cancelEditing"
      />
    </template>

    <widget-two-column-layout v-if="!isEditing">
      <template #left>
        <v-list density="compact">
          <v-list-item
            :title="t('views.detail.appTab.info.name')"
            :subtitle="app.name || EMPTY_PLACEHOLDER"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.bundleId')"
            :subtitle="app.bundleId || EMPTY_PLACEHOLDER"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.appstoreId')"
            :subtitle="app.appstoreId || EMPTY_PLACEHOLDER"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.epicKey')"
            :subtitle="app.epicKey || EMPTY_PLACEHOLDER"
          />
        </v-list>
      </template>

      <template #right>
        <v-list density="compact">
          <v-list-item
            :title="t('views.detail.appTab.info.category')"
            :subtitle="categoryTitle || EMPTY_PLACEHOLDER"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.mbuc')"
            :subtitle="mbucTitle || EMPTY_PLACEHOLDER"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.priority')"
            :subtitle="priorityTitle || EMPTY_PLACEHOLDER"
          />
          <v-list-item
            v-if="app.timestampCreated"
            :title="t('views.detail.appTab.info.created')"
            :subtitle="toDateAndTimeString(app.timestampCreated)"
          />
          <v-list-item
            v-if="app.timestampUpdated"
            :title="t('views.detail.appTab.info.updated')"
            :subtitle="toDateAndTimeString(app.timestampUpdated)"
          />
        </v-list>
      </template>
    </widget-two-column-layout>

    <v-form
      v-else
      ref="editForm"
      v-model="isFormValid"
      class="fill-height"
      @submit.prevent="saveInfo"
    >
      <widget-two-column-layout>
        <template #left>
          <div class="pa-1">
            <v-text-field
              v-model="editForm.name"
              :label="t('views.detail.appTab.info.name')"
              class="mb-3"
              :rules="[rules.required]"
            />

            <v-text-field
              v-model="editForm.bundleId"
              :label="t('views.detail.appTab.info.bundleId')"
              :placeholder="t('views.detail.appTab.info.bundleIdPlaceholder')"
              class="mb-3"
            />

            <v-text-field
              v-model="editForm.appstoreId"
              :label="t('views.detail.appTab.info.appstoreId')"
              :placeholder="t('views.detail.appTab.info.appstoreIdPlaceholder')"
              class="mb-3"
            />

            <v-text-field
              v-model="editForm.epicKey"
              :label="t('views.detail.appTab.info.epicKey')"
              class="mb-3"
            />
          </div>
        </template>

        <template #right>
          <div class="pa-1">
            <v-select
              v-model="editForm.category"
              :label="t('views.detail.appTab.info.category')"
              :items="categoryOptions"
              class="mb-3"
            />

            <v-select
              v-model="editForm.mbuc"
              :label="t('views.detail.appTab.info.mbuc')"
              :items="mbucOptions"
              class="mb-3"
            />

            <v-select
              v-model="editForm.priority"
              :label="t('views.detail.appTab.info.priority')"
              :items="priorityOptions"
              class="mb-3"
            />

            <v-switch
              v-model="editForm.isInternal"
              color="internal"
              :label="t('views.detail.appTab.info.isInternal')"
            />
          </div>
        </template>
      </widget-two-column-layout>
    </v-form>

    <save-leave-dialog :dirty="hasUnsavedChanges" />
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { Category } from "@/api/generated/appdash-backend/models/Category";
import type { Mbuc } from "@/api/generated/appdash-backend/models/Mbuc";
import type { Priority } from "@/api/generated/appdash-backend/models/Priority";
import type { SaveUpdateOptions } from "@/composables/useApiAction";
import type { VForm } from "vuetify/components";

import { mdiInformationBox } from "@mdi/js";
import { computed, nextTick, reactive, ref, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions, {
  HeaderActionMode,
} from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetTwoColumnLayout from "@/components/appcenter/common/widget/WidgetTwoColumnLayout.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useEnum } from "@/composables/useEnum";
import { useValidationRules } from "@/composables/useValidationRules";
import { APP_DEFAULTS, EMPTY_PLACEHOLDER, EnumName } from "@/constants";
import { isPresent, toDateAndTimeString } from "@/util/formatter";

interface EditFormState {
  name: string;
  bundleId: string;
  appstoreId: string;
  epicKey: string;
  category: Category;
  mbuc: Mbuc;
  priority: Priority;
  isInternal: boolean;
}

const {
  app,
  canEdit = true,
  saveApp = undefined,
} = defineProps<{
  app: AppDetailDTO;
  canEdit?: boolean;
  saveApp?: (
    updated: Partial<AppDetailDTO>,
    options?: SaveUpdateOptions
  ) => Promise<boolean>;
}>();

const emit = defineEmits<{
  "update:app": [updated: Partial<AppDetailDTO>];
}>();

const { t } = useI18n();
const { getOptions, getTitle } = useEnum();

const categoryOptions = computed(() => getOptions(EnumName.CATEGORY));
const mbucOptions = computed(() => getOptions(EnumName.MBUC));
const priorityOptions = computed(() => getOptions(EnumName.PRIORITY));

const editFormRef = useTemplateRef<VForm>("editForm");
const isEditing = ref(false);
const isSaving = ref(false);
const isFormValid = ref<boolean | null>(null);

const editForm = reactive<EditFormState>({
  name: "",
  bundleId: "",
  appstoreId: "",
  epicKey: "",
  category: APP_DEFAULTS.CATEGORY,
  mbuc: APP_DEFAULTS.MBUC,
  priority: APP_DEFAULTS.PRIORITY,
  isInternal: false,
});

const isDirty = computed(() => {
  return (
    editForm.name.trim() !== (app.name ?? "").trim() ||
    editForm.bundleId.trim() !== (app.bundleId ?? "").trim() ||
    editForm.appstoreId.trim() !== (app.appstoreId ?? "").trim() ||
    editForm.epicKey.trim() !== (app.epicKey ?? "").trim() ||
    editForm.category !== (app.category ?? APP_DEFAULTS.CATEGORY) ||
    editForm.mbuc !== (app.mbuc ?? APP_DEFAULTS.MBUC) ||
    editForm.priority !== (app.priority ?? APP_DEFAULTS.PRIORITY) ||
    Boolean(editForm.isInternal) !== Boolean(app.isInternal)
  );
});

const canSave = computed(
  () => isDirty.value && isPresent(editForm.name) && isFormValid.value !== false
);

const hasUnsavedChanges = computed(() => isEditing.value && isDirty.value);

function startEditing() {
  if (!canEdit) return;
  editForm.name = app.name ?? "";
  editForm.bundleId = app.bundleId ?? "";
  editForm.appstoreId = app.appstoreId ?? "";
  editForm.epicKey = app.epicKey ?? "";
  editForm.category = app.category ?? APP_DEFAULTS.CATEGORY;
  editForm.mbuc = app.mbuc ?? APP_DEFAULTS.MBUC;
  editForm.priority = app.priority ?? APP_DEFAULTS.PRIORITY;
  editForm.isInternal = Boolean(app.isInternal);
  isEditing.value = true;
  void nextTick(() => {
    editFormRef.value?.resetValidation();
  });
}

function cancelEditing() {
  isEditing.value = false;
}

async function saveInfo() {
  if (!canSave.value || isSaving.value) return;

  const result = await editFormRef.value?.validate();
  if (!result?.valid) return;

  const patch: Partial<AppDetailDTO> = {
    name: editForm.name.trim(),
    bundleId: editForm.bundleId.trim() || undefined,
    appstoreId: editForm.appstoreId.trim() || undefined,
    epicKey: editForm.epicKey.trim() || undefined,
    category: editForm.category,
    mbuc: editForm.mbuc,
    priority: editForm.priority,
    isInternal: editForm.isInternal,
  };

  if (!saveApp) {
    emit("update:app", patch);
    isEditing.value = false;
    return;
  }

  isSaving.value = true;
  try {
    if (await saveApp(patch)) {
      isEditing.value = false;
    }
  } finally {
    isSaving.value = false;
  }
}

watch(
  () => app.id,
  () => {
    if (isEditing.value) cancelEditing();
  }
);

const { required } = useValidationRules();
const rules = { required };

const categoryTitle = computed(() => getTitle(EnumName.CATEGORY, app.category));
const mbucTitle = computed(() => getTitle(EnumName.MBUC, app.mbuc));
const priorityTitle = computed(() => getTitle(EnumName.PRIORITY, app.priority));
</script>
