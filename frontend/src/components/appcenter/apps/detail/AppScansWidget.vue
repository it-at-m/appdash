<template>
  <base-widget-card
    :title="t('views.detail.appTab.scans.title')"
    :icon="mdiShieldSearch"
  >
    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="activeTab"
        :tabs="tabs"
      />

      <widget-empty-state
        :icon="currentTab.icon"
        :text="currentTab.emptyText"
      />
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { TabOption } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

import { mdiAndroid, mdiApple, mdiShieldSearch } from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import { OS } from "@/api/generated/appdash-backend/models/OS";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import { useEnum } from "@/composables/useEnum";
import { EnumName } from "@/constants";

interface ScanTabOption extends TabOption<OS> {
  emptyText: string;
}

defineProps<{
  app: AppDetailDTO;
}>();

const { t } = useI18n();
const { getTitle } = useEnum();

const tabs = computed<[ScanTabOption, ScanTabOption]>(() => [
  {
    value: OS.ANDROID,
    label: getTitle(EnumName.OS, OS.ANDROID),
    icon: mdiAndroid,
    emptyText: t("views.detail.appTab.scans.empty"),
  },
  {
    value: OS.IOS,
    label: getTitle(EnumName.OS, OS.IOS),
    icon: mdiApple,
    emptyText: t("views.detail.appTab.scans.empty"),
  },
]);

const activeTab = ref<OS>(OS.ANDROID);

const currentTab = computed(
  () => tabs.value.find((tab) => tab.value === activeTab.value) ?? tabs.value[0]
);
</script>
