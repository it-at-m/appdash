<template>
  <div
    class="text-decoration-none text-high-emphasis border d-flex align-center justify-space-between py-3 pr-3 process-row mb-2"
    @click="emit('click', process)"
  >
    <div class="d-flex align-center flex-wrap ga-2 mx-3">
      <v-icon
        :icon="osIcon"
        :title="osTitle"
        :aria-label="osTitle"
      />
      <clients-element
        :clients="process.clientInfos"
        :fallback="fallbackTitle"
      />
    </div>

    <div class="d-flex align-center">
      <v-chip
        v-if="process.isPilot"
        color="pilot"
        class="font-weight-medium mr-2"
      >
        {{ t("common.pilot") }}
      </v-chip>

      <v-chip
        v-if="process.isCritical"
        size="small"
        density="comfortable"
        color="critical"
        class="font-weight-medium mr-2"
      >
        {{ t("common.critical") }}
      </v-chip>

      <status-icon
        v-if="process.status"
        :status="process.status"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { AppProcessSummaryDTO } from "@/api/generated/appdash-backend/models/AppProcessSummaryDTO";

import { mdiAndroid, mdiApple, mdiCogOutline } from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import { OS } from "@/api/generated/appdash-backend/models/OS";
import ClientsElement from "@/components/appcenter/common/element/ClientsElement.vue";
import StatusIcon from "@/components/appcenter/common/element/StatusIcon.vue";
import { useEnum } from "@/composables/useEnum";

type ProcessType = AppProcessSummaryDTO | AppProcessDetailDTO;

const props = defineProps<{
  process: ProcessType;
}>();

const emit = defineEmits<{
  click: [proc: ProcessType];
}>();

const { t } = useI18n();
const { getTitle } = useEnum();

const fallbackTitle = computed(() => {
  const p = props.process as Record<string, unknown>;
  if (typeof p.description === "string" && p.description.trim()) {
    return p.description;
  }
  return `Prozess #${props.process.id ?? "-"}`;
});

const osIcon = computed(() => {
  if (props.process.os === OS.IOS) return mdiApple;
  if (props.process.os === OS.ANDROID) return mdiAndroid;
  return mdiCogOutline;
});

const osTitle = computed(() => {
  if (!props.process.os) return "";
  return getTitle("os", props.process.os);
});
</script>

<style scoped>
.process-row {
  background-color: rgb(var(--v-theme-surface));
  transition: background-color 0.2s ease;
  cursor: pointer;
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  padding-left: 0;
  height: 48px;
}

.process-row:hover {
  background-color: rgba(var(--v-theme-on-surface), 0.08);
}
</style>
