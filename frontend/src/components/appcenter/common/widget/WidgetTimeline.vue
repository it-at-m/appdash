<template>
  <div
    v-if="isLoading && items.length === 0"
    class="d-flex align-center justify-center flex-grow-1"
  >
    <v-progress-circular size="28" />
  </div>

  <div
    v-else-if="error && items.length === 0"
    class="d-flex flex-column align-center justify-center flex-grow-1 ga-2 pa-4"
  >
    <span class="text-body-small text-medium-emphasis text-center">
      {{ error }}
    </span>
    <v-btn
      variant="tonal"
      color="primary"
      size="small"
      @click="emit('retry')"
    >
      {{ t("common.retry") }}
    </v-btn>
  </div>

  <widget-empty-state
    v-else-if="loadMore ? forceEmpty : items.length === 0"
    :icon="emptyIcon"
    :text="emptyText"
  >
    <slot name="empty-actions" />
  </widget-empty-state>

  <v-infinite-scroll
    v-else
    ref="infiniteScroll"
    :key="scrollKey"
    :mode="loadMore ? 'intersect' : 'manual'"
    class="flex-1-1-0 overflow-x-hidden px-2"
    @load="handleLoad"
  >
    <v-timeline
      side="end"
      density="compact"
      align="start"
      truncate-line="both"
      class="timeline-grid w-100 h-auto"
    >
      <v-timeline-item
        v-for="(item, index) in items"
        :key="itemKey(item, index)"
        :dot-color="dotColor?.(item) ?? 'primary'"
        size="x-small"
      >
        <v-card
          rounded="lg"
          class="w-100 px-3 py-2 bg-surface overflow-hidden"
          :class="{ 'border-primary': itemActive?.(item) }"
        >
          <div class="d-flex flex-column ga-1 overflow-hidden">
            <div
              v-if="hasHeader(item)"
              class="d-flex align-center justify-space-between flex-wrap ga-x-2 ga-y-1"
            >
              <div class="d-flex align-center ga-1 overflow-hidden">
                <slot
                  name="header-left"
                  :item="item"
                  :index="index"
                >
                  <template v-if="resolvedAuthor(item)">
                    <v-icon
                      :icon="mdiAccountOutline"
                      size="15"
                      class="text-medium-emphasis flex-shrink-0"
                    />
                    <span
                      class="text-body-small font-weight-medium text-truncate"
                    >
                      {{ resolvedAuthor(item) }}
                    </span>
                  </template>
                </slot>
              </div>

              <div
                v-if="slots['header-right']"
                class="d-flex align-center flex-wrap ga-2"
              >
                <slot
                  name="header-right"
                  :item="item"
                  :index="index"
                />
              </div>
            </div>

            <slot
              name="body"
              :item="item"
              :index="index"
            />
          </div>
        </v-card>
      </v-timeline-item>
    </v-timeline>

    <template #load-more />
    <template #empty />

    <template #error="{ props: errorProps }">
      <div class="d-flex justify-center py-2">
        <v-btn
          variant="tonal"
          size="small"
          color="primary"
          @click="errorProps.onClick"
        >
          {{ t("common.retry") }}
        </v-btn>
      </div>
    </template>
  </v-infinite-scroll>
</template>

<script setup lang="ts" generic="T">
import type { VInfiniteScroll } from "vuetify/components";

import { mdiAccountOutline } from "@mdi/js";
import { useTemplateRef } from "vue";
import { useI18n } from "vue-i18n";

import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import { InfiniteScrollStatus } from "@/composables/useApiAction";

type DoneFn = (status: InfiniteScrollStatus) => void;

const {
  items,
  itemKey,
  itemAuthor = undefined,
  dotColor = undefined,
  itemActive = undefined,
  isLoading = false,
  error = null,
  emptyIcon,
  emptyText,
  loadMore = undefined,
  scrollKey = undefined,
  forceEmpty = false,
} = defineProps<{
  items: T[];
  itemKey: (item: T, index: number) => string | number;
  itemAuthor?: (item: T) => string | undefined;
  dotColor?: (item: T) => string;
  itemActive?: (item: T) => boolean;
  isLoading?: boolean;
  error?: string | null;
  emptyIcon: string;
  emptyText: string;
  loadMore?: (done: DoneFn) => void | Promise<void>;
  scrollKey?: string | number;
  forceEmpty?: boolean;
}>();

const slots = defineSlots<{
  "empty-actions"?: () => unknown;
  "header-left"?: (props: { item: T; index: number }) => unknown;
  "header-right"?: (props: { item: T; index: number }) => unknown;
  body?: (props: { item: T; index: number }) => unknown;
}>();

const emit = defineEmits<{
  retry: [];
}>();

const { t } = useI18n();
const scrollRef = useTemplateRef<VInfiniteScroll>("infiniteScroll");

function resolvedAuthor(item: T): string | undefined {
  return itemAuthor?.(item)?.trim() || undefined;
}

function hasHeader(item: T): boolean {
  return Boolean(
    slots["header-left"] || resolvedAuthor(item) || slots["header-right"]
  );
}

function handleLoad({ done }: { done: DoneFn }) {
  if (loadMore) {
    void loadMore(done);
  } else {
    done(InfiniteScrollStatus.EMPTY);
  }
}

defineExpose({
  resetInfiniteScroll: () => scrollRef.value?.reset(),
});
</script>

<style scoped>
.timeline-grid {
  grid-template-columns: 0 min-content minmax(0, 1fr);
}

.timeline-grid :deep(.v-timeline-item__body) {
  min-width: 0;
  width: 100%;
}
</style>
