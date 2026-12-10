<template>
  <base-widget-card
    :title="t('views.detail.processTab.extra.title')"
    :icon="mdiCloudSearch"
  >
    <template #append>
      <widget-header-actions
        :is-editing="isEditorOpen"
        :can-save="Boolean(isFormValid) && hasUnsavedChanges"
        :loading="isSaving"
        :readonly="!canEdit"
        @add="startAdd"
        @save="saveEntry"
        @cancel="cancelEditor"
      />
    </template>

    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="activeTab"
        :tabs="tabs"
      />

      <widget-key-value-list
        v-if="!isEditorOpen"
        :items="currentList"
        :empty-icon="currentTab.emptyIcon"
        :empty-text="currentTab.emptyText"
        :readonly="!canEdit"
        @add="startAdd"
        @edit="startEdit"
        @delete="deleteItem"
        @reorder="saveList"
      />

      <div
        v-else
        class="flex-grow-1 overflow-y-auto px-3 py-2"
      >
        <v-form
          ref="formRef"
          v-model="isFormValid"
          class="d-flex flex-column"
          @submit.prevent="saveEntry"
        >
          <div class="text-medium-emphasis mb-2">
            {{ isEditing ? t("common.actions.edit") : t("common.actions.add") }}
          </div>

          <v-text-field
            v-model="entryForm.key"
            :label="currentTab.keyLabel"
            class="mb-2"
            :rules="[rules.required]"
          />

          <v-text-field
            v-model="entryForm.value"
            :label="currentTab.valueLabel"
            class="mb-3"
            :rules="[rules.required]"
          />
        </v-form>
      </div>
    </div>

    <save-leave-dialog :dirty="hasUnsavedChanges" />
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { TabOption } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import type { SaveUpdateOptions } from "@/composables/useApiAction";
import type { KeyValueItem } from "@/composables/useKeyValueEditor";

import {
  mdiCloudAlert,
  mdiCloudLock,
  mdiCloudSearch,
  mdiLicense,
} from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetKeyValueList from "@/components/appcenter/common/widget/WidgetKeyValueList.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useKeyValueEditor } from "@/composables/useKeyValueEditor";

type ExtraPropKey = "cloudInfos" | "aiInfos" | "licenseInfos";

interface ExtraTab extends TabOption<ExtraPropKey> {
  emptyIcon: string;
  emptyText: string;
  keyLabel: string;
  valueLabel: string;
}

const {
  process,
  canEdit = true,
  saveProcess = undefined,
} = defineProps<{
  process: AppProcessDetailDTO;
  canEdit?: boolean;
  saveProcess?: (
    updated: Partial<AppProcessDetailDTO>,
    options?: SaveUpdateOptions
  ) => Promise<boolean>;
}>();

const emit = defineEmits<{
  "update:process": [updated: Partial<AppProcessDetailDTO>];
}>();

const { t } = useI18n();

function getExtraList(key: ExtraPropKey): KeyValueItem[] {
  return process[key] ?? [];
}

const tabs = computed<[ExtraTab, ExtraTab, ExtraTab]>(() => [
  {
    value: "cloudInfos",
    label: t("views.detail.processTab.info.cloudInfos"),
    icon: mdiCloudLock,
    count: getExtraList("cloudInfos").length,
    emptyIcon: mdiCloudLock,
    emptyText: t("views.detail.processTab.extra.cloud.empty"),
    keyLabel: t("views.detail.processTab.extra.cloud.titleLabel"),
    valueLabel: t("views.detail.processTab.extra.cloud.valueLabel"),
  },
  {
    value: "aiInfos",
    label: t("views.detail.processTab.info.aiInfos"),
    icon: mdiCloudAlert,
    count: getExtraList("aiInfos").length,
    emptyIcon: mdiCloudAlert,
    emptyText: t("views.detail.processTab.extra.ai.empty"),
    keyLabel: t("views.detail.processTab.extra.ai.titleLabel"),
    valueLabel: t("views.detail.processTab.extra.ai.valueLabel"),
  },
  {
    value: "licenseInfos",
    label: t("views.detail.processTab.info.licenseInfos"),
    icon: mdiLicense,
    count: getExtraList("licenseInfos").length,
    emptyIcon: mdiLicense,
    emptyText: t("views.detail.processTab.extra.licenses.empty"),
    keyLabel: t("views.detail.processTab.extra.licenses.titleLabel"),
    valueLabel: t("views.detail.processTab.extra.licenses.valueLabel"),
  },
]);

const activeTab = ref<ExtraPropKey>("cloudInfos");

const currentTab = computed(
  () => tabs.value.find((tab) => tab.value === activeTab.value) ?? tabs.value[0]
);

const currentList = computed(() => getExtraList(currentTab.value.value));

const {
  isEditorOpen,
  isEditing,
  hasUnsavedChanges,
  formRef,
  isFormValid,
  isSaving,
  entryForm,
  rules,
  startAdd,
  startEdit,
  cancelEditor,
  saveEntry,
  deleteItem,
  saveList,
} = useKeyValueEditor({
  items: () => currentList.value,
  onSave: (updatedList, saveOptions) => {
    const patch = { [currentTab.value.value]: updatedList };
    if (saveProcess) return saveProcess(patch, saveOptions);
    emit("update:process", patch);
    return true;
  },
});

watch([activeTab, () => process.id], () => {
  if (isEditorOpen.value) cancelEditor();
});
</script>
