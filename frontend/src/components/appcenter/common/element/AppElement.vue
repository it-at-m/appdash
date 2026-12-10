<template>
  <router-link
    class="text-decoration-none text-high-emphasis border d-flex justify-space-between pa-3 app-row"
    :title="`${formattedDate} | ${app.name}`"
    :to="`${ROUTES.APPS}/${app.id}`"
  >
    <div class="mr-2">
      <v-img
        :class="{ 'store-icon': showPlaceholderBorder }"
        alt=""
        width="24"
        height="24"
        aspect-ratio="1/1"
        cover
        rounded
        :src="app.img"
        @load="hasImageError = false"
        @error="hasImageError = true"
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

import { computed, ref, watch } from "vue";

import AppSubElements from "@/components/appcenter/common/element/AppSubElements.vue";
import { ROUTES } from "@/constants";
import { toDateString } from "@/util/formatter";

const {
  app,
  updates = false,
  compact = false,
} = defineProps<{
  app: AppSummaryDTO;
  updates?: boolean;
  compact?: boolean;
}>();

const hasImageError = ref(false);

watch(
  () => app.img,
  () => {
    hasImageError.value = false;
  }
);

const showPlaceholderBorder = computed(() => !app.img || hasImageError.value);

const formattedDate = computed(() => toDateString(app.timestampUpdated));
</script>

<style scoped>
.app-row {
  background-color: rgb(var(--v-theme-surface));
  transition: background-color 0.2s ease;
  cursor: pointer;
  position: relative;
  border-radius: 8px;
}

.app-row:hover {
  background-color: rgba(var(--v-theme-on-surface), 0.08);
}

.store-icon {
  border: 1px dashed rgba(var(--v-theme-on-surface), 0.3);
}
</style>
