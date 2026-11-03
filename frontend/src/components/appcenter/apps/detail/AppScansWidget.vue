<template>
  <base-widget-card
    :title="t('views.detail.appTab.scans.title')"
    :icon="mdiShieldSearch"
  >
    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="active"
        :tabs="tabs"
      />

      <widget-empty-state
        :icon="currentTab.emptyIcon"
        :text="currentTab.emptyText"
      />
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { TabList } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

import { mdiAndroid, mdiApple, mdiShieldSearch } from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

defineProps<{
  app: AppDetailDTO;
}>();

const { t } = useI18n();

const tabs = computed<TabList>(() => [
  {
    label: t("enums.os.ANDROID"),
    icon: mdiAndroid,
    emptyIcon: mdiAndroid,
    emptyText: t("views.detail.appTab.scans.empty"),
  },
  {
    label: t("enums.os.IOS"),
    icon: mdiApple,
    emptyIcon: mdiApple,
    emptyText: t("views.detail.appTab.scans.empty"),
  },
]);

const active = ref(tabs.value[0].label);

const currentTab = computed(
  () => tabs.value.find((tab) => tab.label === active.value) ?? tabs.value[0]
);
</script>
