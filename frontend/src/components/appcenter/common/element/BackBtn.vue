<template>
  <v-btn
    icon
    variant="plain"
    density="comfortable"
    :active="false"
    :title="t('common.actions.back')"
    :aria-label="t('common.actions.back')"
    @click="onClick"
  >
    <v-icon
      :size="iconSize"
      :icon="mdiChevronLeft"
    />
  </v-btn>
</template>

<script setup lang="ts">
import type { RouteLocationRaw } from "vue-router";

import { mdiChevronLeft } from "@mdi/js";
import { useI18n } from "vue-i18n";
import { useRouter } from "vue-router";

import { ROUTES } from "@/constants";

const { to = undefined, iconSize = "large" } = defineProps<{
  to?: RouteLocationRaw;
  iconSize?: string | number;
}>();

const emit = defineEmits<{ click: [event: MouseEvent] }>();

const { t } = useI18n();
const router = useRouter();

function onClick(event: MouseEvent) {
  emit("click", event);
  if (window.history.state?.back) {
    router.back();
  } else {
    void router.push(to ?? ROUTES.APPS);
  }
}
</script>
