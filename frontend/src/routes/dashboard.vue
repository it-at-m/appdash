<template>
  <v-container class="pa-4">
    <div class="d-flex align-center justify-space-between mb-2">
      <h1 class="text-h4 font-weight-bold ma-0">
        {{ t("views.dashboard.title") }}
      </h1>
    </div>
  </v-container>
</template>

<script setup lang="ts">
import { onMounted } from "vue";
import { useI18n } from "vue-i18n";

import { logger } from "@/plugins/logger";
import { Role } from "@/types/Role";

definePage({
  meta: {
    titleKey: "views.dashboard.title",
    hasAnyRole: [Role.ADMIN, Role.BETRIEB],
  },
});

const { t } = useI18n();
const log = logger.withTag("Dashboard");

onMounted(async () => {
  log.info("Dashboard");
});
</script>
