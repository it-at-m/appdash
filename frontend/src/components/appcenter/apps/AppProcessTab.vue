<template>
  <v-row>
    <v-col
      cols="12"
      lg="6"
      class="d-flex flex-column ga-4"
    >
      <process-info-widget
        :process="process"
        :can-edit="isAdmin"
        :save-process="saveProcess"
        @update:process="emit('update:process', $event)"
      />

      <process-links-widget :process="process" />

      <process-history-widget
        :app-id="appId"
        :process="process"
        :can-edit="isAdmin"
        :current-username="currentUsername"
        :save-process="saveProcess"
        @update:process="emit('update:process', $event)"
      />
    </v-col>

    <v-col
      cols="12"
      lg="6"
      class="d-flex flex-column ga-4"
    >
      <process-rsm-widget
        :process="process"
        :can-edit="isAdmin"
        :save-process="saveProcess"
        @update:process="emit('update:process', $event)"
      />

      <process-customer-widget
        :process="process"
        :can-edit="isAdmin"
        :save-process="saveProcess"
        @update:process="emit('update:process', $event)"
      />

      <process-extra-widget
        :process="process"
        :can-edit="isAdmin"
        :save-process="saveProcess"
        @update:process="emit('update:process', $event)"
      />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { SaveUpdateOptions } from "@/composables/useApiAction";

import ProcessCustomerWidget from "@/components/appcenter/apps/process/ProcessCustomerWidget.vue";
import ProcessExtraWidget from "@/components/appcenter/apps/process/ProcessExtraWidget.vue";
import ProcessHistoryWidget from "@/components/appcenter/apps/process/ProcessHistoryWidget.vue";
import ProcessInfoWidget from "@/components/appcenter/apps/process/ProcessInfoWidget.vue";
import ProcessLinksWidget from "@/components/appcenter/apps/process/ProcessLinksWidget.vue";
import ProcessRsmWidget from "@/components/appcenter/apps/process/ProcessRsmWidget.vue";

const {
  appId = undefined,
  process,
  isAdmin = false,
  currentUsername = "",
  saveProcess = undefined,
} = defineProps<{
  appId?: number;
  process: AppProcessDetailDTO;
  isAdmin?: boolean;
  currentUsername?: string;
  saveProcess?: (
    updated: Partial<AppProcessDetailDTO>,
    options?: SaveUpdateOptions
  ) => Promise<boolean>;
}>();

const emit = defineEmits<{
  "update:process": [updated: Partial<AppProcessDetailDTO>];
}>();
</script>
