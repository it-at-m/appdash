<template>
  <base-widget-card
    :title="t('views.detail.processTab.rsm.title')"
    :icon="mdiSecurity"
  >
    <template #append>
      <widget-header-actions
        :is-editing="isEditorOpen"
        :can-save="isFormValid"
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
          <div class="text-caption font-weight-bold text-medium-emphasis mb-2">
            {{
              editingIndex !== null
                ? t("common.actions.edit")
                : t("common.actions.add")
            }}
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
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { KeyValueItem } from "@/components/appcenter/common/widget/WidgetKeyValueList.vue";
import type { TabList } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import type { AppProcessType } from "@/routes/apps/detail.vue";

import { mdiFolderLock, mdiSecurity } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute } from "vue-router";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetKeyValueList from "@/components/appcenter/common/widget/WidgetKeyValueList.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import { useKeyValueEditor } from "@/composables/useKeyValueEditor";
import { useAppStore } from "@/stores/app";

type RsmPropKey = "rsmKeyInfos" | "rsmInfos";

const props = defineProps<{
  process: AppProcessType;
  appId?: number;
}>();

const emit = defineEmits<{
  "update-process": [updated: Partial<AppProcessDetailDTO>];
  "update:process": [updated: Partial<AppProcessDetailDTO>];
}>();

const { t } = useI18n();
const route = useRoute();
const appStore = useAppStore();

const effectiveProcess = computed<AppProcessType>(() => {
  const storeProcesses = appStore.currentApp?.appProcesses;
  if (Array.isArray(storeProcesses)) {
    const found = storeProcesses.find((p) => p.id === props.process.id);
    if (found) return found;
  }
  return props.process;
});

const tabs = computed<TabList<RsmPropKey>>(() => [
  {
    label: t("views.detail.processTab.rsm.viv.title"),
    icon: mdiFolderLock,
    count: effectiveProcess.value.rsmKeyInfos?.length ?? 0,
    propKey: "rsmKeyInfos",
    emptyIcon: mdiFolderLock,
    emptyText: t("views.detail.processTab.rsm.viv.empty"),
    keyLabel: t("views.detail.processTab.rsm.viv.titleLabel"),
    valueLabel: t("views.detail.processTab.rsm.viv.valueLabel"),
  },
  {
    label: t("views.detail.processTab.rsm.rsm.title"),
    icon: mdiSecurity,
    count:
      (effectiveProcess.value as Record<string, KeyValueItem[] | undefined>)
        .rsmInfos?.length ?? 0,
    propKey: "rsmInfos",
    emptyIcon: mdiSecurity,
    emptyText: t("views.detail.processTab.rsm.rsm.empty"),
    keyLabel: t("views.detail.processTab.rsm.rsm.titleLabel"),
    valueLabel: t("views.detail.processTab.rsm.rsm.valueLabel"),
  },
]);

const activeTab = ref(tabs.value[0].label);

const currentTab = computed(
  () => tabs.value.find((c) => c.label === activeTab.value) ?? tabs.value[0]
);

const currentList = computed<KeyValueItem[]>(() => {
  const key = currentTab.value.propKey;
  if (!key) return [];
  return (
    (effectiveProcess.value as Record<string, KeyValueItem[] | undefined>)[
      key
    ] ?? []
  );
});

const {
  isEditorOpen,
  editingIndex,
  formRef,
  isFormValid,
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
  onSave: async (updatedList) => {
    if (!currentTab.value.propKey) return;
    await saveProcessFields({ [currentTab.value.propKey]: updatedList });
  },
});

watch(activeTab, () => {
  if (isEditorOpen.value) cancelEditor();
  formRef.value?.resetValidation();
});

async function saveProcessFields(updatedFields: Partial<AppProcessDetailDTO>) {
  const routeId = "id" in route.params ? Number(route.params.id) : undefined;
  const targetAppId = props.appId ?? routeId ?? appStore.currentApp?.id;

  const payload: AppProcessDetailDTO = {
    ...effectiveProcess.value,
    ...updatedFields,
  } as AppProcessDetailDTO;

  if (targetAppId && props.process.id) {
    await appStore.updateProcess(targetAppId, props.process.id, payload);
  }

  emit("update-process", payload);
  emit("update:process", payload);
}
</script>
