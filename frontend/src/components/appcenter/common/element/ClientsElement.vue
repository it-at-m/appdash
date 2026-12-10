<template>
  <div
    v-if="clientList.length > 0"
    class="d-inline-flex align-center flex-wrap ga-3"
  >
    <span
      v-for="client in visibleClients"
      :key="client"
      class="client-text font-weight-bold user-select-none"
      :style="{ '--client-gradient': getClientGradient(client) }"
    >
      {{ client }}
    </span>

    <v-menu
      v-if="hasMore"
      :open-delay="0"
      :close-delay="150"
      open-on-hover
    >
      <template #activator="{ props: menuProps }">
        <v-chip
          v-bind="menuProps"
          variant="tonal"
          rounded="lg"
          class="font-weight-bold cursor-pointer"
        >
          {{ `+${remainingClients.length}` }}
        </v-chip>
      </template>

      <v-sheet
        class="py-4 px-5"
        max-width="300"
      >
        <div class="d-flex flex-wrap align-center ga-4">
          <span
            v-for="client in remainingClients"
            :key="client"
            class="client-text font-weight-bold user-select-none"
            :style="{ '--client-gradient': getClientGradient(client) }"
          >
            {{ client }}
          </span>
        </div>
      </v-sheet>
    </v-menu>
  </div>

  <span
    v-else-if="fallback"
    class="font-weight-medium text-medium-emphasis text-no-wrap"
  >
    {{ fallback }}
  </span>
</template>

<script setup lang="ts">
import type { InfoMappingDTO } from "@/api/generated/appdash-backend/models/InfoMappingDTO";

import { computed } from "vue";

import { Client } from "@/api/generated/appdash-backend/models/Client";

const {
  clients = [],
  maxVisible = 3,
  fallback = "",
} = defineProps<{
  clients?: string[] | InfoMappingDTO[] | null;
  maxVisible?: number;
  fallback?: string;
}>();

const DEFAULT_GRADIENT =
  "linear-gradient(135deg, rgb(var(--v-theme-cosmicIndigo)) 0%, rgb(var(--v-theme-digitalCyan)) 100%)";

const CATEGORIES: { clients: Client[]; gradient: string }[] = [
  {
    clients: [Client.AWM, Client.ITM, Client.MSE],
    gradient:
      "linear-gradient(135deg, rgb(var(--v-theme-sunsetOrange)) 0%, rgb(var(--v-theme-submarineBlue)) 100%)",
  },
  {
    clients: [Client.PZI, Client.MKS, Client.DBM],
    gradient:
      "linear-gradient(135deg, rgb(var(--v-theme-monolithSlate)) 0%, rgb(var(--v-theme-lunarSilver)) 100%)",
  },
  {
    clients: [Client.KVR, Client.KOM, Client.RAW],
    gradient:
      "linear-gradient(135deg, rgb(var(--v-theme-crimsonBlaze)) 0%, rgb(var(--v-theme-amberFlame)) 100%)",
  },
  {
    clients: [Client.SOZ, Client.RBS, Client.KULT, Client.GSR],
    gradient:
      "linear-gradient(135deg, rgb(var(--v-theme-amberFlame)) 0%, rgb(var(--v-theme-sunsetOrange)) 100%)",
  },
  {
    clients: [Client.POR, Client.DIR, Client.RIT, Client.SKA],
    gradient:
      "linear-gradient(135deg, rgb(var(--v-theme-pacificBlue)) 0%, rgb(var(--v-theme-digitalCyan)) 100%)",
  },
  {
    clients: [Client.BAU, Client.MOR, Client.PLAN, Client.RKU],
    gradient:
      "linear-gradient(135deg, rgb(var(--v-theme-auroraGreen)) 0%, rgb(var(--v-theme-deepSky)) 100%)",
  },
  {
    clients: [Client.STADTWEIT],
    gradient: DEFAULT_GRADIENT,
  },
];

const CLIENT_GRADIENT_MAP = new Map<string, string>();
for (const entry of CATEGORIES) {
  for (const client of entry.clients) {
    CLIENT_GRADIENT_MAP.set(client, entry.gradient);
  }
}

function getClientGradient(clientRaw: string): string {
  const key = clientRaw.toUpperCase().replaceAll("@", "").trim();
  return CLIENT_GRADIENT_MAP.get(key) ?? DEFAULT_GRADIENT;
}

const clientList = computed<string[]>(() => {
  if (!Array.isArray(clients)) return [];
  return clients
    .map((item) =>
      typeof item === "string" ? item : item?.value || item?.key || ""
    )
    .filter(Boolean);
});

const visibleClients = computed(() => clientList.value.slice(0, maxVisible));
const remainingClients = computed(() => clientList.value.slice(maxVisible));
const hasMore = computed(() => remainingClients.value.length > 0);
</script>

<style scoped>
.client-text {
  background: var(--client-gradient);
  background-clip: text;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  display: inline-block;
  line-height: 1.2;
  letter-spacing: 0.5px;
}
</style>
