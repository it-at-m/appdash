<template>
  <base-widget-card
    :title="t('views.detail.processTab.links.title')"
    :icon="mdiLinkVariant"
  >
    <div class="pa-2 fill-height d-flex flex-column justify-center">
      <v-row
        density="compact"
        class="ma-0"
      >
        <v-col
          v-for="item in fixedLinks"
          :key="item.id"
          class="pa-1"
        >
          <v-list-item
            :href="item.url || undefined"
            :target="item.url ? '_blank' : undefined"
            :rel="item.url ? 'noopener noreferrer' : undefined"
            :disabled="!item.url"
            variant="tonal"
            lines="two"
            class="border h-100 px-3 py-1"
          >
            <template #prepend>
              <v-icon
                v-if="item.icon"
                :icon="item.icon"
                size="20"
                class="flex-shrink-0"
                :color="item.url ? 'primary' : 'medium-emphasis'"
              />
            </template>

            <v-list-item-title
              class="text-caption font-weight-bold text-truncate d-block"
            >
              {{ item.title }}
            </v-list-item-title>

            <v-list-item-subtitle class="text-caption text-truncate d-block">
              {{ item.subtitle || t("common.notAvailable") }}
            </v-list-item-subtitle>

            <template
              v-if="item.url"
              #append
            >
              <v-icon
                size="16"
                :icon="mdiOpenInNew"
                class="text-medium-emphasis"
              />
            </template>
          </v-list-item>
        </v-col>
      </v-row>
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessType } from "@/routes/apps/detail.vue";

import {
  mdiApple,
  mdiCogs,
  mdiEarth,
  mdiGooglePlay,
  mdiJira,
  mdiLinkVariant,
  mdiOpenInNew,
  mdiSecurity,
} from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import { URL } from "@/constants";
import { useAppStore } from "@/stores/app";

const props = defineProps<{
  process: AppProcessType;
  app?: AppDetailDTO;
}>();

const { t } = useI18n();
const appStore = useAppStore();

const currentApp = computed(() => props.app ?? appStore.currentApp);

const isInternal = computed(() => Boolean(currentApp.value?.isInternal));

const playStoreUrl = computed(() => {
  if (isInternal.value || !currentApp.value?.bundleId) return null;
  return `https://play.google.com/store/apps/details?id=${currentApp.value.bundleId}`;
});

const appStoreUrl = computed(() => {
  if (isInternal.value || !currentApp.value?.appstoreId) return null;
  return `https://apps.apple.com/app/id${currentApp.value.appstoreId}`;
});

const mdmField = computed(() => {
  return (
    props.process.mdm?.trim() ||
    currentApp.value?.appProcesses?.find((p) => p.mdm?.trim())?.mdm?.trim() ||
    ""
  );
});

const mdmUrl = computed(() => {
  if (!mdmField.value) return null;
  if (mdmField.value.startsWith("http")) return mdmField.value;
  return `${URL.MDM}${mdmField.value}`;
});

const jiraKey = computed(() => currentApp.value?.epicKey?.trim() || "");

const jiraUrl = computed(() => {
  if (!jiraKey.value) return null;
  if (jiraKey.value.startsWith("http")) return jiraKey.value;
  return `${URL.JIRA}${jiraKey.value}`;
});

interface LinkItem {
  id: string;
  title: string;
  subtitle: string;
  url: string | null;
  icon?: string;
}

const fixedLinks = computed<LinkItem[]>(() => [
  {
    id: "playstore",
    title: "Google Play",
    subtitle: isInternal.value
      ? t("common.internal")
      : currentApp.value?.bundleId || "",
    url: playStoreUrl.value,
    icon: mdiGooglePlay,
  },
  {
    id: "appstore",
    title: "App Store",
    subtitle: isInternal.value
      ? t("common.internal")
      : currentApp.value?.appstoreId || "",
    url: appStoreUrl.value,
    icon: mdiApple,
  },
  {
    id: "website",
    title: t("views.detail.processTab.links.website"),
    subtitle: currentApp.value?.website || "",
    url: currentApp.value?.website || null,
    icon: mdiEarth,
  },
  {
    id: "privacy",
    title: t("views.detail.processTab.links.privacy"),
    subtitle: currentApp.value?.privacyPolicy || "",
    url: currentApp.value?.privacyPolicy || null,
    icon: mdiSecurity,
  },
  {
    id: "mdm",
    title: "MDM",
    subtitle: mdmField.value,
    url: mdmUrl.value,
    icon: mdiCogs,
  },
  {
    id: "jira",
    title: "Jira",
    subtitle: jiraKey.value,
    url: jiraUrl.value,
    icon: mdiJira,
  },
]);
</script>
