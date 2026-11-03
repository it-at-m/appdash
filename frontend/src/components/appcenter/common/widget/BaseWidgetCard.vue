<template>
  <v-card
    class="fill-height d-flex flex-column"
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

      <v-card-title class="text-subtitle-2 font-weight-bold">
        {{ title }}
      </v-card-title>

      <template
        v-if="$slots.append"
        #append
      >
        <slot name="append" />
      </template>
    </v-card-item>

    <v-divider />

    <v-card-text class="flex-grow-1 pa-3 overflow-auto fill-height">
      <slot />
    </v-card-text>
  </v-card>
</template>

<script setup lang="ts">
interface Props {
  title: string;
  icon?: string;
  defaultHeight?: boolean;
}

withDefaults(defineProps<Props>(), {
  icon: undefined,
  defaultHeight: true,
});
</script>
