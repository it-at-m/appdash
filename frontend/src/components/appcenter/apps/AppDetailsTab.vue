<template>
  <v-row>
    <v-col
      cols="12"
      lg="6"
      class="d-flex flex-column ga-4"
    >
      <app-info-widget
        :app="app"
        :can-edit="isAdmin"
        :save-app="saveApp"
        @update:app="emit('update:app', $event)"
      />

      <app-history-widget :app="app" />

      <app-files-widget :app="app" />
    </v-col>

    <v-col
      cols="12"
      lg="6"
      class="d-flex flex-column ga-4"
    >
      <app-process-widget
        :app="app"
        :can-edit="isAdmin"
        @open-process="emit('open-process', $event)"
      />

      <app-customer-widget
        :app="app"
        :can-edit="isAdmin"
        :save-app="saveApp"
        @update:app="emit('update:app', $event)"
      />

      <app-scans-widget :app="app" />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { SaveUpdateOptions } from "@/composables/useApiAction";

import AppCustomerWidget from "@/components/appcenter/apps/detail/AppCustomerWidget.vue";
import AppFilesWidget from "@/components/appcenter/apps/detail/AppFilesWidget.vue";
import AppHistoryWidget from "@/components/appcenter/apps/detail/AppHistoryWidget.vue";
import AppInfoWidget from "@/components/appcenter/apps/detail/AppInfoWidget.vue";
import AppProcessWidget from "@/components/appcenter/apps/detail/AppProcessWidget.vue";
import AppScansWidget from "@/components/appcenter/apps/detail/AppScansWidget.vue";

const {
  app,
  isAdmin = false,
  saveApp = undefined,
} = defineProps<{
  app: AppDetailDTO;
  isAdmin?: boolean;
  saveApp?: (
    updated: Partial<AppDetailDTO>,
    options?: SaveUpdateOptions
  ) => Promise<boolean>;
}>();

const emit = defineEmits<{
  "open-process": [proc: AppProcessDetailDTO];
  "update:app": [updated: Partial<AppDetailDTO>];
}>();
</script>
