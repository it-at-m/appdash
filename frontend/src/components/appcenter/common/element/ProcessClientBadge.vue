<template>
  <div class="d-flex align-center ga-1 text-label-small overflow-hidden">
    <v-icon
      :icon="getProcessOsIcon(os)"
      size="15"
      class="text-medium-emphasis flex-shrink-0"
    />
    <clients-element
      :clients="clients"
      :fallback="fallback"
      :max-visible="maxVisible"
    />
  </div>
</template>

<script setup lang="ts">
import type { InfoMappingDTO } from "@/api/generated/appdash-backend/models/InfoMappingDTO";
import type { OS } from "@/api/generated/appdash-backend/models/OS";

import ClientsElement from "@/components/appcenter/common/element/ClientsElement.vue";
import { getProcessOsIcon } from "@/util/timeline";

const {
  os = undefined,
  clients = undefined,
  fallback = "",
  maxVisible = 2,
} = defineProps<{
  os?: OS;
  clients?: string[] | InfoMappingDTO[] | null;
  fallback?: string;
  maxVisible?: number;
}>();
</script>
