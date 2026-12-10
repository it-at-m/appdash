<template>
  <base-widget-card
    :title="t('views.home.status.title')"
    :icon="mdiCloud"
  >
    <div class="flex-grow-1 overflow-y-auto">
      <div
        v-for="(item, index) in endpoints"
        :key="item.url"
        class="d-flex align-center justify-space-between py-3"
        :class="{ 'border-b': index < endpoints.length - 1 }"
        :title="getStatusText(item)"
        :aria-label="getStatusText(item)"
      >
        <div class="d-flex align-center text-truncate mr-2 px-2">
          <span
            class="pulse-dot mr-3 flex-shrink-0"
            :class="STATUS_DOT_CLASS[item.status]"
          />

          <span class="font-weight-medium text-truncate">
            {{ item.getName() }}
          </span>
        </div>
      </div>
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import { mdiCloud } from "@mdi/js";
import { onBeforeUnmount, onMounted, ref } from "vue";
import { useI18n } from "vue-i18n";

import { checkHealth } from "@/api/healthstate-client";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import { API_ENDPOINTS } from "@/constants";
import { logger } from "@/plugins/logger";

const EndpointStatus = {
  UP: "UP",
  DOWN: "DOWN",
  CHECKING: "CHECKING",
} as const;

type EndpointStatus = (typeof EndpointStatus)[keyof typeof EndpointStatus];

interface EndpointItem {
  getName: () => string;
  url: string;
  status: EndpointStatus;
}

const STATUS_DOT_CLASS: Record<EndpointStatus, string> = {
  [EndpointStatus.UP]: "is-up",
  [EndpointStatus.DOWN]: "is-down",
  [EndpointStatus.CHECKING]: "is-checking",
};

const log = logger.withTag("StatusWidget");
const { t } = useI18n();

const endpoints = ref<EndpointItem[]>([
  {
    getName: () => t("views.home.status.endpoints.apiGateway"),
    url: API_ENDPOINTS.ACTUATOR_HEALTH,
    status: EndpointStatus.CHECKING,
  },
  {
    getName: () => t("views.home.status.endpoints.backendCluster"),
    url: API_ENDPOINTS.BACKEND_ACTUATOR_HEALTH,
    status: EndpointStatus.CHECKING,
  },
]);

let isDisposed = false;

function getStatusText(item: EndpointItem): string {
  const name = item.getName();
  switch (item.status) {
    case EndpointStatus.UP:
      return t("views.home.status.up", { name });
    case EndpointStatus.DOWN:
      return t("views.home.status.down", { name });
    case EndpointStatus.CHECKING:
      return t("views.home.status.checking", { name });
  }
}

async function verifyEndpoint(item: EndpointItem) {
  item.status = EndpointStatus.CHECKING;
  try {
    const res = await checkHealth(item.url);
    if (isDisposed) return;
    item.status =
      res?.status === EndpointStatus.UP
        ? EndpointStatus.UP
        : EndpointStatus.DOWN;
    log.debug(`Health check for [${item.getName()}]:`, item.status);
  } catch (err) {
    if (isDisposed) return;
    item.status = EndpointStatus.DOWN;
    log.debug(
      `Health check failed for [${item.getName()}] at ${item.url}:`,
      err
    );
  }
}

async function checkAllEndpoints() {
  await Promise.allSettled(endpoints.value.map((ep) => verifyEndpoint(ep)));
}

onMounted(() => {
  void checkAllEndpoints();
});

onBeforeUnmount(() => {
  isDisposed = true;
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
  transition: background-color 0.2s ease;
}

.pulse-dot.is-checking {
  background-color: rgba(var(--v-theme-on-surface), 0.38);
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

@media (prefers-reduced-motion: reduce) {
  .pulse-dot.is-up::after {
    animation: none;
  }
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
