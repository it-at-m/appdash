<template>
  <v-row density="comfortable">
    <v-col class="d-flex flex-column ga-4">
      <process-info-widget
        :process="process"
        @update-process="emit('update-process', $event)"
      />

      <process-links-widget :process="process" />

      <process-history-widget :process="process" />
    </v-col>

    <v-col class="d-flex flex-column ga-4">
      <process-rsm-widget
        :process="process"
        @update-process="emit('update-process', $event)"
      />

      <process-customer-widget
        :process="process"
        @update-process="emit('update-process', $event)"
      />

      <process-extra-widget
        :process="process"
        @update-process="emit('update-process', $event)"
      />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import type { AppProcessType } from "@/routes/apps/detail.vue";

import ProcessCustomerWidget from "@/components/appcenter/apps/process/ProcessCustomerWidget.vue";
import ProcessExtraWidget from "@/components/appcenter/apps/process/ProcessExtraWidget.vue";
import ProcessHistoryWidget from "@/components/appcenter/apps/process/ProcessHistoryWidget.vue";
import ProcessInfoWidget from "@/components/appcenter/apps/process/ProcessInfoWidget.vue";
import ProcessLinksWidget from "@/components/appcenter/apps/process/ProcessLinksWidget.vue";
import ProcessRsmWidget from "@/components/appcenter/apps/process/ProcessRsmWidget.vue";

defineProps<{
  process: AppProcessType;
}>();

const emit = defineEmits<{
  "update-process": [updated: Partial<AppProcessType>];
}>();
</script>
