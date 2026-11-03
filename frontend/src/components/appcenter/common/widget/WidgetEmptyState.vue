<template>
  <v-empty-state
    :icon="icon"
    :title="title"
    :text="text || t('common.empty')"
    size="50"
    min-height="0"
    class="flex-grow-1 pa-2"
  >
    <template
      v-if="$slots.default"
      #actions
    >
      <slot />
    </template>
  </v-empty-state>
</template>

<script setup lang="ts">
import { useI18n } from "vue-i18n";

interface Props {
  icon?: string;
  title?: string;
  text?: string;
}

withDefaults(defineProps<Props>(), {
  icon: undefined,
  title: undefined,
  text: "",
});

const { t } = useI18n();
</script>
