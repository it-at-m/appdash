<template>
  <div>
    <v-row density="comfortable">
      <v-col />
    </v-row>
  </div>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";

defineProps<{
  app: AppDetailDTO;
}>();
</script>
