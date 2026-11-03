<template>
  <div
    class="d-flex align-center"
    :title="statusTitle"
    :aria-label="statusTitle"
  >
    <v-icon
      :icon="statusConfig.icon"
      color="medium-emphasis"
    />
  </div>
</template>

<script setup lang="ts">
import {
  mdiAccountArrowRightOutline,
  mdiAccountOutline,
  mdiCheckCircleOutline,
  mdiCircleEditOutline,
  mdiCloseCircleOutline,
  mdiEarth,
  mdiInformationOutline,
  mdiProgressClock,
  mdiShieldAccountOutline,
  mdiShieldHalfFull,
  mdiShieldLockOutline,
  mdiStopCircleOutline,
  mdiTimerSand,
} from "@mdi/js";
import { computed } from "vue";

import { Status } from "@/api/generated/appdash-backend/models/Status";
import { useEnum } from "@/composables/useEnum";

const props = withDefaults(
  defineProps<{
    status?: Status | string;
  }>(),
  {
    status: "",
  }
);

interface StatusConfig {
  icon: string;
}

const { getTitle } = useEnum();

const DEFAULT_STATUS_CONFIG: StatusConfig = {
  icon: mdiInformationOutline,
};

const STATUS_MAP: Record<string, StatusConfig> = {
  [Status.PLANNED]: { icon: mdiInformationOutline },
  [Status.IN_PROGRESS]: { icon: mdiCircleEditOutline },
  [Status.PRODUCTIVE]: { icon: mdiCheckCircleOutline },
  [Status.RESUBMISSION]: { icon: mdiProgressClock },
  [Status.REJECTED]: { icon: mdiCloseCircleOutline },
  [Status.STOPPED]: { icon: mdiStopCircleOutline },
  [Status.PUBLIC]: { icon: mdiEarth },
  [Status.WAITING]: { icon: mdiTimerSand },
  [Status.WAITING_FOR_CUSTOMER]: { icon: mdiAccountOutline },
  [Status.WAITING_FOR_MANUFACTURER]: { icon: mdiAccountArrowRightOutline },
  [Status.WAITING_FOR_DP]: { icon: mdiShieldAccountOutline },
  [Status.WAITING_FOR_IS]: { icon: mdiShieldLockOutline },
  [Status.WAITING_FOR_DP_IS]: { icon: mdiShieldHalfFull },
};

const statusConfig = computed<StatusConfig>(() => {
  if (!props.status) return DEFAULT_STATUS_CONFIG;
  const upper = props.status.toUpperCase();
  return STATUS_MAP[props.status] ?? STATUS_MAP[upper] ?? DEFAULT_STATUS_CONFIG;
});

const statusTitle = computed(() => {
  if (!props.status) return "";
  return getTitle("status", props.status);
});
</script>
