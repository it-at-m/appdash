<template>
  <v-menu
    :location="location"
    :offset="offset"
    :transition="transition"
    :close-on-content-click="closeOnContentClick"
  >
    <template #activator="{ props: menuProps }">
      <slot
        name="activator"
        :props="menuProps"
      />
    </template>

    <v-list
      :density="density"
      :rounded="rounded"
      :elevation="elevation"
      :min-width="minWidth"
      class="py-1"
    >
      <slot />
    </v-list>
  </v-menu>
</template>

<script setup lang="ts">
import type { Anchor } from "vuetify";

interface Props {
  location?: Anchor;
  offset?: number | string;
  transition?: string;
  closeOnContentClick?: boolean;
  density?: "default" | "comfortable" | "compact";
  rounded?: string | boolean | number;
  elevation?: string | number;
  minWidth?: string | number;
}

withDefaults(defineProps<Props>(), {
  location: "bottom end",
  offset: 8,
  transition: "slide-y-transition",
  closeOnContentClick: true,
  density: "compact",
  rounded: "xl",
  elevation: 3,
  minWidth: 140,
});
</script>
