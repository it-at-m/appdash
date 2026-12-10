<template>
  <v-infinite-scroll
    v-if="useInfiniteLoader"
    side="end"
    class="app-list-infinite"
    @load="onLoad"
  >
    <app-element
      v-for="item in apps"
      :key="item.id ?? item.name"
      class="mb-2"
      :app="item"
      :updates="updates"
      :compact="compact"
    />

    <template #loading>
      <div
        class="d-flex justify-center align-center py-4 ga-2 text-body-small text-medium-emphasis"
      >
        <v-progress-circular
          size="24"
          width="3"
        />
        <span>
          {{ t("views.apps.infinite.loadingMore") }}
        </span>
      </div>
    </template>

    <template #empty>
      <div>
        {{ t("views.apps.infinite.allLoaded") }}
      </div>
    </template>

    <template #error="{ props }">
      <div class="d-flex justify-center align-center py-4 ga-3">
        <span class="text-body-small text-error">
          {{ t("views.apps.infinite.error") }}
        </span>
        <v-btn
          size="small"
          variant="tonal"
          :color="STATUS_INDICATORS.ERROR"
          v-bind="props"
        >
          {{ t("common.retry") }}
        </v-btn>
      </div>
    </template>
  </v-infinite-scroll>

  <div
    v-else
    class="d-flex flex-column"
    :class="{ 'overflow-y-auto': !infinite }"
  >
    <app-element
      v-for="item in apps"
      :key="item.id ?? item.name"
      class="mb-2"
      :app="item"
      :updates="updates"
      :compact="compact"
    />

    <div
      v-if="infinite"
      class="d-flex align-center justify-center pa-2"
    >
      {{ t("views.apps.infinite.allLoaded") }}
    </div>
  </div>
</template>

<script setup lang="ts">
import type { AppSummaryDTO } from "@/api/generated/appdash-backend/models/AppSummaryDTO";
import type { InfiniteScrollStatus } from "@/composables/useApiAction";

import { ref, watch } from "vue";
import { useI18n } from "vue-i18n";

import AppElement from "@/components/appcenter/common/element/AppElement.vue";
import { STATUS_INDICATORS } from "@/constants";

const {
  apps,
  updates = false,
  compact = false,
  infinite = false,
  hasMore = false,
} = defineProps<{
  apps: AppSummaryDTO[];
  updates?: boolean;
  compact?: boolean;
  infinite?: boolean;
  hasMore?: boolean;
}>();

const emit = defineEmits<{
  load: [payload: { done: (status: InfiniteScrollStatus) => void }];
}>();

const { t } = useI18n();

const useInfiniteLoader = ref(infinite && hasMore);

watch(
  () => infinite && hasMore,
  (needsMore) => {
    if (needsMore) {
      useInfiniteLoader.value = true;
    }
  }
);

function onLoad({ done }: { done: (status: InfiniteScrollStatus) => void }) {
  emit("load", { done });
}
</script>

<style scoped>
.app-list-infinite {
  overflow-y: visible;
}
</style>
