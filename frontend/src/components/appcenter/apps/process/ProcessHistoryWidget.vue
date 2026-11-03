<template>
  <base-widget-card
    :title="t('views.detail.processTab.history.title')"
    :icon="mdiTimelineCheck"
  >
    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="active"
        :tabs="tabs"
      />

      <div
        v-if="currentTab.propKey === 'comment' && hasComment"
        class="text-body-2 text-medium-emphasis pa-3 overflow-y-auto flex-grow-1"
      >
        {{ process.description }}
      </div>

      <widget-empty-state
        v-else
        :icon="currentTab.emptyIcon"
        :text="currentTab.emptyText"
      />
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { TabList } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import type { AppProcessType } from "@/routes/apps/detail.vue";

import { mdiComment, mdiTimelineCheck, mdiTimelineClock } from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

type ProcessTabKey = "comment" | "history";

const props = defineProps<{
  process: AppProcessType;
}>();

const { t } = useI18n();

const hasComment = computed(() => Boolean(props.process.description?.trim()));

const tabs = computed<TabList<ProcessTabKey>>(() => [
  {
    label: t("views.detail.processTab.history.comment.title"),
    icon: mdiComment,
    propKey: "comment",
    emptyIcon: mdiComment,
    emptyText: t("views.detail.processTab.history.comment.empty"),
  },
  {
    label: t("views.detail.processTab.history.timeline.title"),
    icon: mdiTimelineClock,
    propKey: "history",
    emptyIcon: mdiTimelineClock,
    emptyText: t("views.detail.processTab.history.timeline.empty"),
  },
]);

const active = ref(tabs.value[0].label);

const currentTab = computed(
  () => tabs.value.find((tab) => tab.label === active.value) ?? tabs.value[0]
);
</script>
