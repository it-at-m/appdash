<template>
  <v-container
    fluid
    class="pa-4"
  >
    <div class="d-flex align-center justify-space-between mb-4">
      <div class="d-flex align-center">
        <back-button
          class="mr-2"
          :to="ROUTES.APPS"
        />
        <h1 class="text-h4 font-weight-bold ma-0">
          {{ t("views.create.header") }}
        </h1>
      </div>
    </div>

    <base-widget-card
      :title="t('views.create.sectionTypeTitle')"
      :icon="mdiLayersOutline"
      :default-height="false"
      class="mb-4"
    >
      <v-row density="comfortable">
        <v-col>
          <v-card
            link
            class="option-card pa-3 fill-height"
            :class="{ 'option-card--active': selectedType === 'APP' }"
            @click="selectedType = 'APP'"
          >
            <div class="d-flex align-center fill-height">
              <v-avatar
                color="primary"
                variant="tonal"
                size="40"
                class="mr-3 flex-shrink-0"
              >
                <v-icon
                  :icon="mdiCellphone"
                  size="22"
                />
              </v-avatar>
              <div class="flex-grow-1 min-width-0">
                <div class="text-subtitle-2 font-weight-bold mb-1">
                  {{ t("views.create.typeAppTitle") }}
                </div>
                <div class="text-caption text-medium-emphasis">
                  {{ t("views.create.typeAppDesc") }}
                </div>
              </div>
              <div class="flex-shrink-0 ml-1">
                <v-icon
                  :icon="mdiCheckCircle"
                  color="primary"
                  size="22"
                  :style="{
                    visibility: selectedType === 'APP' ? 'visible' : 'hidden',
                  }"
                  aria-hidden="true"
                />
              </div>
            </div>
          </v-card>
        </v-col>

        <v-col>
          <v-card
            link
            class="option-card pa-3 fill-height"
            :class="{ 'option-card--active': selectedType === 'COSU' }"
            @click="selectedType = 'COSU'"
          >
            <div class="d-flex align-center fill-height">
              <v-avatar
                color="primary"
                variant="tonal"
                size="40"
                class="mr-3 flex-shrink-0"
              >
                <v-icon
                  :icon="mdiTabletDashboard"
                  size="22"
                />
              </v-avatar>
              <div class="flex-grow-1 min-width-0">
                <div class="text-subtitle-2 font-weight-bold mb-1">
                  {{ t("views.create.typeCosuTitle") }}
                </div>
                <div class="text-caption text-medium-emphasis">
                  {{ t("views.create.typeCosuDesc") }}
                </div>
              </div>
              <div class="flex-shrink-0 ml-1">
                <v-icon
                  :icon="mdiCheckCircle"
                  color="primary"
                  size="22"
                  :style="{
                    visibility: selectedType === 'COSU' ? 'visible' : 'hidden',
                  }"
                  aria-hidden="true"
                />
              </div>
            </div>
          </v-card>
        </v-col>
      </v-row>
    </base-widget-card>

    <app-create-tab v-if="selectedType === 'APP'" />
    <cosu-create-tab v-else />
  </v-container>
</template>

<script setup lang="ts">
import {
  mdiCellphone,
  mdiCheckCircle,
  mdiLayersOutline,
  mdiTabletDashboard,
} from "@mdi/js";
import { ref } from "vue";
import { useI18n } from "vue-i18n";

import BackButton from "@/components/appcenter/common/element/BackBtn.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import AppCreateTab from "@/components/appcenter/create/AppCreateTab.vue";
import CosuCreateTab from "@/components/appcenter/create/CosuCreateTab.vue";
import { ROUTES } from "@/constants";
import { Role } from "@/types/Role";

definePage({
  meta: {
    hasAnyRole: [Role.ADMIN, Role.BETRIEB],
  },
});

const { t } = useI18n();
const selectedType = ref<"APP" | "COSU">("APP");
</script>

<style scoped>
.option-card {
  position: relative;
  cursor: pointer;
  border-radius: 12px;
  border: 2px solid rgba(var(--v-theme-on-surface), 0.16);
  background-color: transparent;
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
</style>
