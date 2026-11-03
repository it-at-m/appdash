<template>
  <div class="flex-grow-1 d-flex flex-column overflow-y-auto px-2 pb-2">
    <widget-empty-state
      v-if="items.length === 0"
      :icon="emptyIcon"
      :text="emptyText"
    >
      <v-btn
        color="primary"
        class="text-none"
        :prepend-icon="mdiPlus"
        @click="emit('add')"
      >
        {{ t("common.actions.add") }}
      </v-btn>
    </widget-empty-state>

    <v-list
      v-else
      class="pa-0"
    >
      <v-list-item
        v-for="(item, index) in items"
        :key="`${item.key}-${index}`"
        variant="flat"
        draggable="true"
        class="mb-2 border transition-swing"
        :class="{
          'border-primary border-opacity-100': dragOverIndex === index,
          'opacity-40': draggedIndex === index,
        }"
        @dragstart="onDragStart(index, $event)"
        @dragover.prevent="dragOverIndex = index"
        @dragleave="dragOverIndex = null"
        @drop="onDrop(index)"
        @dragend="resetDrag"
      >
        <template #prepend>
          <v-icon
            :icon="mdiDragVertical"
            class="cursor-grab text-disabled"
          />
        </template>

        <v-list-item-title
          class="text-caption font-weight-bold text-truncate d-block"
        >
          {{ item.key }}
        </v-list-item-title>

        <v-list-item-subtitle class="text-caption text-truncate d-block">
          {{ item.value }}
        </v-list-item-subtitle>

        <template #append>
          <div class="d-flex align-center">
            <v-btn
              v-if="showUrlLink && isValidHttpUrl(item.value)"
              icon
              variant="text"
              size="small"
              :href="item.value"
              target="_blank"
              rel="noopener noreferrer"
              class="mr-1"
              :title="t('common.actions.open')"
            >
              <v-icon :icon="mdiOpenInNew" />
            </v-btn>

            <base-dropdown-menu>
              <template #activator="{ props: menuProps }">
                <v-btn
                  icon
                  variant="text"
                  v-bind="menuProps"
                >
                  <v-icon :icon="mdiDotsVertical" />
                </v-btn>
              </template>

              <v-list-item
                :prepend-icon="mdiPencilOutline"
                :title="t('common.actions.edit')"
                @click="emit('edit', index)"
              />
              <v-list-item
                :prepend-icon="mdiTrashCanOutline"
                color="error"
                :title="t('common.actions.delete')"
                @click="emit('delete', index)"
              />
            </base-dropdown-menu>
          </div>
        </template>
      </v-list-item>
    </v-list>
  </div>
</template>

<script setup lang="ts">
import {
  mdiDotsVertical,
  mdiDragVertical,
  mdiOpenInNew,
  mdiPencilOutline,
  mdiPlus,
  mdiTrashCanOutline,
} from "@mdi/js";
import { ref } from "vue";
import { useI18n } from "vue-i18n";

import BaseDropdownMenu from "@/components/appcenter/common/element/BaseDropdownMenu.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import { isValidHttpUrl } from "@/composables/useKeyValueEditor";

export interface KeyValueItem {
  key: string;
  value: string;
}

interface Props {
  items: KeyValueItem[];
  emptyIcon?: string;
  emptyText?: string;
  showUrlLink?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  emptyIcon: undefined,
  emptyText: "",
  showUrlLink: false,
});

const emit = defineEmits<{
  add: [];
  edit: [index: number];
  delete: [index: number];
  reorder: [items: KeyValueItem[]];
}>();

const { t } = useI18n();

const draggedIndex = ref<number | null>(null);
const dragOverIndex = ref<number | null>(null);

function onDragStart(index: number, event: DragEvent) {
  draggedIndex.value = index;
  if (event.dataTransfer) {
    event.dataTransfer.effectAllowed = "move";
  }
}

function onDrop(dropIndex: number) {
  const sourceIndex = draggedIndex.value;
  resetDrag();

  if (sourceIndex === null || sourceIndex === dropIndex) return;

  const updatedList = [...props.items];
  const [movedItem] = updatedList.splice(sourceIndex, 1);
  if (movedItem) {
    updatedList.splice(dropIndex, 0, movedItem);
    emit("reorder", updatedList);
  }
}

function resetDrag() {
  draggedIndex.value = null;
  dragOverIndex.value = null;
}
</script>
