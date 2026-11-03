<template>
  <v-container
    fluid
    class="pa-4"
  >
    <div class="mb-2">
      <h1 class="text-h4 font-weight-bold ma-0">
        {{ t("views.home.header") }}
      </h1>
    </div>

    <v-row
      density="comfortable"
      align="stretch"
    >
      <v-col class="d-flex flex-column">
        <recent-status-change-widget />
      </v-col>

      <v-col class="d-flex flex-column">
        <security-hotspots-widget />
      </v-col>

      <v-col class="d-flex flex-column">
        <status-widget />
      </v-col>

      <v-col class="d-flex flex-column">
        <overview-widget />
      </v-col>
    </v-row>
  </v-container>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

import OverviewWidget from "@/components/appcenter/home/OverviewWidget.vue";
import RecentStatusChangeWidget from "@/components/appcenter/home/RecentStatusChangeWidget.vue";
import SecurityHotspotsWidget from "@/components/appcenter/home/SecurityHotspotsWidget.vue";
import StatusWidget from "@/components/appcenter/home/StatusWidget.vue";
import { Role } from "@/types/Role";

definePage({
  meta: {
    hasAnyRole: [Role.ADMIN, Role.BETRIEB, Role.USER],
  },
});

const { t } = useI18n();
</script>
