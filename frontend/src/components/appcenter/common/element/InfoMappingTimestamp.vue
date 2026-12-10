<template>
  <span
    v-if="displayTimestamp"
    :title="tooltipTitle || undefined"
    class="d-inline-flex align-center ga-1 text-label-small text-medium-emphasis text-no-wrap"
  >
    <span>{{ toDateAndTimeString(displayTimestamp) }}</span>
    <span
      v-if="timestamps.isEdited"
      class="font-italic"
    >
      {{ `(${t("common.edited")})` }}
    </span>
  </span>
</template>

<script setup lang="ts">
import type { InfoMappingDTO } from "@/api/generated/appdash-backend/models/InfoMappingDTO";

import { computed } from "vue";
import { useI18n } from "vue-i18n";

import { toDateAndTimeString } from "@/util/formatter";
import { getInfoMappingTimestamps } from "@/util/timeline";

const { mapping = null } = defineProps<{
  mapping?: Pick<
    InfoMappingDTO,
    "timestampCreated" | "timestampUpdated"
  > | null;
}>();

const { t } = useI18n();

const timestamps = computed(() => getInfoMappingTimestamps(mapping));
const displayTimestamp = computed(
  () => timestamps.value.createdAt ?? timestamps.value.updatedAt
);

const tooltipTitle = computed(() => {
  if (!timestamps.value.isEdited) return "";
  return [
    timestamps.value.createdAt
      ? `${t("views.detail.appTab.info.created")}: ${toDateAndTimeString(timestamps.value.createdAt)}`
      : "",
    timestamps.value.updatedAt
      ? `${t("views.detail.appTab.info.updated")}: ${toDateAndTimeString(timestamps.value.updatedAt)}`
      : "",
  ]
    .filter(Boolean)
    .join("\n");
});
</script>
