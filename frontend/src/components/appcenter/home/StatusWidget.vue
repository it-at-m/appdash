<template>
  <base-widget-card
    :title="t('views.home.status.title')"
    :icon="mdiCloud"
  >
    <v-virtual-scroll
      :items="endpoints"
      class="fill-height"
    >
      <template #default="{ item, index }">
        <div
          class="d-flex align-center justify-space-between py-3 cursor-pointer"
          :class="{ 'border-b': index < endpoints.length - 1 }"
          :title="getStatusText(item)"
        >
          <div class="d-flex align-center text-truncate mr-2 px-2">
            <v-progress-circular
              v-if="item.status === 'CHECKING'"
              indeterminate
              size="14"
              width="2"
              class="mr-3 flex-shrink-0"
            />

            <span
              v-else
              class="pulse-dot mr-3 flex-shrink-0"
              :class="item.status === 'UP' ? 'is-up' : 'is-down'"
            />

            <span class="text-body-2 font-weight-medium text-truncate">
              {{ item.name }}
            </span>
          </div>
        </div>
      </template>
    </v-virtual-scroll>
  </base-widget-card>
</template>

<script setup lang="ts">
import { mdiCloud } from "@mdi/js";
import { onMounted, ref } from "vue";
import { useI18n } from "vue-i18n";

import { checkHealth } from "@/api/healthstate-client";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import { logger } from "@/plugins/logger";

interface EndpointItem {
  name: string;
  url: string;
  status: "UP" | "DOWN" | "CHECKING";
}

const log = logger.withTag("StatusWidget");
const { t } = useI18n();

const endpoints = ref<EndpointItem[]>([
  {
    name: "API Gateway",
    url: "/actuator/health",
    status: "CHECKING",
  },
  {
    name: "Backend Cluster",
    url: "/api/backend/actuator/health",
    status: "CHECKING",
  },
]);

function getStatusText(item: EndpointItem): string {
  if (item.status === "UP") {
    return `${item.name} verfügbar`;
  }
  if (item.status === "DOWN") {
    return `${item.name} nicht verfügbar`;
  }
  return `${item.name} wird geprüft...`;
}

async function verifyEndpoint(item: EndpointItem) {
  item.status = "CHECKING";
  try {
    const res = await checkHealth(item.url);
    item.status = res?.status === "UP" ? "UP" : "DOWN";
    log.debug(`Health check for [${item.name}]:`, item.status);
  } catch (err) {
    item.status = "DOWN";
    log.debug(`Health check failed for [${item.name}] at ${item.url}:`, err);
  }
}

async function checkAllEndpoints() {
  await Promise.all(endpoints.value.map((ep) => verifyEndpoint(ep)));
}

onMounted(() => {
  checkAllEndpoints();
});
</script>

<style scoped>
.pulse-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.pulse-dot.is-down {
  background-color: rgb(var(--v-theme-error));
}

.pulse-dot.is-up {
  background-color: rgb(var(--v-theme-success));
}

.pulse-dot.is-up::after {
  content: "";
  position: absolute;
  inset: 0;
  border-radius: 50%;
  background-color: rgb(var(--v-theme-success));
  animation: smooth-radar 2.2s cubic-bezier(0.96, 1, 0.3, 1) infinite;
  pointer-events: none;
}

@keyframes smooth-radar {
  0% {
    transform: scale(1);
    opacity: 0.85;
  }
  60% {
    opacity: 0.25;
  }
  100% {
    transform: scale(1.8);
    opacity: 0;
  }
}
</style>
