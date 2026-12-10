<template>
  <v-app-bar
    color="surface"
    flat
    rounded="none"
    density="comfortable"
    border="b"
    class="user-select-none"
  >
    <div class="d-flex align-center ml-3">
      <v-app-bar-nav-icon
        v-if="!isDesktop"
        class="mr-1"
        :title="t('common.actions.showNavigation')"
        :aria-label="t('common.actions.showNavigation')"
        @click="emit('toggleNavigation')"
      />

      <router-link
        :to="ROUTES.HOME"
        class="text-decoration-none text-high-emphasis d-flex align-center"
      >
        <img
          src="@/assets/logo.min.svg"
          alt=""
          height="32"
          width="32"
          class="ma-2"
        />
        <v-toolbar-title class="font-weight-bold text-no-wrap">
          <span>{{ t("app.name.part1") }}</span>
          <span class="gradient">{{ t("app.name.part2") }}</span>
        </v-toolbar-title>
      </router-link>
    </div>

    <v-spacer />

    <div class="px-4 d-none d-md-block">
      <v-text-field
        :model-value="filterStore.q"
        rounded="pill"
        bg-color="surface"
        hide-details
        width="320"
        :placeholder="t('common.actions.search')"
        :aria-label="t('common.actions.search')"
        clearable
        :prepend-inner-icon="mdiMagnify"
        @update:model-value="(val) => onSearchInput(val ?? '')"
      />
    </div>

    <v-badge
      :model-value="filterStore.activeFilterCount > 0"
      :content="filterStore.activeFilterCount"
      transition="fade-transition"
      color="primary"
      offset-x="4"
      offset-y="4"
    >
      <v-btn
        icon
        density="comfortable"
        :title="
          filterStore.isDrawerOpen
            ? t('common.actions.filterClose')
            : t('common.actions.filterOpen')
        "
        :aria-label="
          filterStore.isDrawerOpen
            ? t('common.actions.filterClose')
            : t('common.actions.filterOpen')
        "
        @click="handleFilterToggle"
      >
        <v-icon :icon="mdiFilterVariant" />
      </v-btn>
    </v-badge>

    <v-spacer class="d-none d-md-block" />

    <div class="d-flex align-center mr-3">
      <app-switcher
        v-if="APPSWITCHER_URL"
        :base-url="APPSWITCHER_URL"
        :tags="['global']"
      >
        <template #activator="{ props: activatorProps }">
          <v-btn
            v-bind="activatorProps"
            density="comfortable"
            :icon="mdiApps"
            :title="t('common.actions.openAppSwitcher')"
            :aria-label="t('common.actions.openAppSwitcher')"
            class="mr-1"
          />
        </template>
      </app-switcher>

      <theme-toggle-btn class="mr-2" />

      <v-menu v-if="userInfoStore.userInfo !== null">
        <template #activator="{ props: menuProps }">
          <v-btn
            icon
            size="large"
            v-bind="menuProps"
            :title="t('common.actions.showUser')"
            :aria-label="t('common.actions.showUser')"
            rounded="xl"
          >
            <ad2-image-avatar
              :username="userInfoStore.userInfo.preferred_username"
            />
          </v-btn>
        </template>

        <user-info />
      </v-menu>
    </div>

    <v-progress-linear
      :active="isTopLoading"
      location="bottom"
      height="3"
    />
  </v-app-bar>
</template>

<script setup lang="ts">
import { mdiApps, mdiFilterVariant, mdiMagnify } from "@mdi/js";
import { AppSwitcher } from "@muenchen/appswitcher-vue";
import { useDebounceFn } from "@vueuse/core";
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute, useRouter } from "vue-router";

import Ad2ImageAvatar from "@/components/common/Ad2ImageAvatar.vue";
import ThemeToggleBtn from "@/components/common/ThemeToggleBtn.vue";
import UserInfo from "@/components/common/UserInfo.vue";
import { APPSWITCHER_URL, ROUTES } from "@/constants";
import { useAppStore } from "@/stores/app";
import { useFilterStore } from "@/stores/filter";
import { useProcessStore } from "@/stores/process";
import { useUserInfoStore } from "@/stores/userinfo";

defineProps<{
  isDesktop: boolean;
}>();

const emit = defineEmits<{
  toggleNavigation: [];
}>();

const { t } = useI18n();
const router = useRouter();
const route = useRoute();
const userInfoStore = useUserInfoStore();
const filterStore = useFilterStore();
const appStore = useAppStore();
const processStore = useProcessStore();

const isTopLoading = computed(
  () => appStore.isLoading || processStore.isLoading
);

const navigateToSearch = useDebounceFn((value: string) => {
  if (route.path !== ROUTES.APPS && value.trim().length > 0) {
    void router.push(ROUTES.APPS);
  }
}, 300);

function onSearchInput(value = "") {
  filterStore.q = value;

  if (route.path !== ROUTES.APPS && value.trim().length > 0) {
    void navigateToSearch(value);
  }
}

function handleFilterToggle() {
  if (route.path !== ROUTES.APPS) {
    void router.push(ROUTES.APPS);
    filterStore.isDrawerOpen = true;
  } else {
    filterStore.isDrawerOpen = !filterStore.isDrawerOpen;
  }
}
</script>

<style scoped>
.gradient {
  background: linear-gradient(
    135deg,
    rgb(var(--v-theme-submarineBlue)) 0%,
    rgb(var(--v-theme-sunsetOrange)) 100%
  );
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  color: transparent;
  display: inline-block;
  letter-spacing: -0.02em;
}
</style>
