<template>
  <div
    class="d-flex align-center"
    :title="visibilityTitle || undefined"
    :aria-label="visibilityTitle || undefined"
  >
    <v-icon
      :icon="visibilityConfig.icon"
      :color="visibilityConfig.color"
    />
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";

import { Visibility } from "@/api/generated/appdash-backend/models/Visibility";
import { useEnum } from "@/composables/useEnum";
import { EnumName } from "@/constants";
import { getVisibilityConfig } from "@/util/appHelpers";

const { visibility = null } = defineProps<{
  visibility?: Visibility | null;
}>();

const { getTitle } = useEnum();

const visibilityConfig = computed(() => getVisibilityConfig(visibility));

const visibilityTitle = computed(() =>
  getTitle(EnumName.VISIBILITY, visibility)
);
</script>
