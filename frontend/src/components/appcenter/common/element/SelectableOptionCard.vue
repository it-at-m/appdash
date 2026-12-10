<template>
  <v-card
    link
    class="option-card pa-3 fill-height"
    :class="{
      'option-card--gradient-active': selected && isGradient,
      'option-card--active': selected && !isGradient,
    }"
    :theme="selected && isGradient ? 'dark' : undefined"
    @click="emit('select')"
  >
    <div class="d-flex align-center fill-height">
      <v-avatar
        :color="selected ? (isGradient ? 'white' : 'primary') : undefined"
        variant="tonal"
        size="40"
        class="mr-3 flex-shrink-0"
      >
        <v-icon :icon="icon" />
      </v-avatar>

      <div class="flex-grow-1 overflow-hidden">
        <div
          class="font-weight-bold mb-1"
          :class="{ 'text-white': selected && isGradient }"
        >
          {{ title }}
        </div>
        <div
          class="text-body-small"
          :class="
            selected && isGradient
              ? 'text-white opacity-80'
              : 'text-medium-emphasis'
          "
        >
          {{ description }}
        </div>
      </div>

      <div class="flex-shrink-0 ml-1">
        <v-icon
          :icon="mdiCheckCircle"
          :color="isGradient ? 'white' : 'primary'"
          :style="{ visibility: selected ? 'visible' : 'hidden' }"
          aria-hidden="true"
        />
      </div>
    </div>
  </v-card>
</template>

<script lang="ts">
export const OptionCardVariant = {
  DEFAULT: "default",
  GRADIENT: "gradient",
} as const;

export type OptionCardVariant =
  (typeof OptionCardVariant)[keyof typeof OptionCardVariant];
</script>

<script setup lang="ts">
import { mdiCheckCircle } from "@mdi/js";
import { computed } from "vue";

const {
  title,
  description,
  icon,
  selected,
  variant = OptionCardVariant.DEFAULT,
} = defineProps<{
  title: string;
  description: string;
  icon: string;
  selected: boolean;
  variant?: OptionCardVariant;
}>();

const emit = defineEmits<{
  select: [];
}>();

const isGradient = computed(() => variant === OptionCardVariant.GRADIENT);
</script>

<style scoped>
.option-card {
  border-radius: 12px;
  border: 2px solid rgba(var(--v-theme-on-surface), 0.16);
  transition:
    border-color 0.2s ease,
    background-color 0.2s ease;
}

.option-card:hover {
  border-color: rgba(var(--v-theme-on-surface), 0.38);
}

.option-card--active {
  border-color: rgb(var(--v-theme-primary)) !important;
  background-color: rgba(var(--v-theme-primary), 0.08);
}

.option-card--gradient-active {
  border: 2px solid transparent;
  background-image:
    linear-gradient(
      rgba(var(--v-theme-primary), 0.08),
      rgba(var(--v-theme-primary), 0.08)
    ),
    linear-gradient(
      135deg,
      rgb(var(--v-theme-submarineBlue)) 0%,
      rgb(var(--v-theme-sunsetOrange)) 100%
    );
  background-origin: padding-box, border-box;
  background-clip: padding-box, border-box;
  color-scheme: dark;
}
</style>
