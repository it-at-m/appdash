<template>
  <div class="flex-shrink-0 mb-2">
    <v-btn-toggle
      v-model="model"
      mandatory
      divided
      class="w-100"
    >
      <v-btn
        v-for="tab in tabs"
        :key="tab.label"
        :value="tab.label"
        class="flex-grow-1 text-none mx-1"
      >
        <v-icon
          v-if="tab.icon"
          :icon="tab.icon"
          class="mr-2"
        />
        <span class="text-caption">{{ tab.label }}</span>
        <v-chip
          v-if="tab.count !== undefined"
          variant="tonal"
          color="primary"
          rounded="lg"
          class="ml-2 font-weight-bold"
        >
          {{ tab.count }}
        </v-chip>
      </v-btn>
    </v-btn-toggle>
  </div>
</template>

<script setup lang="ts">
export interface TabItem<K extends string = string> {
  label: string;
  icon?: string;
  count?: number;
  emptyIcon?: string;
  emptyText?: string;
  keyLabel?: string;
  valueLabel?: string;
  propKey?: K;
  inputType?: "textarea" | "url";
}

export type TabList<K extends string = string> = [TabItem<K>, ...TabItem<K>[]];

defineProps<{
  tabs: TabItem[];
}>();

const model = defineModel<string>({ required: true });
</script>
