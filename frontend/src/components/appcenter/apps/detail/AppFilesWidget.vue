<template>
  <base-widget-card
    :title="t('views.detail.appTab.files.title')"
    :icon="mdiFolder"
  >
    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="activeTab"
        :tabs="tabs"
      />

      <widget-empty-state
        :icon="currentTab.icon"
        :text="currentTab.emptyText"
      />
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { TabOption } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

import { mdiCloudDownload, mdiCloudUpload, mdiFolder } from "@mdi/js";
import { computed, ref } from "vue";
import { useI18n } from "vue-i18n";

import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";

const FileTab = {
  DOWNLOAD: "download",
  UPLOAD: "upload",
} as const;

type FileTab = (typeof FileTab)[keyof typeof FileTab];

interface FileTabOption extends TabOption<FileTab> {
  emptyText: string;
}

defineProps<{ app: AppDetailDTO }>();

const { t } = useI18n();

const tabs = computed<[FileTabOption, FileTabOption]>(() => [
  {
    value: FileTab.DOWNLOAD,
    label: t("views.detail.appTab.files.download.title"),
    icon: mdiCloudDownload,
    emptyText: t("views.detail.appTab.files.download.empty"),
  },
  {
    value: FileTab.UPLOAD,
    label: t("views.detail.appTab.files.upload.title"),
    icon: mdiCloudUpload,
    emptyText: t("views.detail.appTab.files.upload.empty"),
  },
]);

const activeTab = ref<FileTab>(FileTab.DOWNLOAD);

const currentTab = computed(
  () => tabs.value.find((tab) => tab.value === activeTab.value) ?? tabs.value[0]
);
</script>
