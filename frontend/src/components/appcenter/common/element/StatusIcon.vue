<template>
  <div
    class="d-inline-flex align-center ga-1"
    :title="!showLabel ? statusTitle || undefined : undefined"
    :aria-label="statusTitle || undefined"
  >
    <v-icon
      :icon="statusConfig.icon"
      :color="colored ? statusConfig.color : 'medium-emphasis'"
      :size="size"
      class="flex-shrink-0"
    />
    <span v-if="showLabel">{{ statusTitle || EMPTY_PLACEHOLDER }}</span>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";

import { Status } from "@/api/generated/appdash-backend/models/Status";
import { useEnum } from "@/composables/useEnum";
import { EMPTY_PLACEHOLDER, EnumName } from "@/constants";
import { getStatusConfig } from "@/util/timeline";

const {
  status = null,
  showLabel = false,
  colored = false,
  size = undefined,
} = defineProps<{
  status?: Status | string | null;
  showLabel?: boolean;
  colored?: boolean;
  size?: string | number;
}>();

const { getTitle } = useEnum();

const statusConfig = computed(() => getStatusConfig(status as Status | null));
const statusTitle = computed(() => getTitle(EnumName.STATUS, status));
</script>
