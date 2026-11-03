<template>
  <v-virtual-scroll
    :items="appList"
    item-height="50"
  >
    <template #default="{ item }">
      <app-element
        :key="item.id ?? item.name"
        class="mb-2"
        :app="item"
        :updates="updates"
        :compact="compact"
      />
    </template>
  </v-virtual-scroll>
</template>

<script setup lang="ts">
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import { computed } from "vue";

import AppElement from "@/components/appcenter/common/element/AppElement.vue";

const props = withDefaults(
  defineProps<{
    apps: AppSummaryDTO[] | Record<string, AppSummaryDTO>;
    updates?: boolean;
    compact?: boolean;
  }>(),
  { updates: false, compact: false }
);

const appList = computed<AppSummaryDTO[]>(() => {
  if (!props.apps) return [];
  return Array.isArray(props.apps) ? props.apps : Object.values(props.apps);
});
</script>
