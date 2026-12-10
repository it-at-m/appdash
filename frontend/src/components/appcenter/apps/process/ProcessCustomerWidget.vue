<template>
  <base-widget-card
    :title="t('views.detail.processTab.customer.title')"
    :icon="mdiAccountGroup"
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
        :show-url-link="currentTab.inputType === 'url'"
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

          <component
            :is="currentTab.inputType === 'textarea' ? VTextarea : VTextField"
            v-model="entryForm.value"
            :label="currentTab.valueLabel"
            v-bind="
              currentTab.inputType === 'textarea' ? { autoGrow: true } : {}
            "
            class="mb-3"
            :rules="
              currentTab.inputType === 'url'
                ? [rules.required, rules.url]
                : [rules.required]
            "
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

import { mdiAccountGroup, mdiCardText, mdiLink } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { VTextarea, VTextField } from "vuetify/components";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetKeyValueList from "@/components/appcenter/common/widget/WidgetKeyValueList.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useKeyValueEditor } from "@/composables/useKeyValueEditor";

type ProcessCustomerKey = Extract<
  keyof AppProcessDetailDTO,
  "customerInfos" | "urlInfos"
>;

interface ProcessCustomerTab extends TabOption<ProcessCustomerKey> {
  inputType: "textarea" | "url";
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

const tabs = computed<[ProcessCustomerTab, ProcessCustomerTab]>(() => [
  {
    value: "customerInfos",
    label: t("views.detail.appTab.info.customerInfos"),
    icon: mdiCardText,
    count: process.customerInfos?.length ?? 0,
    inputType: "textarea",
    emptyIcon: mdiCardText,
    emptyText: t("views.detail.appTab.customer.infos.empty"),
    keyLabel: t("views.detail.appTab.customer.titleLabel"),
    valueLabel: t("views.detail.appTab.customer.infos.valueLabel"),
  },
  {
    value: "urlInfos",
    label: t("views.detail.appTab.info.urlInfos"),
    icon: mdiLink,
    count: process.urlInfos?.length ?? 0,
    inputType: "url",
    emptyIcon: mdiLink,
    emptyText: t("views.detail.appTab.customer.links.empty"),
    keyLabel: t("views.detail.appTab.customer.titleLabel"),
    valueLabel: t("views.detail.appTab.customer.links.valueLabel"),
  },
]);

const activeTab = ref<ProcessCustomerKey>("customerInfos");

const currentTab = computed(
  () => tabs.value.find((tab) => tab.value === activeTab.value) ?? tabs.value[0]
);

const currentList = computed(() => process[currentTab.value.value] ?? []);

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
