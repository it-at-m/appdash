<template>
  <router-link
    class="text-decoration-none text-high-emphasis border d-flex justify-space-between pa-3 app-row"
    :title="`${formattedDate} | ${app.name}`"
    :to="`${ROUTES.APPS}/${app.id}`"
  >
    <div class="mr-2">
      <v-img
        :class="{ 'store-icon': !app.img }"
        width="24"
        height="24"
        aspect-ratio="1/1"
        cover
        rounded
        :src="app.img"
      />
    </div>

    <div class="d-flex align-center overflow-hidden w-100">
      <p class="ml-1 text-truncate mr-3 my-0 font-weight-medium">
        {{ app.name }}
      </p>
    </div>

    <app-sub-elements
      :app="app"
      :updates="updates"
      :compact="compact"
    />
  </router-link>
</template>

<script setup lang="ts">
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";

import { computed } from "vue";

import AppSubElements from "@/components/appcenter/common/element/AppSubElements.vue";
import { ROUTES } from "@/constants";
import { toDateString } from "@/util/formatter";

const props = withDefaults(
  defineProps<{
    app: AppSummaryDTO;
    updates?: boolean;
    compact?: boolean;
  }>(),
  {
    updates: false,
    compact: false,
  }
);

const formattedDate = computed(() =>
  props.app.timestampUpdated
    ? toDateString(new Date(props.app.timestampUpdated))
    : ""
);
</script>

<style scoped>
.app-row {
  background-color: rgb(var(--v-theme-surface));
  transition: background-color 0.2s ease;
  cursor: pointer;
  position: relative;
  border-radius: 8px;
  contain-intrinsic-size: auto 52px;
}

.app-row:hover {
  background-color: rgba(var(--v-theme-on-surface), 0.08);
}

.store-icon {
  border: 1px dashed rgba(var(--v-theme-on-surface), 0.3);
}
</style>
