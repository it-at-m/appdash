<template>
  <div
    class="d-flex align-center"
    :title="priorityTitle || undefined"
    :aria-label="priorityTitle || undefined"
  >
    <v-icon
      :icon="priorityConfig.icon"
      :color="priorityConfig.color"
    />
  </div>
</template>

<script setup lang="ts">
import {
  mdiChevronDoubleDown,
  mdiChevronDoubleUp,
  mdiChevronDown,
  mdiChevronUp,
  mdiMinus,
} from "@mdi/js";
import { computed } from "vue";

import { Priority } from "@/api/generated/appdash-backend/models/Priority";
import { useEnum } from "@/composables/useEnum";
import { EnumName, THEME_COLORS } from "@/constants";

interface PriorityConfig {
  icon: string;
  color: string;
}

const { priority = null } = defineProps<{
  priority?: Priority | null;
}>();

const { getTitle } = useEnum();

const DEFAULT_PRIORITY_CONFIG: PriorityConfig = {
  icon: mdiMinus,
  color: THEME_COLORS.MEDIUM_EMPHASIS,
};

const PRIORITY_MAP = new Map<string, PriorityConfig>([
  [
    Priority.HIGHEST,
    { icon: mdiChevronDoubleUp, color: THEME_COLORS.SUNSET_ORANGE },
  ],
  [Priority.HIGH, { icon: mdiChevronUp, color: THEME_COLORS.AMBER_FLAME }],
  [Priority.DEFAULT, DEFAULT_PRIORITY_CONFIG],
  [Priority.LOW, { icon: mdiChevronDown, color: THEME_COLORS.DEEP_SKY }],
  [
    Priority.LOWEST,
    { icon: mdiChevronDoubleDown, color: THEME_COLORS.AURORA_GREEN },
  ],
]);

const priorityConfig = computed<PriorityConfig>(() => {
  if (!priority) return DEFAULT_PRIORITY_CONFIG;
  return (
    PRIORITY_MAP.get(priority) ??
    PRIORITY_MAP.get(priority.toUpperCase()) ??
    DEFAULT_PRIORITY_CONFIG
  );
});

const priorityTitle = computed(() => getTitle(EnumName.PRIORITY, priority));
</script>
