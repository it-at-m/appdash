<template>
  <v-container
    fluid
    class="pa-4 position-relative"
  >
    <v-progress-linear :active="appStore.isLoading" />

    <div class="d-flex align-center justify-space-between mb-4">
      <div class="d-flex align-center ga-3">
        <h1 class="text-h4 font-weight-bold ma-0">
          {{ t("views.apps.header") }}
        </h1>
        <v-chip
          v-if="!appStore.isLoading && appStore.apps.length > 0"
          size="small"
          variant="tonal"
          color="primary"
          class="font-weight-bold"
        >
          {{ filteredApps.length }}
        </v-chip>
      </div>

      <div class="d-flex align-center ga-2">
        <v-btn
          variant="elevated"
          icon
          density="comfortable"
          to="/create"
          :title="t('views.apps.create')"
          :aria-label="t('views.apps.create')"
        >
          <v-icon :icon="mdiPlus" />
        </v-btn>
      </div>
    </div>

    <div
      v-if="appStore.isLoading && appStore.apps.length === 0"
      class="d-flex justify-center align-center py-12"
    >
      <v-progress-circular
        size="48"
        width="4"
        color="primary"
        indeterminate
      />
    </div>

    <v-empty-state
      v-else-if="filteredApps.length === 0"
      :icon="mdiMagnify"
      :title="
        filterStore.searchQuery
          ? t('views.apps.empty.noResults', { query: filterStore.searchQuery })
          : t('views.apps.empty.title')
      "
    >
      <template
        v-if="filterStore.hasActiveFilters"
        #actions
      >
        <v-btn
          :prepend-icon="mdiRestore"
          color="primary"
          density="comfortable"
          size="large"
          variant="elevated"
          :title="t('views.apps.empty.resetFilter')"
          :aria-label="t('views.apps.empty.resetFilter')"
          @click="filterStore.resetFilters"
        >
          {{ t("views.apps.empty.resetFilter") }}
        </v-btn>
      </template>
    </v-empty-state>

    <list-small
      v-else
      :apps="filteredApps"
    />

    <app-filter-drawer />
  </v-container>
</template>

<script setup lang="ts">
import { mdiMagnify, mdiPlus, mdiRestore } from "@mdi/js";
import { computed, onMounted, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute } from "vue-router";

import AppFilterDrawer from "@/components/appcenter/apps/AppFilterDrawer.vue";
import ListSmall from "@/components/appcenter/common/ListSmall.vue";
import { logger } from "@/plugins/logger";
import { useAppStore } from "@/stores/app";
import { useFilterStore } from "@/stores/filter";
import { Role } from "@/types/Role";

definePage({
  meta: {
    hasAnyRole: [Role.ADMIN, Role.BETRIEB, Role.USER],
  },
});

const { t } = useI18n();
const log = logger.withTag("AppList");
const route = useRoute();

const appStore = useAppStore();
const filterStore = useFilterStore();

const filteredApps = computed(() => {
  return filterStore.filterAndSortApps(appStore.apps);
});

watch(
  () => route.query.q,
  (query) => {
    if (typeof query === "string") {
      filterStore.setSearchQuery(query);
    }
  },
  { immediate: true }
);

onMounted(async () => {
  if (appStore.apps.length === 0) {
    try {
      await appStore.getAllApps();
    } catch (err) {
      log.error("Failed to load apps on mount:", err);
    }
  }
});
</script>
