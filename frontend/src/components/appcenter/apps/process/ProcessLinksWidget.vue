<template>
  <base-widget-card
    :title="t('views.detail.processTab.info.urlInfos')"
    :icon="mdiLinkVariant"
  >
    <div class="pa-2 fill-height d-flex flex-column justify-center">
      <div class="links-grid fill-height">
        <v-card
          v-for="item in fixedLinks"
          :key="item.id"
          :href="item.url || undefined"
          :target="item.url ? '_blank' : undefined"
          :rel="item.url ? 'noopener noreferrer' : undefined"
          :disabled="!item.url"
          :link="Boolean(item.url)"
          class="link-card d-flex align-center ga-3 h-100 px-3 py-2 bg-surface"
        >
          <v-icon
            :icon="item.icon"
            size="20"
            class="flex-shrink-0"
            :color="item.url ? 'primary' : 'medium-emphasis'"
          />

          <div class="flex-grow-1 overflow-hidden">
            <div class="font-weight-bold text-truncate">
              {{ item.title }}
            </div>
            <div class="text-body-small text-medium-emphasis text-truncate">
              {{ item.subtitle || t("common.notAvailable") }}
            </div>
          </div>

          <v-icon
            v-if="item.url"
            size="16"
            :icon="mdiOpenInNew"
            class="text-medium-emphasis flex-shrink-0"
          />
        </v-card>
      </div>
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
import { isValidHttpUrl } from "@/composables/useKeyValueEditor";
import { URL } from "@/constants";
import { useAppStore } from "@/stores/app";

interface LinkItem {
  id: string;
  title: string;
  subtitle: string;
  url: string | null;
  icon: string;
}

const props = defineProps<{
  process: AppProcessType;
  app?: AppDetailDTO;
}>();

const { t } = useI18n();
const appStore = useAppStore();

const currentApp = computed(() => props.app ?? appStore.currentApp);

const isInternal = computed(() => Boolean(currentApp.value?.isInternal));

function toSafeHttpUrl(raw?: string | null): string | null {
  const trimmed = raw?.trim();
  if (!trimmed || !isValidHttpUrl(trimmed)) return null;
  return trimmed;
}

function buildPrefixedUrl(
  baseUrl?: string,
  raw?: string | null
): string | null {
  const trimmed = raw?.trim();
  if (!trimmed) return null;
  if (isValidHttpUrl(trimmed)) return trimmed;
  if (!baseUrl?.trim()) return null;
  return `${baseUrl}${encodeURIComponent(trimmed)}`;
}

const playStoreUrl = computed(() => {
  const bundleId = currentApp.value?.bundleId?.trim();
  if (isInternal.value || !bundleId || !URL.GOOGLEPLAY_URL?.trim()) return null;
  return `${URL.GOOGLEPLAY_URL}${encodeURIComponent(bundleId)}`;
});

const appStoreUrl = computed(() => {
  const appstoreId = currentApp.value?.appstoreId?.trim();
  if (isInternal.value || !appstoreId || !URL.APPSTORE_URL?.trim()) return null;
  return `${URL.APPSTORE_URL}${encodeURIComponent(appstoreId)}`;
});

const mdmField = computed(
  () =>
    props.process.mdm?.trim() ||
    currentApp.value?.appProcesses?.find((p) => p.mdm?.trim())?.mdm?.trim() ||
    ""
);

const jiraKey = computed(() => currentApp.value?.epicKey?.trim() || "");

const fixedLinks = computed<LinkItem[]>(() => [
  {
    id: "playstore",
    title: t("views.detail.processTab.links.playstore"),
    subtitle: isInternal.value
      ? t("views.detail.appTab.info.isInternal")
      : currentApp.value?.bundleId || "",
    url: playStoreUrl.value,
    icon: mdiGooglePlay,
  },
  {
    id: "appstore",
    title: t("views.detail.processTab.links.appstore"),
    subtitle: isInternal.value
      ? t("views.detail.appTab.info.isInternal")
      : currentApp.value?.appstoreId || "",
    url: appStoreUrl.value,
    icon: mdiApple,
  },
  {
    id: "website",
    title: t("views.detail.appTab.info.website"),
    subtitle: currentApp.value?.website || "",
    url: toSafeHttpUrl(currentApp.value?.website),
    icon: mdiEarth,
  },
  {
    id: "privacy",
    title: t("views.detail.appTab.info.privacyPolicy"),
    subtitle: currentApp.value?.privacyPolicy || "",
    url: toSafeHttpUrl(currentApp.value?.privacyPolicy),
    icon: mdiSecurity,
  },
  {
    id: "mdm",
    title: t("views.detail.processTab.info.mdm"),
    subtitle: mdmField.value,
    url: buildPrefixedUrl(URL.MDM_URL, mdmField.value),
    icon: mdiCogs,
  },
  {
    id: "jira",
    title: t("views.detail.processTab.links.jira"),
    subtitle: jiraKey.value,
    url: buildPrefixedUrl(URL.TASK_URL, jiraKey.value),
    icon: mdiJira,
  },
]);
</script>

<style scoped>
.links-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
}

@container widget-card (min-width: 400px) {
  .links-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

.link-card {
  transition:
    border-color 0.15s ease,
    background-color 0.15s ease;
}

.link-card:not(.v-card--disabled):hover {
  border-color: rgba(var(--v-theme-primary), 0.6);
}
</style>
