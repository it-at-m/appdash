<template>
  <not-found-state />
</template>

<script setup lang="ts">
import NotFoundState from "@/components/common/NotFoundState.vue";

definePage({
  meta: {
    titleKey: "views.catchall.header",
  },
});

defineOptions({
  name: "404",
});
</script>
