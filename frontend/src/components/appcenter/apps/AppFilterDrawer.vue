<template>
  <v-navigation-drawer
    v-model="filterStore.isDrawerOpen"
    location="right"
    :temporary="!mdAndUp"
    width="320"
    color="surface"
    floating
  >
    <div class="d-flex flex-column fill-height">
      <div class="d-flex align-center justify-space-between pa-3">
        <div class="d-flex align-center ga-2">
          <v-icon
            :icon="mdiFilterVariant"
            size="small"
          />
          <span class="text-subtitle-2 font-weight-bold">
            {{ t("views.apps.filter.title") }}
          </span>
        </div>

        <div class="d-flex align-center ga-2">
          <v-btn
            icon
            :title="t('views.apps.filter.reset')"
            :aria-label="t('views.apps.filter.reset')"
            :disabled="!filterStore.hasActiveFilters"
            @click="filterStore.resetFilters"
          >
            <v-icon :icon="mdiRestore" />
          </v-btn>

          <v-btn
            icon
            :title="t('common.actions.close')"
            :aria-label="t('common.actions.close')"
            @click="filterStore.isDrawerOpen = false"
          >
            <v-icon :icon="mdiClose" />
          </v-btn>
        </div>
      </div>

      <div class="pa-4 flex-grow-1 overflow-y-auto">
        <div class="text-caption font-weight-medium text-medium-emphasis mb-2">
          {{ t("views.apps.filter.availability") }}
        </div>

        <v-btn-toggle
          v-model="filterStore.isInternal"
          mandatory
          divided
          density="comfortable"
          class="d-flex mb-4"
        >
          <v-btn
            :value="null"
            class="flex-grow-1 mx-1 text-none"
            :title="t('views.apps.filter.types.all')"
          >
            {{ t("views.apps.filter.types.all") }}
          </v-btn>
          <v-btn
            :value="true"
            class="flex-grow-1 mx-1 text-none"
            :title="t('views.apps.filter.types.internal')"
          >
            {{ t("views.apps.filter.types.internal") }}
          </v-btn>
          <v-btn
            :value="false"
            class="flex-grow-1 mx-1 text-none"
            :title="t('views.apps.filter.types.external')"
          >
            {{ t("views.apps.filter.types.external") }}
          </v-btn>
        </v-btn-toggle>

        <v-divider class="my-3" />
      </div>
    </div>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import { mdiClose, mdiFilterVariant, mdiRestore } from "@mdi/js";
import { useI18n } from "vue-i18n";
import { useDisplay } from "vuetify";

import { useFilterStore } from "@/stores/filter";

const { t } = useI18n();
const { mdAndUp } = useDisplay();
const filterStore = useFilterStore();
</script>
