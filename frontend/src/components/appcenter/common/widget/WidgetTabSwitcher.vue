<template>
  <div class="flex-shrink-0 mb-2">
    <v-btn-toggle
      v-model="model"
      mandatory
      class="w-100"
    >
      <v-btn
        v-for="tab in tabs"
        :key="tab.value"
        :value="tab.value"
        :prepend-icon="tab.icon"
        class="flex-1-1-0 mx-1"
      >
        <span class="text-truncate">
          {{ tab.label }}
        </span>
        <v-chip
          v-if="tab.count !== undefined"
          variant="tonal"
          color="primary"
          rounded="lg"
          class="ml-2 font-weight-bold flex-shrink-0"
        >
          {{ tab.count }}
        </v-chip>
      </v-btn>
    </v-btn-toggle>
  </div>
</template>

<script setup lang="ts" generic="T extends string = string">
export interface TabOption<K extends string = string> {
  value: K;
  label: string;
  icon?: string;
  count?: number;
}

defineProps<{
  tabs: readonly TabOption<T>[];
}>();

const model = defineModel<T>({ required: true });
</script>
