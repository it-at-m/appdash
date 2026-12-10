<template>
  <v-card
    class="widget-card-container d-flex flex-column"
    :class="{ 'fill-height': defaultHeight }"
    :min-height="defaultHeight ? 340 : undefined"
    :max-height="defaultHeight ? 340 : undefined"
  >
    <v-card-item class="py-2 px-3">
      <template
        v-if="icon"
        #prepend
      >
        <v-icon
          :icon="icon"
          size="small"
          class="mr-2 text-medium-emphasis"
        />
      </template>

      <v-card-title class="font-weight-bold text-truncate d-block">
        {{ title }}
      </v-card-title>

      <template
        v-if="slots.append"
        #append
      >
        <slot name="append" />
      </template>
    </v-card-item>

    <v-divider />

    <v-card-text
      class="d-flex flex-column pa-3 overflow-auto"
      :class="defaultHeight ? 'flex-1-1-0' : 'flex-grow-1'"
    >
      <slot />
    </v-card-text>
  </v-card>
</template>

<script setup lang="ts">
const {
  title,
  icon = undefined,
  defaultHeight = true,
} = defineProps<{
  title: string;
  icon?: string;
  defaultHeight?: boolean;
}>();

const slots = defineSlots<{
  default?: () => unknown;
  append?: () => unknown;
}>();
</script>

<style scoped>
.widget-card-container {
  container-type: inline-size;
  container-name: widget-card;
}
</style>
