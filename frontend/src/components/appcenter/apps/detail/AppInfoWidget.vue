<template>
  <base-widget-card
    :title="t('views.detail.appTab.info.title')"
    :icon="mdiInformationBox"
  >
    <template #append>
      <widget-header-actions
        mode="edit"
        :is-editing="isEditing"
        :can-save="isDirty"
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
            :subtitle="app.name || '-'"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.bundleId')"
            :subtitle="app.bundleId || '-'"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.appstoreId')"
            :subtitle="app.appstoreId || '-'"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.eKey')"
            :subtitle="app.eKey || '-'"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.epicKey')"
            :subtitle="app.epicKey || '-'"
          />
        </v-list>
      </template>

      <template #right>
        <v-list density="compact">
          <v-list-item
            :title="t('views.detail.appTab.info.category')"
            :subtitle="categoryTitle || '-'"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.mbuc')"
            :subtitle="mbucTitle || '-'"
          />
          <v-list-item
            :title="t('views.detail.appTab.info.priority')"
            :subtitle="priorityTitle || '-'"
          />
          <v-list-item
            v-if="app.timestampCreated"
            :title="t('views.detail.appTab.info.created')"
            :subtitle="toDateAndTimeString(new Date(app.timestampCreated))"
          />
          <v-list-item
            v-if="app.timestampUpdated"
            :title="t('views.detail.appTab.info.updated')"
            :subtitle="toDateAndTimeString(new Date(app.timestampUpdated))"
          />
        </v-list>
      </template>
    </widget-two-column-layout>

    <v-form
      v-else
      ref="editFormRef"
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
              v-model="editForm.eKey"
              :label="t('views.detail.appTab.info.eKey')"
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
              item-title="title"
              item-value="value"
              class="mb-3"
            />

            <v-select
              v-model="editForm.mbuc"
              :label="t('views.detail.appTab.info.mbuc')"
              :items="mbucOptions"
              item-title="title"
              item-value="value"
              class="mb-3"
            />

            <v-select
              v-model="editForm.priority"
              :label="t('views.detail.appTab.info.priority')"
              :items="priorityOptions"
              item-title="title"
              item-value="value"
              class="mb-3"
            />

            <v-switch
              v-model="editForm.isInternal"
              color="internal"
              :label="t('common.internal')"
            />
          </div>
        </template>
      </widget-two-column-layout>
    </v-form>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { VForm } from "vuetify/components";

import { mdiInformationBox } from "@mdi/js";
import { computed, reactive, ref } from "vue";
import { useI18n } from "vue-i18n";

import { Category } from "@/api/generated/appdash-backend/models/Category";
import { Mbuc } from "@/api/generated/appdash-backend/models/Mbuc";
import { Priority } from "@/api/generated/appdash-backend/models/Priority";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetTwoColumnLayout from "@/components/appcenter/common/widget/WidgetTwoColumnLayout.vue";
import { useEnum } from "@/composables/useEnum";
import { toDateAndTimeString } from "@/util/formatter";

interface EditFormState {
  name: string;
  bundleId: string;
  appstoreId: string;
  eKey: string;
  epicKey: string;
  category?: Category;
  mbuc?: Mbuc;
  priority?: Priority;
  isInternal: boolean;
}

const props = defineProps<{
  app: AppDetailDTO;
}>();

const emit = defineEmits<{
  "update-app": [updated: Partial<AppDetailDTO>];
  "update:app": [updated: Partial<AppDetailDTO>];
}>();

const { t } = useI18n();
const { getOptions, getTitle } = useEnum();

const DEFAULT_CATEGORY = Category.DEFAULT ?? Object.values(Category)[0];
const DEFAULT_MBUC = Mbuc.MAKE ?? Object.values(Mbuc)[0];
const DEFAULT_PRIORITY = Priority.DEFAULT ?? Object.values(Priority)[0];

const categoryOptions = computed(() => getOptions("category", Category));
const mbucOptions = computed(() => getOptions("mbuc", Mbuc));
const priorityOptions = computed(() => getOptions("priority", Priority));

const editFormRef = ref<VForm | null>(null);
const isEditing = ref(false);
const isSaving = ref(false);

const editForm = reactive<EditFormState>({
  name: "",
  bundleId: "",
  appstoreId: "",
  eKey: "",
  epicKey: "",
  category: DEFAULT_CATEGORY,
  mbuc: DEFAULT_MBUC,
  priority: DEFAULT_PRIORITY,
  isInternal: false,
});

const isDirty = computed(() => {
  return (
    editForm.name.trim() !== (props.app.name ?? "").trim() ||
    editForm.bundleId.trim() !== (props.app.bundleId ?? "").trim() ||
    editForm.appstoreId.trim() !== (props.app.appstoreId ?? "").trim() ||
    editForm.eKey.trim() !== (props.app.eKey ?? "").trim() ||
    editForm.epicKey.trim() !== (props.app.epicKey ?? "").trim() ||
    editForm.category !== (props.app.category ?? DEFAULT_CATEGORY) ||
    editForm.mbuc !== (props.app.mbuc ?? DEFAULT_MBUC) ||
    editForm.priority !== (props.app.priority ?? DEFAULT_PRIORITY) ||
    Boolean(editForm.isInternal) !== Boolean(props.app.isInternal)
  );
});

function startEditing() {
  editForm.name = props.app.name ?? "";
  editForm.bundleId = props.app.bundleId ?? "";
  editForm.appstoreId = props.app.appstoreId ?? "";
  editForm.eKey = props.app.eKey ?? "";
  editForm.epicKey = props.app.epicKey ?? "";
  editForm.category = props.app.category ?? DEFAULT_CATEGORY;
  editForm.mbuc = props.app.mbuc ?? DEFAULT_MBUC;
  editForm.priority = props.app.priority ?? DEFAULT_PRIORITY;
  editForm.isInternal = Boolean(props.app.isInternal);
  isEditing.value = true;
}

function cancelEditing() {
  isEditing.value = false;
}

async function saveInfo() {
  if (!isDirty.value) return;

  const result = await editFormRef.value?.validate();
  if (!result?.valid) return;

  isSaving.value = true;
  try {
    const updated: Partial<AppDetailDTO> = {
      name: editForm.name.trim(),
      bundleId: editForm.bundleId.trim() || undefined,
      appstoreId: editForm.appstoreId.trim() || undefined,
      eKey: editForm.eKey.trim() || undefined,
      epicKey: editForm.epicKey.trim() || undefined,
      category: editForm.category,
      mbuc: editForm.mbuc,
      priority: editForm.priority,
      isInternal: editForm.isInternal,
    };
    emit("update-app", updated);
    emit("update:app", updated);
    isEditing.value = false;
  } finally {
    isSaving.value = false;
  }
}

const rules = {
  required: (v: unknown) =>
    (v !== null && v !== undefined && String(v).trim().length > 0) ||
    t("common.validationRequired"),
};

const categoryTitle = computed(() => getTitle("category", props.app.category));
const mbucTitle = computed(() => getTitle("mbuc", props.app.mbuc));
const priorityTitle = computed(() => getTitle("priority", props.app.priority));
</script>
