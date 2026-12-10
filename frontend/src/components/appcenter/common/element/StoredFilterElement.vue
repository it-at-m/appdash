<template>
  <v-card
    class="stored-filter-card d-flex flex-column ga-2 pa-3 bg-surface cursor-pointer user-select-none"
    tabindex="0"
    :aria-label="preset.name"
    @pointerdown="handleCardPointerDown"
    @click="handleCardClick"
    @keydown.enter.self="handleCardClick"
    @keydown.space.self.prevent="handleCardClick"
  >
    <div class="d-flex align-center justify-space-between ga-2">
      <div class="d-flex align-center ga-1 flex-grow-1 min-w-0">
        <drag-handle-btn
          v-if="canReorder && !isEditing"
          @enable-drag="emit('enable-drag')"
        />

        <div
          v-if="isEditing"
          class="flex-grow-1"
          @click.stop
          @mousedown.stop
          @pointerdown.stop
        >
          <v-text-field
            v-model="editingName"
            autofocus
            maxlength="100"
            @click.stop
            @mousedown.stop
            @blur="saveRename"
            @keydown.enter.stop="saveRename"
            @keydown.esc.stop="cancelRename"
          />
        </div>
        <span
          v-else
          class="font-weight-bold text-truncate"
        >
          {{ preset.name }}
        </span>
      </div>

      <div
        v-if="!isEditing"
        class="d-flex align-center ga-1 flex-shrink-0"
      >
        <v-btn
          density="comfortable"
          :icon="mdiPencil"
          :title="t('common.actions.edit')"
          :aria-label="t('common.actions.edit')"
          @click.stop="startRename"
        />
        <v-btn
          density="comfortable"
          :icon="mdiDelete"
          :color="STATUS_INDICATORS.ERROR"
          :title="t('common.actions.delete')"
          :aria-label="t('common.actions.delete')"
          @click.stop="emit('delete', preset.id)"
        />
      </div>

      <div
        v-else
        class="d-flex align-center ga-1 flex-shrink-0"
        @click.stop
        @mousedown.stop
        @pointerdown.stop
      >
        <v-btn
          density="comfortable"
          :icon="mdiCheck"
          :color="STATUS_INDICATORS.SUCCESS"
          :disabled="!canSave"
          :title="t('common.actions.save')"
          :aria-label="t('common.actions.save')"
          @mousedown.prevent
          @click.stop="saveRename"
        />

        <v-btn
          density="comfortable"
          :icon="mdiClose"
          :color="STATUS_INDICATORS.ERROR"
          :title="t('common.actions.cancel')"
          :aria-label="t('common.actions.cancel')"
          @mousedown.prevent
          @click.stop="cancelRename"
        />
      </div>
    </div>

    <template v-if="formattedRuleGroups.length > 0">
      <div class="d-flex flex-column ga-2 text-body-2">
        <div
          v-for="(group, groupIdx) in formattedRuleGroups"
          :key="`group-${groupIdx}`"
          class="d-flex align-baseline ga-2"
        >
          <span
            v-if="formattedRuleGroups.length > 1"
            class="conjunction-label text-caption font-weight-bold text-primary flex-shrink-0"
          >
            {{
              groupIdx > 0
                ? getTitle(EnumName.FILTER_CONJUNCTION, FilterConjunction.AND)
                : ""
            }}
          </span>

          <div class="d-flex flex-column ga-1 flex-grow-1 min-w-0">
            <div
              v-for="(item, itemIdx) in group"
              :key="`${item.key}-${itemIdx}`"
              class="d-flex align-baseline ga-2 min-w-0"
            >
              <span
                v-if="itemIdx > 0"
                class="text-caption font-weight-bold text-primary flex-shrink-0"
              >
                {{
                  getTitle(EnumName.FILTER_CONJUNCTION, FilterConjunction.OR)
                }}
              </span>

              <span class="text-medium-emphasis min-w-0">
                {{ item.text }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </template>
  </v-card>
</template>

<script setup lang="ts">
import type { SavedFilterPreset } from "@/stores/filter";

import { mdiCheck, mdiClose, mdiDelete, mdiPencil } from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import { FilterConjunction } from "@/api/generated/appdash-backend/models/FilterConjunction";
import DragHandleBtn from "@/components/appcenter/common/element/DragHandleBtn.vue";
import { useEnum } from "@/composables/useEnum";
import { EnumName, STATUS_INDICATORS } from "@/constants";
import { groupRulesIntoConjunctionGroups } from "@/stores/filter";
import { useFilterSchema } from "@/util/filterSchema";

const { t } = useI18n();
const { getTitle, formatBoolean } = useEnum();
const { fieldMap, getFieldLabel } = useFilterSchema();

const props = withDefaults(
  defineProps<{
    preset: SavedFilterPreset;
    canReorder?: boolean;
  }>(),
  {
    canReorder: false,
  }
);

const emit = defineEmits<{
  apply: [preset: SavedFilterPreset];
  rename: [id: number, name: string];
  delete: [id: number];
  "enable-drag": [];
}>();

const isEditing = ref(false);
const editingName = ref("");
let wasEditingOnPointerDown = false;

const canSave = computed(() => Boolean(editingName.value.trim()));

const formattedRuleGroups = computed(() =>
  groupRulesIntoConjunctionGroups(props.preset.rules).map((group) =>
    group.map((r) => {
      const operatorSymbol = getTitle(EnumName.FILTER_OPERATOR, r.operator);
      return {
        key: `${r.field}-${r.operator}-${r.value}`,
        text: `${getFieldLabel(r.field)} ${operatorSymbol} ${getRuleDisplayValue(r.field, r.value)}`,
      };
    })
  )
);

function handleCardPointerDown(): void {
  wasEditingOnPointerDown = isEditing.value;
}

function handleCardClick(): void {
  if (isEditing.value || wasEditingOnPointerDown) {
    wasEditingOnPointerDown = false;
    return;
  }
  emit("apply", props.preset);
}

function startRename(): void {
  wasEditingOnPointerDown = false;
  isEditing.value = true;
  editingName.value = props.preset.name;
}

function saveRename(): void {
  if (!isEditing.value) return;
  const trimmed = editingName.value.trim();
  if (trimmed) {
    emit("rename", props.preset.id, trimmed);
  }
  isEditing.value = false;
}

function cancelRename(): void {
  isEditing.value = false;
  editingName.value = "";
}

function getRuleDisplayValue(field: string, value: string): string {
  const def = fieldMap.value.get(field);
  if (!def) return value;

  if (def.type === "enum") {
    return getTitle(def.enumName, value);
  }

  if (def.type === "boolean") {
    return formatBoolean(value);
  }

  return value;
}
</script>

<style scoped>
.stored-filter-card {
  transition:
    border-color 0.15s ease,
    background-color 0.15s ease;
}

.stored-filter-card:hover {
  border-color: color-mix(
    in srgb,
    rgb(var(--v-theme-primary)) 60%,
    transparent
  );
}

.conjunction-label {
  min-width: 2.25rem;
}
</style>
