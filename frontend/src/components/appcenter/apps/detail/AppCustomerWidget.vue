<template>
  <base-widget-card
    :title="t('views.detail.appTab.customer.title')"
    :icon="mdiAccountGroup"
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
        :show-url-link="currentTab.inputType === 'url'"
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

          <component
            :is="
              currentTab.inputType === 'textarea'
                ? 'v-textarea'
                : 'v-text-field'
            "
            v-model="entryForm.value"
            :label="currentTab.valueLabel"
            :auto-grow="currentTab.inputType === 'textarea'"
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
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { TabList } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

import { mdiAccountGroup, mdiCardText, mdiLink } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute } from "vue-router";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetKeyValueList from "@/components/appcenter/common/widget/WidgetKeyValueList.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import { useKeyValueEditor } from "@/composables/useKeyValueEditor";
import { useAppStore } from "@/stores/app";

type CustomerPropKey = "customerInfos" | "urlInfos";

const props = defineProps<{ app: AppDetailDTO }>();

const emit = defineEmits<{
  "update:app": [updated: Partial<AppDetailDTO>];
}>();

const { t } = useI18n();
const route = useRoute();
const appStore = useAppStore();

const effectiveApp = computed<AppDetailDTO>(() => {
  const current = appStore.currentApp;
  if (current !== null && current.id === props.app.id) {
    return current;
  }
  return props.app;
});

const tabs = computed<TabList<CustomerPropKey>>(() => [
  {
    label: t("views.detail.appTab.customer.infos.title"),
    icon: mdiCardText,
    count: effectiveApp.value.customerInfos?.length ?? 0,
    propKey: "customerInfos",
    inputType: "textarea",
    emptyIcon: mdiCardText,
    emptyText: t("views.detail.appTab.customer.infos.empty"),
    keyLabel: t("views.detail.appTab.customer.infos.titleLabel"),
    valueLabel: t("views.detail.appTab.customer.infos.valueLabel"),
  },
  {
    label: t("views.detail.appTab.customer.links.title"),
    icon: mdiLink,
    count: effectiveApp.value.urlInfos?.length ?? 0,
    propKey: "urlInfos",
    inputType: "url",
    emptyIcon: mdiLink,
    emptyText: t("views.detail.appTab.customer.links.empty"),
    keyLabel: t("views.detail.appTab.customer.links.titleLabel"),
    valueLabel: t("views.detail.appTab.customer.links.valueLabel"),
  },
]);

const activeTab = ref(tabs.value[0].label);

const currentTab = computed(
  () => tabs.value.find((c) => c.label === activeTab.value) ?? tabs.value[0]
);

const currentList = computed(() =>
  currentTab.value.propKey
    ? (effectiveApp.value[currentTab.value.propKey] ?? [])
    : []
);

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

    const updatedData: AppDetailDTO = {
      ...effectiveApp.value,
      [currentTab.value.propKey]: updatedList,
    };
    delete updatedData.appProcesses;

    const routeId = "id" in route.params ? Number(route.params.id) : undefined;
    const targetAppId = props.app.id ?? routeId ?? appStore.currentApp?.id;

    if (targetAppId) {
      await appStore.updateApp(targetAppId, updatedData);
    }
    emit("update:app", updatedData);
  },
});

watch(activeTab, () => {
  if (isEditorOpen.value) cancelEditor();
  formRef.value?.resetValidation();
});
</script>
