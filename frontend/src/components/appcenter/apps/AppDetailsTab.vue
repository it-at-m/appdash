<template>
  <v-row density="comfortable">
    <v-col class="d-flex flex-column ga-4">
      <app-info-widget
        :app="app"
        @update-app="emit('update-app', $event)"
      />

      <app-history-widget :app="app" />

      <app-files-widget :app="app" />
    </v-col>

    <v-col class="d-flex flex-column ga-4">
      <app-process-widget
        :app="app"
        @open-process="emit('open-process', $event)"
        @add-process="emit('add-process')"
      />

      <app-customer-widget
        :app="app"
        @update:app="emit('update-app', $event)"
      />

      <app-scans-widget :app="app" />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessType } from "@/routes/apps/detail.vue";

import AppCustomerWidget from "@/components/appcenter/apps/detail/AppCustomerWidget.vue";
import AppFilesWidget from "@/components/appcenter/apps/detail/AppFilesWidget.vue";
import AppHistoryWidget from "@/components/appcenter/apps/detail/AppHistoryWidget.vue";
import AppInfoWidget from "@/components/appcenter/apps/detail/AppInfoWidget.vue";
import AppProcessWidget from "@/components/appcenter/apps/detail/AppProcessWidget.vue";
import AppScansWidget from "@/components/appcenter/apps/detail/AppScansWidget.vue";

defineProps<{
  app: AppDetailDTO;
}>();

const emit = defineEmits<{
  "open-process": [proc: AppProcessType];
  "add-process": [];
  "update-app": [updated: Partial<AppDetailDTO>];
}>();
</script>
