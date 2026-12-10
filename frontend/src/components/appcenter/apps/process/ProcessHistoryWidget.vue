<template>
  <base-widget-card
    :title="t('views.detail.processTab.history.title')"
    :icon="mdiTimelineCheck"
  >
    <template
      v-if="activeTab === ProcessHistoryTab.COMMENT && canEdit"
      #append
    >
      <widget-header-actions
        :is-editing="isEditorOpen"
        :can-save="hasUnsavedChanges"
        :loading="isSaving"
        @add="openEditor()"
        @save="saveComment"
        @cancel="cancelEditor"
      />
    </template>

    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="activeTab"
        :tabs="tabs"
      />

      <div
        v-if="activeTab === ProcessHistoryTab.COMMENT && isEditorOpen"
        class="flex-grow-1 overflow-y-auto px-3 py-2"
      >
        <v-form
          ref="commentForm"
          class="d-flex flex-column"
          @submit.prevent="saveComment"
        >
          <div class="d-flex align-center justify-space-between mb-2">
            <span class="text-medium-emphasis">
              {{
                editingIndex != null
                  ? t("common.actions.edit")
                  : t("common.actions.add")
              }}
            </span>
            <span class="text-body-small text-medium-emphasis">
              {{ editorAuthor }}
            </span>
          </div>

          <v-textarea
            v-model="commentText"
            :label="t('views.detail.processTab.info.commentInfos')"
            auto-grow
            autofocus
            :rules="[requiredRule]"
            @keydown.ctrl.enter.prevent="saveComment"
            @keydown.meta.enter.prevent="saveComment"
          />
        </v-form>
      </div>

      <widget-timeline
        v-else-if="activeTab === ProcessHistoryTab.COMMENT"
        key="comment"
        :items="displayComments"
        :item-key="(entry) => entry.id"
        :item-author="(entry) => entry.comment.key?.trim() || currentUsername"
        :dot-color="() => THEME_COLORS.INFO"
        :empty-icon="currentTab.icon"
        :empty-text="currentTab.emptyText"
      >
        <template #empty-actions>
          <v-btn
            v-if="canEdit"
            :prepend-icon="mdiPlus"
            @click="openEditor()"
          >
            {{ t("common.actions.add") }}
          </v-btn>
        </template>

        <template #header-right="{ item: entry }">
          <info-mapping-timestamp :mapping="entry.comment" />
          <base-dropdown-menu v-if="canEdit">
            <template #activator="{ props: menuProps }">
              <v-btn
                :icon="mdiDotsVertical"
                :title="t('common.actions.moreActions')"
                :aria-label="t('common.actions.moreActions')"
                v-bind="menuProps"
              />
            </template>
            <v-list-item
              :prepend-icon="mdiPencil"
              :title="t('common.actions.edit')"
              @click="openEditor(entry.sourceIndex)"
            />
            <v-list-item
              :prepend-icon="mdiDelete"
              color="error"
              :title="t('common.actions.delete')"
              @click="deleteComment(entry.sourceIndex)"
            />
          </base-dropdown-menu>
        </template>

        <template #body="{ item: entry }">
          <div
            class="text-body-small text-medium-emphasis text-break text-pre-wrap"
          >
            {{ entry.comment.value ?? "" }}
          </div>
        </template>
      </widget-timeline>

      <widget-timeline
        v-else
        key="timeline"
        :items="timelineEvents"
        :item-key="(event) => event.id"
        :dot-color="(event) => getStatusColor(event.status)"
        :item-active="(event) => event.timestampEnd == null"
        :is-loading="timelineEntry?.isLoading"
        :error="timelineEntry?.error"
        :empty-icon="currentTab.icon"
        :empty-text="currentTab.emptyText"
        @retry="reloadTimeline"
      >
        <template #header-left="{ item: event }">
          <status-icon
            :status="event.status"
            show-label
            size="16"
            class="text-body-small font-weight-medium"
          />
        </template>

        <template #header-right="{ item: event }">
          <span
            class="text-label-small font-weight-medium text-break"
            :class="
              event.timestampEnd == null
                ? 'text-high-emphasis'
                : 'text-medium-emphasis'
            "
          >
            {{ formatDuration(event.timestampStart, event.timestampEnd) }}
          </span>
        </template>

        <template #body="{ item: event }">
          <div
            class="d-flex align-center ga-1 text-body-small text-medium-emphasis"
          >
            <v-icon
              :icon="mdiCalendarRange"
              size="14"
              class="flex-shrink-0"
            />
            <span class="text-break">
              {{
                `${toDateString(event.timestampStart)} – ${
                  event.timestampEnd
                    ? toDateString(event.timestampEnd)
                    : t("views.detail.processTab.history.timeline.today")
                }`
              }}
            </span>
          </div>
        </template>
      </widget-timeline>
    </div>

    <save-leave-dialog :dirty="hasUnsavedChanges" />
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { TabOption } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import type { SaveUpdateOptions } from "@/composables/useApiAction";
import type { VForm } from "vuetify/components";

import {
  mdiCalendarRange,
  mdiComment,
  mdiDelete,
  mdiDotsVertical,
  mdiPencil,
  mdiPlus,
  mdiTimelineCheck,
  mdiTimelineClock,
} from "@mdi/js";
import { computed, nextTick, ref, useTemplateRef, watch } from "vue";
import { useI18n } from "vue-i18n";

import BaseDropdownMenu from "@/components/appcenter/common/element/BaseDropdownMenu.vue";
import InfoMappingTimestamp from "@/components/appcenter/common/element/InfoMappingTimestamp.vue";
import StatusIcon from "@/components/appcenter/common/element/StatusIcon.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import WidgetTimeline from "@/components/appcenter/common/widget/WidgetTimeline.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useValidationRules } from "@/composables/useValidationRules";
import { THEME_COLORS } from "@/constants";
import { useAppStore } from "@/stores/app";
import { useProcessTimelineStore } from "@/stores/processTimeline";
import { toDateString } from "@/util/formatter";
import {
  getDurationParts,
  getStatusColor,
  sortCommentsByTimestamp,
} from "@/util/timeline";

const ProcessHistoryTab = {
  COMMENT: "comment",
  TIMELINE: "timeline",
} as const;

type ProcessHistoryKey =
  (typeof ProcessHistoryTab)[keyof typeof ProcessHistoryTab];

interface ProcessHistoryTabOption extends TabOption<ProcessHistoryKey> {
  icon: string;
  emptyText: string;
}

const {
  process,
  appId = undefined,
  currentUsername = "",
  canEdit = true,
  saveProcess = undefined,
} = defineProps<{
  process: AppProcessDetailDTO;
  appId?: number;
  currentUsername?: string;
  canEdit?: boolean;
  saveProcess?: (
    updated: Partial<AppProcessDetailDTO>,
    options?: SaveUpdateOptions
  ) => Promise<boolean>;
}>();

const emit = defineEmits<{
  "update:process": [updated: Partial<AppProcessDetailDTO>];
}>();

const { t } = useI18n();
const appStore = useAppStore();
const timelineStore = useProcessTimelineStore();

const resolvedAppId = computed(() => appId ?? appStore.currentApp?.id);
const comments = computed(() => process.commentInfos ?? []);
const timelineEntry = computed(() =>
  process.id != null ? timelineStore.getEntry(process.id) : null
);
const timelineEvents = computed(() => timelineEntry.value?.events ?? []);

const displayComments = computed(() => sortCommentsByTimestamp(comments.value));

const tabs = computed<[ProcessHistoryTabOption, ProcessHistoryTabOption]>(
  () => [
    {
      value: ProcessHistoryTab.COMMENT,
      label: t("views.detail.processTab.info.commentInfos"),
      icon: mdiComment,
      count: comments.value.length,
      emptyText: t("views.detail.appTab.history.comments.empty"),
    },
    {
      value: ProcessHistoryTab.TIMELINE,
      label: t("views.detail.processTab.history.timeline.title"),
      icon: mdiTimelineClock,
      count: timelineEntry.value?.loaded
        ? timelineEvents.value.length
        : undefined,
      emptyText: t("views.detail.processTab.history.timeline.empty"),
    },
  ]
);

const activeTab = ref<ProcessHistoryKey>(ProcessHistoryTab.COMMENT);
const currentTab = computed<ProcessHistoryTabOption>(
  () => tabs.value.find((tab) => tab.value === activeTab.value) ?? tabs.value[0]
);

const isEditorOpen = ref(false);
const isSaving = ref(false);
const editingIndex = ref<number | null>(null);
const commentText = ref("");
const formRef = useTemplateRef<VForm>("commentForm");

const editorAuthor = computed(() =>
  editingIndex.value != null
    ? comments.value[editingIndex.value]?.key?.trim() || currentUsername
    : currentUsername
);
const hasUnsavedChanges = computed(() => {
  if (!isEditorOpen.value) return false;
  const trimmed = commentText.value.trim();
  if (editingIndex.value == null) {
    return trimmed.length > 0;
  }
  return trimmed !== (comments.value[editingIndex.value]?.value ?? "").trim();
});
const { required: requiredRule } = useValidationRules();

function openEditor(index?: number) {
  if (!canEdit) return;
  editingIndex.value = index ?? null;
  commentText.value = index != null ? (comments.value[index]?.value ?? "") : "";
  isEditorOpen.value = true;
  void nextTick(() => formRef.value?.resetValidation());
}

function cancelEditor() {
  isEditorOpen.value = false;
  editingIndex.value = null;
  commentText.value = "";
  formRef.value?.resetValidation();
}

async function saveComment() {
  if (!hasUnsavedChanges.value || isSaving.value) return;
  if (!(await formRef.value?.validate())?.valid) return;

  const trimmed = commentText.value.trim();
  const next = [...comments.value];
  const existing =
    editingIndex.value != null ? next[editingIndex.value] : undefined;

  if (editingIndex.value != null && existing) {
    next[editingIndex.value] = {
      ...existing,
      key: existing.key?.trim() || currentUsername,
      value: trimmed,
    };
  } else {
    next.push({ key: currentUsername, value: trimmed });
  }

  if (!saveProcess) {
    emit("update:process", { commentInfos: next });
    cancelEditor();
    return;
  }

  isSaving.value = true;
  try {
    if (await saveProcess({ commentInfos: next })) {
      cancelEditor();
    }
  } finally {
    isSaving.value = false;
  }
}

async function deleteComment(index: number) {
  if (isSaving.value) return;
  const patch = {
    commentInfos: comments.value.filter((_, idx) => idx !== index),
  };
  if (!saveProcess) {
    emit("update:process", patch);
    return;
  }
  isSaving.value = true;
  try {
    await saveProcess(patch);
  } finally {
    isSaving.value = false;
  }
}

function reloadTimeline() {
  if (resolvedAppId.value != null && process.id != null) {
    void timelineStore.fetchTimeline(resolvedAppId.value, process.id, true);
  }
}

watch([activeTab, () => process.id], () => {
  if (isEditorOpen.value) cancelEditor();
});

watch(
  [() => process.id, resolvedAppId, () => timelineEntry.value?.loaded],
  ([processId, currentAppId, loaded]) => {
    if (processId != null && currentAppId != null && !loaded) {
      void timelineStore.fetchTimeline(currentAppId, processId);
    }
  },
  { immediate: true }
);

function formatDuration(
  start: Date | string | null | undefined,
  end: Date | string | null | undefined
): string {
  const parts = getDurationParts(start, end);
  if (!parts) return "";
  if (parts.totalDays === 0) {
    return end
      ? t("views.detail.processTab.history.timeline.lessThanDay")
      : t("views.detail.processTab.history.timeline.today");
  }

  const duration = [
    parts.months > 0
      ? t("views.detail.processTab.history.timeline.months", {
          count: parts.months,
        })
      : "",
    parts.days > 0
      ? t("views.detail.processTab.history.timeline.days", {
          count: parts.days,
        })
      : "",
  ]
    .filter(Boolean)
    .join(", ");

  return end
    ? duration
    : t("views.detail.processTab.history.timeline.since", { duration });
}
</script>
