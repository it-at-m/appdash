<template>
  <div class="d-flex flex-column ga-4 user-select-none">
    <template
      v-for="(group, index) in filterGroups"
      :key="group.field"
    >
      <v-divider v-if="index > 0" />

      <div>
        <div class="mb-2">
          {{ group.label }}
        </div>
        <v-chip-group
          :model-value="group.selected"
          multiple
          column
          @update:model-value="
            (vals) => onFilterSelectionChange(group.field, vals)
          "
        >
          <v-chip
            v-for="opt in group.options"
            :key="opt.value"
            :variant="group.selectedSet.has(opt.value) ? 'flat' : 'tonal'"
            :color="group.selectedSet.has(opt.value) ? 'primary' : undefined"
            :class="{
              'text-medium-emphasis': !group.selectedSet.has(opt.value),
            }"
            class="font-weight-medium"
            :value="opt.value"
          >
            {{ opt.title }}
          </v-chip>
        </v-chip-group>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { FilterField } from "@/api/generated/appdash-backend/models/FilterField";
import type { EnumOption } from "@/composables/useEnum";

import { computed } from "vue";

import { useEnum } from "@/composables/useEnum";
import { useFilterStore } from "@/stores/filter";
import { SIMPLE_FILTER_ORDER, useFilterSchema } from "@/util/filterSchema";

interface FilterGroup {
  field: FilterField;
  label: string;
  options: EnumOption[];
  selected: string[];
  selectedSet: Set<string>;
}

const { getOptions, getBooleanOptions } = useEnum();
const { fieldMap } = useFilterSchema();
const filterStore = useFilterStore();

const booleanOptions = computed<EnumOption[]>(() => getBooleanOptions());

const filterGroups = computed<FilterGroup[]>(() =>
  SIMPLE_FILTER_ORDER.flatMap((key) => {
    const def = fieldMap.value.get(key);
    if (!def) return [];

    const selected = filterStore.getSectionValues(key);

    return [
      {
        field: key,
        label: def.label,
        options:
          def.type === "enum" ? getOptions(def.enumName) : booleanOptions.value,
        selected,
        selectedSet: new Set(selected),
      },
    ];
  })
);

function onFilterSelectionChange(field: FilterField, vals: unknown) {
  const normalized = Array.isArray(vals)
    ? vals.filter((v): v is string => typeof v === "string")
    : [];
  filterStore.setSectionRules(field, normalized);
}
</script>
