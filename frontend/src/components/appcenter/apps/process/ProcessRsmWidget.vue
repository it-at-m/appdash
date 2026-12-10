<template>
  <base-widget-card
    :title="t('views.detail.processTab.rsm.title')"
    :icon="mdiSecurity"
  >
    <template #append>
      <widget-header-actions
        v-if="activeTab === RsmTab.VIV"
        :mode="HeaderActionMode.EDIT"
        :is-editing="isVivEditing"
        :can-save="isVivDirty"
        :loading="isVivSaving"
        :readonly="!canEdit"
        @edit="startVivEdit"
        @save="saveViv"
        @cancel="cancelVivEdit"
      />
      <widget-header-actions
        v-else
        :is-editing="isEditorOpen"
        :can-save="Boolean(isFormValid) && hasUnsavedChanges"
        :loading="isSaving"
        :readonly="!canEdit"
        @add="startAdd"
        @save="saveEntry"
        @cancel="cancelEditor"
      />
    </template>

    <div class="d-flex flex-column fill-height overflow-hidden">
      <widget-tab-switcher
        v-model="activeTab"
        :tabs="tabs"
      />

      <div
        v-if="activeTab === RsmTab.VIV"
        class="flex-grow-1 overflow-y-auto d-flex flex-column justify-center ga-2 px-2"
      >
        <v-card
          v-for="field in vivFields"
          :key="field.key"
          class="d-flex align-center justify-space-between flex-wrap ga-2 h-100 px-3 py-2 bg-surface"
        >
          <div
            class="d-flex align-center ga-3 overflow-hidden min-w-0 flex-grow-1"
          >
            <v-avatar
              size="34"
              variant="tonal"
              :color="
                getProtectionColor(displayedVivValue(field.key)) ??
                'medium-emphasis'
              "
              class="flex-shrink-0"
            >
              <v-icon
                :icon="field.icon"
                size="18"
              />
            </v-avatar>

            <div class="overflow-hidden">
              <div class="font-weight-medium text-truncate">
                {{ field.label }}
              </div>
              <div class="text-body-small text-medium-emphasis text-truncate">
                {{ field.description }}
              </div>
            </div>
          </div>

          <v-btn-toggle
            :model-value="displayedVivValue(field.key)"
            border
            :disabled="!canEdit || !isVivEditing"
            :color="getProtectionColor(displayedVivValue(field.key))"
            class="overflow-hidden flex-shrink-0"
            @update:model-value="
              (val) => onVivFormChange(field.key, val ?? null)
            "
          >
            <v-btn
              v-for="opt in protectionLevelOptions"
              :key="opt.value"
              :value="opt.value"
              variant="text"
              :border="false"
              size="small"
              min-width="38"
              class="font-weight-bold"
            >
              {{ opt.title }}
            </v-btn>
          </v-btn-toggle>
        </v-card>
      </div>

      <widget-key-value-list
        v-else-if="!isEditorOpen"
        :items="rsmKeyInfos"
        :empty-icon="mdiSecurity"
        :empty-text="t('views.detail.processTab.rsm.rsm.empty')"
        :readonly="!canEdit"
        @add="startAdd"
        @edit="startEdit"
        @delete="deleteItem"
        @reorder="saveList"
      />

      <div
        v-else
        class="flex-grow-1 overflow-y-auto px-3 py-2"
      >
        <v-form
          ref="formRef"
          v-model="isFormValid"
          class="d-flex flex-column"
          @submit.prevent="saveEntry"
        >
          <div class="text-medium-emphasis mb-2">
            {{ isEditing ? t("common.actions.edit") : t("common.actions.add") }}
          </div>

          <v-text-field
            v-model="entryForm.key"
            :label="t('views.detail.processTab.rsm.rsm.titleLabel')"
            class="mb-2"
            :rules="[rules.required]"
          />

          <v-text-field
            v-model="entryForm.value"
            :label="t('views.detail.processTab.rsm.rsm.valueLabel')"
            class="mb-3"
            :rules="[rules.required]"
          />
        </v-form>
      </div>
    </div>

    <save-leave-dialog :dirty="hasUnsavedChanges || hasUnsavedVivChanges" />
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { TabOption } from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import type { SaveUpdateOptions } from "@/composables/useApiAction";

import {
  mdiClock,
  mdiFolderLock,
  mdiLock,
  mdiSecurity,
  mdiShieldCheck,
} from "@mdi/js";
import { computed, reactive, ref, watch } from "vue";
import { useI18n } from "vue-i18n";

import { ProtectionLevel } from "@/api/generated/appdash-backend/models/ProtectionLevel";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions, {
  HeaderActionMode,
} from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetKeyValueList from "@/components/appcenter/common/widget/WidgetKeyValueList.vue";
import WidgetTabSwitcher from "@/components/appcenter/common/widget/WidgetTabSwitcher.vue";
import SaveLeaveDialog from "@/components/common/SaveLeaveDialog.vue";
import { useEnum } from "@/composables/useEnum";
import { useKeyValueEditor } from "@/composables/useKeyValueEditor";
import { EnumName, THEME_COLORS, VivField } from "@/constants";

const RsmTab = {
  VIV: "viv",
  RSM_KEY_INFOS: "rsmKeyInfos",
} as const;

type RsmTabKey = (typeof RsmTab)[keyof typeof RsmTab];

interface VivFieldConfig {
  key: VivField;
  label: string;
  description: string;
  icon: string;
}

const PROTECTION_COLOR_MAP: Record<ProtectionLevel, string> = {
  [ProtectionLevel.L1]: THEME_COLORS.SUCCESS,
  [ProtectionLevel.L2]: THEME_COLORS.INFO,
  [ProtectionLevel.L3]: THEME_COLORS.WARNING,
  [ProtectionLevel.L4]: THEME_COLORS.ERROR,
};

const {
  process,
  canEdit = true,
  saveProcess = undefined,
} = defineProps<{
  process: AppProcessDetailDTO;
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
const { getOptions } = useEnum();

const protectionLevelOptions = computed(() =>
  getOptions(EnumName.PROTECTION_LEVEL)
);

const rsmKeyInfos = computed(() => process.rsmKeyInfos ?? []);

const tabs = computed<[TabOption<RsmTabKey>, TabOption<RsmTabKey>]>(() => [
  {
    value: RsmTab.VIV,
    label: t("views.detail.processTab.rsm.viv.title"),
    icon: mdiFolderLock,
  },
  {
    value: RsmTab.RSM_KEY_INFOS,
    label: t("views.detail.processTab.info.rsmKeyInfos"),
    icon: mdiSecurity,
    count: rsmKeyInfos.value.length,
  },
]);

const vivFields = computed<VivFieldConfig[]>(() => [
  {
    key: VivField.CONFIDENTIALITY,
    label: t("views.detail.processTab.info.confidentiality"),
    description: t("views.detail.processTab.rsm.viv.confidentialityDesc"),
    icon: mdiLock,
  },
  {
    key: VivField.INTEGRITY,
    label: t("views.detail.processTab.info.integrity"),
    description: t("views.detail.processTab.rsm.viv.integrityDesc"),
    icon: mdiShieldCheck,
  },
  {
    key: VivField.AVAILABILITY,
    label: t("views.detail.processTab.info.availability"),
    description: t("views.detail.processTab.rsm.viv.availabilityDesc"),
    icon: mdiClock,
  },
]);

const activeTab = ref<RsmTabKey>(RsmTab.VIV);
const isVivEditing = ref(false);
const isVivSaving = ref(false);
const vivForm = reactive<Record<VivField, ProtectionLevel | null>>({
  [VivField.CONFIDENTIALITY]: null,
  [VivField.INTEGRITY]: null,
  [VivField.AVAILABILITY]: null,
});

function getVivValue(key: VivField): ProtectionLevel | null {
  return process[key] ?? null;
}

function displayedVivValue(key: VivField): ProtectionLevel | null {
  return isVivEditing.value ? vivForm[key] : getVivValue(key);
}

function getProtectionColor(level: ProtectionLevel | null): string | undefined {
  return level ? PROTECTION_COLOR_MAP[level] : undefined;
}

const isVivDirty = computed(
  () =>
    vivForm[VivField.CONFIDENTIALITY] !==
      getVivValue(VivField.CONFIDENTIALITY) ||
    vivForm[VivField.INTEGRITY] !== getVivValue(VivField.INTEGRITY) ||
    vivForm[VivField.AVAILABILITY] !== getVivValue(VivField.AVAILABILITY)
);

const hasUnsavedVivChanges = computed(
  () => isVivEditing.value && isVivDirty.value
);

function startVivEdit(): void {
  if (!canEdit) return;
  vivForm[VivField.CONFIDENTIALITY] = getVivValue(VivField.CONFIDENTIALITY);
  vivForm[VivField.INTEGRITY] = getVivValue(VivField.INTEGRITY);
  vivForm[VivField.AVAILABILITY] = getVivValue(VivField.AVAILABILITY);
  isVivEditing.value = true;
}

function cancelVivEdit(): void {
  isVivEditing.value = false;
}

function onVivFormChange(key: VivField, value: ProtectionLevel | null): void {
  if (!canEdit || !isVivEditing.value) return;
  vivForm[key] = value ?? null;
}

async function saveViv(): Promise<void> {
  if (!canEdit || !isVivDirty.value || isVivSaving.value) return;

  const patch: Partial<AppProcessDetailDTO> = {};
  for (const key of [
    VivField.CONFIDENTIALITY,
    VivField.INTEGRITY,
    VivField.AVAILABILITY,
  ]) {
    if (vivForm[key] !== getVivValue(key)) {
      patch[key] = vivForm[key] ?? undefined;
    }
  }

  if (!saveProcess) {
    emit("update:process", patch);
    isVivEditing.value = false;
    return;
  }

  isVivSaving.value = true;
  try {
    if (await saveProcess(patch)) {
      isVivEditing.value = false;
    }
  } finally {
    isVivSaving.value = false;
  }
}

const {
  isEditorOpen,
  isEditing,
  hasUnsavedChanges,
  formRef,
  isFormValid,
  isSaving,
  entryForm,
  rules,
  startAdd,
  startEdit,
  cancelEditor,
  saveEntry,
  deleteItem,
  saveList,
} = useKeyValueEditor({
  items: () => rsmKeyInfos.value,
  onSave: (updatedList, saveOptions) => {
    const patch = { rsmKeyInfos: updatedList };
    if (saveProcess) return saveProcess(patch, saveOptions);
    emit("update:process", patch);
    return true;
  },
});

watch([activeTab, () => process.id], () => {
  if (isEditorOpen.value) cancelEditor();
  if (isVivEditing.value) cancelVivEdit();
});
</script>
