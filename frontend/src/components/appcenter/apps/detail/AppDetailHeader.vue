<template>
  <div class="d-flex align-center justify-space-between mb-4 flex-wrap ga-2">
    <div class="d-flex align-center min-w-0 flex-grow-1">
      <back-button
        class="mr-2 flex-shrink-0"
        :to="ROUTES.APPS"
      />

      <v-skeleton-loader
        v-if="isInitialLoading && !app.name"
        width="40"
        height="40"
        class="mr-3 rounded-lg flex-shrink-0"
      />
      <div
        v-else
        class="mr-3 flex-shrink-0"
      >
        <v-img
          :class="{ 'store-icon': showPlaceholderBorder }"
          :src="app.img"
          alt=""
          width="40"
          height="40"
          aspect-ratio="1/1"
          cover
          rounded="lg"
          @load="hasImageError = false"
          @error="hasImageError = true"
        />
      </div>

      <div class="min-w-0 flex-grow-1">
        <v-skeleton-loader
          v-if="isInitialLoading && !app.name"
          type="heading"
          width="220"
        />
        <div
          v-else
          class="d-flex align-baseline flex-wrap ga-x-2 ga-y-1"
        >
          <h1 class="text-h5 text-sm-h4 font-weight-bold ma-0 text-break mr-2">
            {{ app.name }}
          </h1>
          <span
            v-if="resolvedEKey"
            class="text-medium-emphasis text-no-wrap font-weight-bold"
            :title="resolvedEKey"
          >
            {{ resolvedEKey }}
          </span>
        </div>
      </div>
    </div>

    <div class="d-flex align-center ga-2 flex-wrap">
      <v-chip
        v-if="app.isInternal"
        color="internal"
        size="default"
        class="font-weight-medium"
      >
        {{ t("views.detail.appTab.info.isInternal") }}
      </v-chip>

      <base-dropdown-menu v-if="isAdmin && app.visibility">
        <template #activator="{ props: menuProps }">
          <v-chip
            v-bind="menuProps"
            class="font-weight-medium cursor-pointer"
            :color="visibilityColor"
            size="default"
            :prepend-icon="iconVisibility"
            :append-icon="mdiChevronDown"
          >
            <span class="text-truncate">{{ visibilityTitle }}</span>
          </v-chip>
        </template>

        <v-list-item
          v-for="opt in visibilityOptions"
          :key="opt.value"
          :value="opt.value"
          :active="app.visibility === opt.value"
          :prepend-icon="getVisibilityIcon(opt.value)"
          @click="emit('changeVisibility', opt.value)"
        >
          <v-list-item-title class="font-weight-medium">
            {{ opt.title }}
          </v-list-item-title>
        </v-list-item>
      </base-dropdown-menu>

      <v-chip
        v-else-if="isPrivileged && app.visibility"
        class="font-weight-medium"
        :color="visibilityColor"
        size="default"
        :prepend-icon="iconVisibility"
      >
        <span class="text-truncate">{{ visibilityTitle }}</span>
      </v-chip>

      <v-btn-toggle
        v-if="isPrivileged"
        v-model="selectedView"
        mandatory
      >
        <v-btn
          icon
          :value="DetailViewMode.CONTROL"
          size="large"
          density="default"
          :title="t('views.detail.controlView')"
          :aria-label="t('views.detail.controlView')"
        >
          <v-icon
            :icon="mdiShield"
            size="18"
          />
        </v-btn>

        <v-btn
          icon
          :value="DetailViewMode.PUBLIC"
          size="large"
          density="default"
          :title="t('views.detail.publicView')"
          :aria-label="t('views.detail.publicView')"
        >
          <v-icon
            :icon="mdiAccountGroup"
            size="18"
          />
        </v-btn>
      </v-btn-toggle>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { Visibility } from "@/api/generated/appdash-backend/models/Visibility";

import { mdiAccountGroup, mdiChevronDown, mdiShield } from "@mdi/js";
import { computed, ref, watch } from "vue";
import { useI18n } from "vue-i18n";

import BackButton from "@/components/appcenter/common/element/BackBtn.vue";
import BaseDropdownMenu from "@/components/appcenter/common/element/BaseDropdownMenu.vue";
import { useEnum } from "@/composables/useEnum";
import { DetailViewMode, EnumName, ROUTES, THEME_COLORS } from "@/constants";
import { getVisibilityConfig } from "@/util/appHelpers";
import { formatEKey } from "@/util/formatter";

defineOptions({
  name: "AppDetailHeader",
});

const props = defineProps<{
  app: AppDetailDTO;
  isInitialLoading: boolean;
  isAdmin: boolean;
  isPrivileged: boolean;
}>();

const emit = defineEmits<{
  changeVisibility: [visibility: Visibility];
}>();

const selectedView = defineModel<DetailViewMode>("selectedView", {
  required: true,
});

const hasImageError = ref(false);

watch(
  () => props.app.img,
  () => {
    hasImageError.value = false;
  }
);

const showPlaceholderBorder = computed(
  () => !props.app.img || hasImageError.value
);

const { t } = useI18n();
const { getOptions, getTitle } = useEnum();

const resolvedEKey = computed(() => formatEKey(props.app.id) || "");
const visibilityOptions = computed(() => getOptions(EnumName.VISIBILITY));
const visibilityTitle = computed(() =>
  getTitle(EnumName.VISIBILITY, props.app.visibility)
);
const visibilityColor = computed(() =>
  props.app.visibility
    ? getVisibilityConfig(props.app.visibility).color
    : THEME_COLORS.SECONDARY
);

function getVisibilityIcon(visibility?: Visibility): string {
  return getVisibilityConfig(visibility).icon;
}

const iconVisibility = computed(() => getVisibilityIcon(props.app.visibility));
</script>

<style scoped>
.store-icon {
  border: 2px dashed rgba(var(--v-theme-on-surface), 0.3);
}
</style>
