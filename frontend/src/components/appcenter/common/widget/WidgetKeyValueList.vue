<template>
  <div class="flex-grow-1 d-flex flex-column overflow-y-auto px-2 pb-2">
    <widget-empty-state
      v-if="items.length === 0"
      :icon="emptyIcon"
      :text="emptyText"
    >
      <v-btn
        v-if="!readonly"
        :prepend-icon="mdiPlus"
        @click="emit('add')"
      >
        {{ t("common.actions.add") }}
      </v-btn>
    </widget-empty-state>

    <v-list
      v-else
      class="pa-0 pt-1"
      rounded="0"
      bg-color="transparent"
    >
      <draggable-list-item
        v-for="(item, index) in items"
        :key="item.id ?? `${item.key}-${index}`"
        v-slot="{ enableDrag }"
        :drag="itemDrag"
        :index="index"
        :disabled="readonly || items.length <= 1"
        class="mb-2"
      >
        <v-list-item
          variant="flat"
          border
          class="transition-swing"
        >
          <template
            v-if="!readonly && items.length > 1"
            #prepend
          >
            <drag-handle-btn @enable-drag="enableDrag" />
          </template>

          <v-list-item-title
            class="text-body-small font-weight-bold text-truncate d-block"
          >
            {{ item.key }}
          </v-list-item-title>

          <v-list-item-subtitle class="text-body-small text-truncate d-block">
            {{ item.value }}
          </v-list-item-subtitle>

          <template #append>
            <div class="d-flex align-center">
              <v-btn
                v-if="showUrlLink && isValidHttpUrl(item.value)"
                :icon="mdiOpenInNew"
                :href="item.value"
                target="_blank"
                rel="noopener noreferrer"
                class="mr-1"
                density="comfortable"
                size="small"
                :title="t('common.actions.open')"
                :aria-label="t('common.actions.open')"
              />

              <base-dropdown-menu v-if="!readonly">
                <template #activator="{ props: menuProps }">
                  <v-btn
                    :icon="mdiDotsVertical"
                    density="comfortable"
                    :title="t('common.actions.moreActions')"
                    :aria-label="t('common.actions.moreActions')"
                    v-bind="menuProps"
                  />
                </template>

                <v-list-item
                  :prepend-icon="mdiPencilOutline"
                  :title="t('common.actions.edit')"
                  @click="emit('edit', index)"
                />
                <v-list-item
                  :prepend-icon="mdiTrashCanOutline"
                  :color="STATUS_INDICATORS.ERROR"
                  :title="t('common.actions.delete')"
                  @click="emit('delete', index)"
                />
              </base-dropdown-menu>
            </div>
          </template>
        </v-list-item>
      </draggable-list-item>
    </v-list>
  </div>
</template>

<script setup lang="ts">
import type { KeyValueItem } from "@/composables/useKeyValueEditor";

import {
  mdiDotsVertical,
  mdiOpenInNew,
  mdiPencilOutline,
  mdiPlus,
  mdiTrashCanOutline,
} from "@mdi/js";
import { useI18n } from "vue-i18n";

import BaseDropdownMenu from "@/components/appcenter/common/element/BaseDropdownMenu.vue";
import DraggableListItem from "@/components/appcenter/common/element/DraggableListItem.vue";
import DragHandleBtn from "@/components/appcenter/common/element/DragHandleBtn.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import { useDragReorder } from "@/composables/useDragReorder";
import { isValidHttpUrl } from "@/composables/useKeyValueEditor";
import { STATUS_INDICATORS } from "@/constants";

const {
  items,
  emptyIcon = undefined,
  emptyText = undefined,
  showUrlLink = false,
  readonly = false,
} = defineProps<{
  items: KeyValueItem[];
  emptyIcon?: string;
  emptyText?: string;
  showUrlLink?: boolean;
  readonly?: boolean;
}>();

const emit = defineEmits<{
  add: [];
  edit: [index: number];
  delete: [index: number];
  reorder: [items: KeyValueItem[]];
}>();

const { t } = useI18n();

const itemDrag = useDragReorder(
  (fromIndex, toIndex) => {
    const updatedList = [...items];
    const [movedItem] = updatedList.splice(fromIndex, 1);
    if (movedItem) {
      updatedList.splice(toIndex, 0, movedItem);
      emit("reorder", updatedList);
    }
  },
  () => items.length
);
</script>
