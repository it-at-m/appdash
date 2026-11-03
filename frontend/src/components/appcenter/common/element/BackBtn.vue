<template>
  <v-btn
    icon
    variant="plain"
    density="comfortable"
    :to="to"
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

interface Props {
  to?: RouteLocationRaw;
  iconSize?: string | number;
}

const props = withDefaults(defineProps<Props>(), {
  to: undefined,
  iconSize: "large",
});

const emit = defineEmits<{
  click: [event: MouseEvent];
}>();

const { t } = useI18n();
const router = useRouter();

function onClick(event: MouseEvent) {
  emit("click", event);
  if (!props.to) {
    router.back();
  }
}
</script>
