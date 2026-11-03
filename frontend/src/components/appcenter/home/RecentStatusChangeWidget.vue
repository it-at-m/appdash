<template>
  <base-widget-card
    :title="t('views.home.rsc.title')"
    :icon="mdiChartTimelineVariant"
  >
    <list-small
      :apps="displayedApps"
      :compact="true"
      class="fill-height"
    />
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import { mdiChartTimelineVariant } from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import { Priority, Visibility } from "@/api/generated/appdash-backend";
import ListSmall from "@/components/appcenter/common/ListSmall.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";

const { t } = useI18n();

const props = defineProps<{
  apps?: AppSummaryDTO[];
}>();

const defaultApps: AppSummaryDTO[] = [
  {
    id: 101,
    name: "Chrome",
    eKey: "E00101",
    priority: Priority.HIGH,
    visibility: Visibility.PUBLIC,
    timestampUpdated: new Date(Date.now() - 1000 * 60 * 14),
  },
  {
    id: 102,
    name: "Chrome",
    eKey: "E00101",
    priority: Priority.DEFAULT,
    visibility: Visibility.SERVICE,
    timestampUpdated: new Date(Date.now() - 1000 * 60 * 58),
  },
  {
    id: 103,
    name: "HandyParken",
    eKey: "E00103",
    priority: Priority.LOWEST,
    visibility: Visibility.PRIVATE,
    timestampUpdated: new Date(Date.now() - 1000 * 60 * 60 * 3),
  },
];

const displayedApps = computed(() => props.apps ?? defaultApps);
</script>
