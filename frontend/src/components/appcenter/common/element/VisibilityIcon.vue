<template>
  <div
    class="d-flex align-center"
    :title="visibilityTitle"
    :aria-label="visibilityTitle"
  >
    <v-icon
      :icon="visibilityConfig.icon"
      :color="visibilityConfig.color"
    />
  </div>
</template>

<script setup lang="ts">
import { mdiEye, mdiEyeLock, mdiEyeLockOpen } from "@mdi/js";
import { computed } from "vue";

import { Visibility } from "@/api/generated/appdash-backend/models/Visibility";
import { useEnum } from "@/composables/useEnum";

const props = withDefaults(
  defineProps<{
    visibility?: Visibility | string;
  }>(),
  {
    visibility: "",
  }
);

interface VisibilityConfig {
  icon: string;
  color: string;
}

const { getTitle } = useEnum();

const DEFAULT_VISIBILITY_CONFIG: VisibilityConfig = {
  icon: mdiEye,
  color: "medium-emphasis",
};

const VISIBILITY_MAP: Record<string, VisibilityConfig> = {
  [Visibility.PUBLIC]: { icon: mdiEye, color: "medium-emphasis" },
  [Visibility.SERVICE]: { icon: mdiEyeLockOpen, color: "warning" },
  [Visibility.PRIVATE]: { icon: mdiEyeLock, color: "error" },
};

const visibilityConfig = computed<VisibilityConfig>(() => {
  if (!props.visibility) return DEFAULT_VISIBILITY_CONFIG;
  const upper = props.visibility.toUpperCase();
  return (
    VISIBILITY_MAP[props.visibility] ??
    VISIBILITY_MAP[upper] ??
    DEFAULT_VISIBILITY_CONFIG
  );
});

const visibilityTitle = computed(() => {
  if (!props.visibility) return "";
  return getTitle("visibility", props.visibility);
});
</script>
