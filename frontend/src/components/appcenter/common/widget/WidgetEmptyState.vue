<template>
  <v-empty-state
    :icon="icon || undefined"
    :title="title"
    :text="resolvedText"
    :size="size"
    min-height="0"
    class="flex-grow-1 pa-2"
  >
    <template
      v-if="slots.default"
      #actions
    >
      <slot />
    </template>
  </v-empty-state>
</template>

<script setup lang="ts">
import { mdiInboxOutline } from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

const {
  icon = mdiInboxOutline,
  title = undefined,
  text = undefined,
  size = 50,
} = defineProps<{
  icon?: string | null;
  title?: string;
  text?: string;
  size?: string | number;
}>();

const slots = defineSlots<{
  default?: () => unknown;
}>();

const { t } = useI18n();

const resolvedText = computed(() => {
  if (text !== undefined) {
    return text || undefined;
  }

  return title ? undefined : t("common.empty");
});
</script>
