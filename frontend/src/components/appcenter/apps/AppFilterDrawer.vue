<template>
  <v-navigation-drawer
    v-model="isDrawerOpen"
    location="right"
    :temporary="!lgAndUp"
    width="380"
    color="background"
    border="s"
  >
    <div class="d-flex flex-column fill-height">
      <div
        class="d-flex align-center justify-space-between pa-3 user-select-none"
      >
        <span class="font-weight-bold">{{ t("views.apps.filter.title") }}</span>

        <div class="d-flex align-center ga-1">
          <v-btn
            :icon="mdiRestore"
            density="comfortable"
            :color="STATUS_INDICATORS.ERROR"
            :disabled="!hasActiveFilters"
            :aria-label="t('common.actions.filterReset')"
            :title="t('common.actions.filterReset')"
            @click="resetFilters()"
          />
          <v-btn
            :icon="mdiClose"
            density="comfortable"
            :aria-label="t('common.actions.close')"
            :title="t('common.actions.close')"
            @click="isDrawerOpen = false"
          />
        </div>
      </div>

      <div v-if="isPrivileged">
        <v-tabs
          v-model="activeTab"
          grow
          density="compact"
        >
          <v-tab :value="FilterTab.SIMPLE">{{
            t("views.apps.filter.simple")
          }}</v-tab>
          <v-tab :value="FilterTab.ADVANCED">{{
            t("views.apps.filter.advanced")
          }}</v-tab>
          <v-tab :value="FilterTab.SAVED">{{
            t("views.apps.filter.saved")
          }}</v-tab>
        </v-tabs>
      </div>

      <div class="flex-1-1-0 overflow-y-auto pa-4">
        <simple-filter-switches v-if="!isPrivileged" />

        <v-tabs-window
          v-else
          v-model="activeTab"
        >
          <v-tabs-window-item :value="FilterTab.SIMPLE">
            <simple-filter-switches />
          </v-tabs-window-item>

          <v-tabs-window-item :value="FilterTab.ADVANCED">
            <v-btn
              v-bind="saveButtonProps"
              density="comfortable"
              size="large"
              block
              class="mb-3"
              :class="{ 'save-btn-readonly': isCurrentFilterSaved }"
              :disabled="
                activeFilterCount === 0 ||
                (!isCurrentFilterSaved && isSavedFilterLimitReached)
              "
              :readonly="isCurrentFilterSaved"
              @click="handleSaveCurrentFilter"
            />

            <widget-empty-state
              v-if="rules.length === 0"
              :icon="mdiFilterVariant"
              :text="t('views.apps.filter.noActiveFilters')"
              class="my-2"
            />

            <draggable-list-item
              v-for="(rule, index) in rules"
              :key="rule.id"
              v-slot="{ enableDrag }"
              :drag="ruleDrag"
              :index="index"
              :disabled="rules.length <= 1"
              :class="getRuleSpacingClass(index)"
            >
              <filter-element
                :rule="rule"
                :index="index"
                :can-reorder="rules.length > 1"
                :group-position="
                  ruleGroupPositions[index] ?? RuleGroupPosition.SINGLE
                "
                @update:rule="(updated) => updateRule(index, updated)"
                @remove="removeRule(index)"
                @enable-drag="enableDrag"
              />
            </draggable-list-item>

            <v-btn
              color="primary"
              density="comfortable"
              size="large"
              :prepend-icon="mdiPlus"
              block
              class="mt-2"
              @click="addRule()"
            >
              {{ t("views.apps.filter.addCondition") }}
            </v-btn>
          </v-tabs-window-item>

          <v-tabs-window-item :value="FilterTab.SAVED">
            <div class="d-flex justify-end mb-3 user-select-none">
              <v-chip
                size="small"
                variant="tonal"
                :color="savedQuotaColor"
                class="font-weight-bold"
              >
                {{
                  t("views.apps.filter.savedLimitBadge", {
                    count: savedPresets.length,
                    max: maxSavedFilters,
                  })
                }}
              </v-chip>
            </div>

            <div
              v-if="isLoadingPresets && !hasLoadedPresets"
              class="d-flex justify-center py-8"
            >
              <v-progress-circular />
            </div>

            <widget-empty-state
              v-else-if="savedPresets.length === 0"
              :icon="mdiBookmark"
              :text="t('views.apps.filter.noFiltersSaved')"
            />

            <div
              v-else
              class="d-flex flex-column"
            >
              <draggable-list-item
                v-for="(preset, index) in savedPresets"
                :key="preset.id"
                v-slot="{ enableDrag }"
                :drag="presetDrag"
                :index="index"
                :disabled="savedPresets.length <= 1"
                class="mb-3"
              >
                <stored-filter-element
                  :preset="preset"
                  :can-reorder="savedPresets.length > 1"
                  @apply="applyPreset"
                  @rename="renamePreset"
                  @delete="deletePreset"
                  @enable-drag="enableDrag"
                />
              </draggable-list-item>
            </div>
          </v-tabs-window-item>
        </v-tabs-window>
      </div>
    </div>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import {
  mdiBookmark,
  mdiBookmarkCheck,
  mdiBookmarkOutline,
  mdiClose,
  mdiFilterVariant,
  mdiPlus,
  mdiRestore,
} from "@mdi/js";
import { storeToRefs } from "pinia";
import { computed, watch } from "vue";
import { useI18n } from "vue-i18n";
import { useDisplay } from "vuetify";

import { FilterConjunction } from "@/api/generated/appdash-backend/models/FilterConjunction";
import SimpleFilterSwitches from "@/components/appcenter/apps/SimpleFilterSwitches.vue";
import DraggableListItem from "@/components/appcenter/common/element/DraggableListItem.vue";
import FilterElement, {
  RuleGroupPosition,
} from "@/components/appcenter/common/element/FilterElement.vue";
import StoredFilterElement from "@/components/appcenter/common/element/StoredFilterElement.vue";
import WidgetEmptyState from "@/components/appcenter/common/widget/WidgetEmptyState.vue";
import { useDragReorder } from "@/composables/useDragReorder";
import { usePermissions } from "@/composables/usePermissions";
import { FilterTab, STATUS_INDICATORS } from "@/constants";
import { useFilterStore } from "@/stores/filter";

const { t } = useI18n();
const { isPrivileged } = usePermissions();

const filterStore = useFilterStore();
const {
  isDrawerOpen,
  activeTab,
  hasActiveFilters,
  isCurrentFilterSaved,
  activeFilterCount,
  rules,
  savedPresets,
  maxSavedFilters,
  hasLoadedPresets,
  isLoadingPresets,
  isSavedFilterLimitReached,
} = storeToRefs(filterStore);

const {
  loadSavedPresets,
  resetFilters,
  saveCurrentFilter,
  updateRule,
  removeRule,
  reorderRules,
  reorderPresets,
  addRule,
  applyPreset,
  renamePreset,
  deletePreset,
} = filterStore;

const { lgAndUp } = useDisplay();

watch(
  [isPrivileged, isDrawerOpen],
  ([privileged, open]) => {
    if (!privileged && activeTab.value !== FilterTab.SIMPLE) {
      activeTab.value = FilterTab.SIMPLE;
    }
    if (privileged && open && !hasLoadedPresets.value) {
      void loadSavedPresets();
    }
  },
  { immediate: true }
);

const ruleDrag = useDragReorder(reorderRules, () => rules.value.length);
const presetDrag = useDragReorder(
  reorderPresets,
  () => savedPresets.value.length
);

const ruleGroupPositions = computed<RuleGroupPosition[]>(() => {
  const list = rules.value;
  return list.map((rule, index) => {
    const linkedPrev = index > 0 && rule.conjunction === FilterConjunction.OR;
    const nextRule = list[index + 1];
    const linkedNext =
      nextRule !== undefined && nextRule.conjunction === FilterConjunction.OR;

    if (linkedPrev && linkedNext) return RuleGroupPosition.MIDDLE;
    if (!linkedPrev && linkedNext) return RuleGroupPosition.START;
    if (linkedPrev && !linkedNext) return RuleGroupPosition.END;
    return RuleGroupPosition.SINGLE;
  });
});

function getRuleSpacingClass(index: number): string {
  const pos = ruleGroupPositions.value[index] ?? RuleGroupPosition.SINGLE;
  return pos === RuleGroupPosition.START || pos === RuleGroupPosition.MIDDLE
    ? "mb-1"
    : "mb-3";
}

const savedQuotaColor = computed(() =>
  isSavedFilterLimitReached.value ? STATUS_INDICATORS.ERROR : "primary"
);

const saveButtonProps = computed(() => {
  if (isCurrentFilterSaved.value) {
    return {
      color: STATUS_INDICATORS.SUCCESS,
      variant: "tonal" as const,
      prependIcon: mdiBookmarkCheck,
      text: t("views.apps.filter.saved"),
    };
  }
  if (isSavedFilterLimitReached.value) {
    return {
      color: STATUS_INDICATORS.WARNING,
      variant: "text" as const,
      prependIcon: mdiBookmarkOutline,
      text: t("views.apps.filter.saveLimitReachedBtn", {
        count: savedPresets.value.length,
        max: maxSavedFilters.value,
      }),
    };
  }
  return {
    color: "primary",
    variant: "text" as const,
    prependIcon: mdiBookmarkOutline,
    text: t("common.actions.save"),
  };
});

function handleSaveCurrentFilter(): void {
  if (
    isCurrentFilterSaved.value ||
    isSavedFilterLimitReached.value ||
    activeFilterCount.value === 0
  ) {
    return;
  }
  void saveCurrentFilter();
}
</script>

<style scoped>
.save-btn-readonly {
  pointer-events: none;
}
</style>
