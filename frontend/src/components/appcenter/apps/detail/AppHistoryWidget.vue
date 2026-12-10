<template>
  <base-widget-card
    :title="t('views.detail.appTab.history.title')"
    :icon="mdiTimelineCheck"
  >
    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="activeTab"
        :tabs="tabs"
      />

      <widget-timeline
        v-if="currentTab.value === AppHistoryTab.ACTIVITY"
        ref="activityTimeline"
        :items="formattedRevisions"
        :item-key="(entry) => entry.key"
        :item-author="(entry) => entry.rev.username"
        :dot-color="getActivityDotColor"
        :empty-icon="currentTab.icon"
        :empty-text="currentTab.emptyText"
        :force-empty="showEmptyActivity"
        :load-more="handleLoadMore"
        :scroll-key="`activity-${app.id}`"
      >
        <template #header-right="{ item: entry }">
          <process-client-badge
            v-if="entry.headerProcess || entry.headerProcessLabel"
            :os="entry.headerProcess?.os"
            :clients="entry.headerProcess?.clientInfos"
            :fallback="entry.headerProcessLabel"
          />
          <span class="text-label-small text-medium-emphasis text-no-wrap">
            {{ toDateAndTimeString(entry.rev.revisionTimestamp) }}
          </span>
        </template>

        <template #body="{ item: entry }">
          <div
            v-if="entry.items.length === 0"
            class="text-body-small text-medium-emphasis"
          >
            {{ t("views.detail.appTab.history.activity.noFieldChanges") }}
          </div>

          <div
            v-else
            class="d-flex flex-column ga-1"
          >
            <div
              v-for="(change, idx) in entry.items"
              :key="idx"
              class="d-flex align-center flex-wrap ga-1 text-body-small text-break"
            >
              <span
                v-if="entry.showTargetPerChange && change.targetLabel"
                class="text-medium-emphasis"
              >
                {{ `${change.targetLabel} ·` }}
              </span>

              <span
                v-if="change.fieldLabel"
                class="font-weight-medium"
              >
                {{ `${change.fieldLabel}:` }}
              </span>

              <template v-if="change.action !== ChangeAction.UPDATED">
                <span
                  v-if="shouldShowActionLabel(change)"
                  class="font-weight-medium"
                  :class="{
                    'text-error': change.action === ChangeAction.DELETED,
                  }"
                >
                  {{ change.actionLabel }}
                </span>
                <status-icon
                  v-if="
                    change.field === 'status' &&
                    (change.rawNewValue ?? change.rawOldValue)
                  "
                  :status="change.rawNewValue ?? change.rawOldValue"
                  show-label
                  colored
                  size="15"
                  :class="{
                    'text-medium-emphasis':
                      change.action === ChangeAction.DELETED,
                  }"
                />
                <span
                  v-else-if="change.newValue != null || change.oldValue != null"
                  :class="{
                    'text-medium-emphasis':
                      change.action === ChangeAction.DELETED,
                  }"
                >
                  {{ change.newValue ?? change.oldValue }}
                </span>
              </template>

              <template
                v-else-if="change.oldValue != null || change.newValue != null"
              >
                <status-icon
                  v-if="change.field === 'status' && change.rawOldValue"
                  :status="change.rawOldValue"
                  show-label
                  colored
                  size="15"
                  class="text-medium-emphasis"
                />
                <span
                  v-else
                  class="text-medium-emphasis"
                >
                  {{ change.oldValue }}
                </span>
                <v-icon
                  :icon="mdiArrowRight"
                  size="13"
                  class="text-medium-emphasis align-self-center"
                />
                <status-icon
                  v-if="change.field === 'status' && change.rawNewValue"
                  :status="change.rawNewValue"
                  show-label
                  colored
                  size="15"
                />
                <span v-else>{{ change.newValue }}</span>
              </template>

              <span
                v-else
                class="text-medium-emphasis"
              >
                {{ change.actionLabel }}
              </span>
            </div>
          </div>
        </template>
      </widget-timeline>

      <widget-timeline
        v-else
        :items="processComments"
        :item-key="(entry) => entry.id"
        :item-author="(entry) => entry.comment.key"
        :dot-color="() => THEME_COLORS.INFO"
        :empty-icon="currentTab.icon"
        :empty-text="currentTab.emptyText"
      >
        <template #header-right="{ item: entry }">
          <process-client-badge
            :os="entry.process.os"
            :clients="entry.process.clientInfos"
            :fallback="entry.processLabel"
          />
          <info-mapping-timestamp :mapping="entry.comment" />
        </template>

        <template #body="{ item: entry }">
          <div
            class="text-body-small text-medium-emphasis text-break text-pre-wrap"
          >
            {{ entry.comment.value ?? "" }}
          </div>
        </template>
      </widget-timeline>
    </div>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppDetailDTO } from "@/api/generated/appdash-backend/models/AppDetailDTO";
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { TabOption } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import type { FormattedHistoryChange } from "@/composables/useHistoryFormatter";

import {
  mdiArrowRight,
  mdiComment,
  mdiTimelineCheck,
  mdiTimelineClock,
} from "@mdi/js";
import { computed, nextTick, ref, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import { ChangeAction } from "@/api/generated/appdash-backend/models/ChangeAction";
import { RevisionType } from "@/api/generated/appdash-backend/models/RevisionType";
import { TargetType } from "@/api/generated/appdash-backend/models/TargetType";
import InfoMappingTimestamp from "@/components/appcenter/common/element/InfoMappingTimestamp.vue";
import ProcessClientBadge from "@/components/appcenter/common/element/ProcessClientBadge.vue";
import StatusIcon from "@/components/appcenter/common/element/StatusIcon.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import WidgetTimeline from "@/components/appcenter/common/widget/WidgetTimeline.vue";
import { InfiniteScrollStatus } from "@/composables/useApiAction";
import { useEnum } from "@/composables/useEnum";
import { useHistoryFormatter } from "@/composables/useHistoryFormatter";
import { EnumName, THEME_COLORS } from "@/constants";
import { useAppHistoryStore } from "@/stores/appHistory";
import { toDateAndTimeString } from "@/util/formatter";
import { sortCommentsByTimestamp, toTimestampMs } from "@/util/timeline";

const AppHistoryTab = {
  ACTIVITY: "activity",
  COMMENTS: "comments",
} as const;

type AppHistoryTab = (typeof AppHistoryTab)[keyof typeof AppHistoryTab];

interface HistoryTabOption extends TabOption<AppHistoryTab> {
  icon: string;
  emptyText: string;
}

const REVISION_COLORS: Record<RevisionType, string> = {
  [RevisionType.INSERT]: THEME_COLORS.SUCCESS,
  [RevisionType.DELETE]: THEME_COLORS.ERROR,
  [RevisionType.UPDATE]: THEME_COLORS.PRIMARY,
};

const COMMENT_FIELD = "commentInfos";

const { app } = defineProps<{
  app: AppDetailDTO;
}>();

const { t } = useI18n();
const { getTitle } = useEnum();
const { formatChange } = useHistoryFormatter();
const historyStore = useAppHistoryStore();
const activityTimelineRef = useTemplateRef("activityTimeline");

const processMap = computed(
  () =>
    new Map(
      (app.appProcesses ?? [])
        .filter((p): p is AppProcessDetailDTO & { id: number } => p.id != null)
        .map((p) => [p.id, p])
    )
);

const processComments = computed(() =>
  (app.appProcesses ?? [])
    .flatMap((process) => {
      const title = t("common.element.processTitle", { id: process.id });
      const processLabel = process.os
        ? `${title} (${getTitle(EnumName.OS, process.os)})`
        : title;
      const fallbackTime = toTimestampMs(process.timestampUpdated) ?? 0;

      return sortCommentsByTimestamp(
        process.commentInfos ?? [],
        fallbackTime,
        `p-${process.id ?? "new"}`
      ).map((entry) => ({
        ...entry,
        process,
        processLabel,
      }));
    })
    .sort((a, b) => b.sortTime - a.sortTime || a.sourceIndex - b.sourceIndex)
);

const tabs = computed<[HistoryTabOption, HistoryTabOption]>(() => [
  {
    value: AppHistoryTab.ACTIVITY,
    label: t("views.detail.appTab.history.activity.title"),
    icon: mdiTimelineClock,
    emptyText: t("views.detail.appTab.history.activity.empty"),
  },
  {
    value: AppHistoryTab.COMMENTS,
    label: t("views.detail.processTab.info.commentInfos"),
    icon: mdiComment,
    count: processComments.value.length,
    emptyText: t("views.detail.appTab.history.comments.empty"),
  },
]);

const activeTab = ref<AppHistoryTab>(AppHistoryTab.ACTIVITY);
const currentTab = computed<HistoryTabOption>(
  () => tabs.value.find((tab) => tab.value === activeTab.value) ?? tabs.value[0]
);

const historyEntry = computed(() =>
  app.id != null ? historyStore.getEntry(app.id) : null
);

const formattedRevisions = computed(() =>
  (historyEntry.value?.revisions ?? []).map((rev, idx) => {
    const items = (rev.changes ?? []).map(formatChange);
    const first = items[0];
    const singleProcessOnly =
      first?.targetType === TargetType.PROCESS &&
      items.every(
        (i) =>
          i.targetType === TargetType.PROCESS && i.targetId === first.targetId
      );

    return {
      key: rev.revisionId ?? idx,
      rev,
      headerProcess:
        singleProcessOnly && first.targetId != null
          ? processMap.value.get(first.targetId)
          : undefined,
      headerProcessLabel: singleProcessOnly
        ? (first.targetLabel ?? undefined)
        : undefined,
      showTargetPerChange: !singleProcessOnly,
      items,
    };
  })
);

const showEmptyActivity = computed(() => {
  const entry = historyEntry.value;
  return (
    !entry ||
    (entry.revisions.length === 0 && !entry.hasMore && !entry.isLoading)
  );
});

watch([() => historyEntry.value?.version, activeTab], async ([, tab]) => {
  await nextTick();
  if (tab !== AppHistoryTab.ACTIVITY) return;
  activityTimelineRef.value?.resetInfiniteScroll();
});

async function handleLoadMore(done: (status: InfiniteScrollStatus) => void) {
  done(
    app.id != null
      ? await historyStore.loadNextPage(app.id)
      : InfiniteScrollStatus.EMPTY
  );
}

function shouldShowActionLabel(change: FormattedHistoryChange): boolean {
  const hasValue = change.newValue != null || change.oldValue != null;
  if (!hasValue) return true;
  if (change.action === ChangeAction.CREATED && change.field) return false;
  if (
    change.action === ChangeAction.DELETED &&
    change.field === COMMENT_FIELD
  ) {
    return false;
  }
  return true;
}

function getActivityDotColor(
  entry: (typeof formattedRevisions.value)[number]
): string {
  if (entry.rev.revisionType === RevisionType.INSERT) {
    return THEME_COLORS.SUCCESS;
  }
  if (entry.rev.revisionType === RevisionType.DELETE) {
    return THEME_COLORS.ERROR;
  }
  if (entry.items.some((c) => c.action === ChangeAction.CREATED)) {
    return THEME_COLORS.SUCCESS;
  }
  if (
    entry.items.some(
      (c) => c.field === COMMENT_FIELD && c.action === ChangeAction.DELETED
    )
  ) {
    return THEME_COLORS.ERROR;
  }
  return (
    (entry.rev.revisionType && REVISION_COLORS[entry.rev.revisionType]) ||
    THEME_COLORS.PRIMARY
  );
}
</script>
