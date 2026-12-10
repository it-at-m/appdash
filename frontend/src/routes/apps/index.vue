<template>
  <v-container class="pa-4">
    <div class="d-flex flex-wrap align-center justify-space-between ga-3 mb-4">
      <div class="d-flex align-center ga-3">
        <h1 class="font-weight-bold ma-0">
          {{ t("views.apps.title") }}
        </h1>
        <v-chip
          v-if="hasLoadedOnce && appStore.totalElements > 0"
          variant="tonal"
          color="primary"
          rounded="lg"
          class="font-weight-bold"
        >
          {{ appStore.totalElements }}
        </v-chip>
      </div>

      <div class="d-flex align-center flex-wrap ga-2">
        <v-select
          v-model="filterStore.sort"
          :items="sortOptions"
          :prepend-inner-icon="mdiSort"
          class="sort-select"
          :title="t('views.apps.sort.title')"
        />

        <v-btn
          v-if="isAdmin"
          :icon="mdiPlus"
          variant="elevated"
          density="comfortable"
          :to="ROUTES.CREATE"
          :title="t('views.apps.create')"
          :aria-label="t('views.apps.create')"
        />
      </div>
    </div>

    <v-empty-state
      v-if="hasLoadedOnce && appStore.totalElements === 0"
      :icon="mdiMagnify"
      :title="
        filterStore.q
          ? t('views.apps.empty.noResults', { query: filterStore.q })
          : t('views.apps.empty.title')
      "
    >
      <template
        v-if="filterStore.hasActiveFilters"
        #actions
      >
        <v-btn
          :prepend-icon="mdiRestore"
          density="comfortable"
          size="large"
          variant="elevated"
          @click="filterStore.resetFilters"
        >
          {{ t("common.actions.filterReset") }}
        </v-btn>
      </template>
    </v-empty-state>

    <list-small
      v-else-if="hasLoadedOnce"
      :key="scrollKey"
      :apps="appStore.apps"
      infinite
      :has-more="appStore.hasMore"
      @load="handleLoadMore"
    />

    <app-filter-drawer />
  </v-container>
</template>

<script setup lang="ts">
import type { InfiniteScrollStatus } from "@/composables/useApiAction";

import { mdiMagnify, mdiPlus, mdiRestore, mdiSort } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute } from "vue-router";

import AppFilterDrawer from "@/components/appcenter/apps/AppFilterDrawer.vue";
import ListSmall from "@/components/appcenter/common/ListSmall.vue";
import { useEnum } from "@/composables/useEnum";
import { usePermissions } from "@/composables/usePermissions";
import { EnumName, ROUTES } from "@/constants";
import { useAppStore } from "@/stores/app";
import { useFilterStore } from "@/stores/filter";
import { Role } from "@/types/Role";

definePage({
  meta: {
    titleKey: "views.apps.title",
    hasAnyRole: [Role.ADMIN, Role.BETRIEB, Role.USER],
  },
});

const { t } = useI18n();
const { getOptions } = useEnum();
const route = useRoute();
const appStore = useAppStore();
const filterStore = useFilterStore();
const { isAdmin } = usePermissions();

const hasLoadedOnce = ref(false);
const scrollKey = ref(0);

const sortOptions = computed(() =>
  getOptions(EnumName.APP_SORT, { sort: false })
);

let fetchSequence = 0;
watch(
  () => route.query,
  async () => {
    if (appStore.canReuseCachedList) {
      hasLoadedOnce.value = true;
      return;
    }

    const currentSequence = ++fetchSequence;
    await appStore.fetchApps({ reset: true });

    if (currentSequence === fetchSequence) {
      hasLoadedOnce.value = true;
      scrollKey.value += 1;
    }
  },
  { immediate: true }
);

async function handleLoadMore({
  done,
}: {
  done: (status: InfiniteScrollStatus) => void;
}) {
  const status = await appStore.fetchApps();
  done(status);
}
</script>
