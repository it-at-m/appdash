<template>
  <div
    class="d-flex align-center"
    :title="priorityTitle"
    :aria-label="priorityTitle"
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

const props = withDefaults(
  defineProps<{
    priority?: Priority | string;
  }>(),
  {
    priority: "",
  }
);

interface PriorityConfig {
  icon: string;
  color: string;
}

const { getTitle } = useEnum();

const DEFAULT_PRIORITY_CONFIG: PriorityConfig = {
  icon: mdiMinus,
  color: "medium-emphasis",
};

const PRIORITY_MAP: Record<string, PriorityConfig> = {
  [Priority.HIGHEST]: { icon: mdiChevronDoubleUp, color: "sunsetOrange" },
  [Priority.HIGH]: { icon: mdiChevronUp, color: "amberFlame" },
  [Priority.DEFAULT]: { icon: mdiMinus, color: "medium-emphasis" },
  [Priority.LOW]: { icon: mdiChevronDown, color: "deepSky" },
  [Priority.LOWEST]: { icon: mdiChevronDoubleDown, color: "auroraGreen" },
};

const priorityConfig = computed<PriorityConfig>(() => {
  if (!props.priority) return DEFAULT_PRIORITY_CONFIG;
  const upper = props.priority.toUpperCase();
  return (
    PRIORITY_MAP[props.priority] ??
    PRIORITY_MAP[upper] ??
    DEFAULT_PRIORITY_CONFIG
  );
});

const priorityTitle = computed(() => {
  if (!props.priority) return "";
  return getTitle("priority", props.priority);
});
</script>
