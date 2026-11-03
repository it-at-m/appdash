<template>
  <base-widget-card
    :title="t('views.detail.appTab.info.title')"
    :icon="mdiInformationBox"
  >
    <template #append>
      <widget-header-actions
        mode="edit"
        :is-editing="isEditing"
        :can-save="isDirty"
        :loading="isSaving"
        @edit="startEditing"
        @save="saveProcess"
        @cancel="cancelEditing"
      />
    </template>

    <widget-two-column-layout v-if="!isEditing">
      <template #left>
        <v-list density="compact">
          <v-list-item
            :title="t('views.detail.processTab.info.os')"
            :subtitle="osName"
          />

          <v-list-item
            :title="t('views.detail.processTab.info.status')"
            :subtitle="statusName"
          />

          <v-list-item class="overflow-visible">
            <template #title>
              <div>{{ t("views.detail.processTab.info.client") }}</div>
            </template>
            <div class="overflow-visible">
              <clients-element
                :clients="process.clientInfos"
                fallback="-"
                size="small"
              />
            </div>
          </v-list-item>

          <v-list-item class="overflow-visible">
            <template #title>
              <div>{{ t("views.detail.processTab.info.tags") }}</div>
            </template>
            <div class="overflow-visible">
              <v-chip
                v-if="process.isPilot"
                color="pilot"
                class="font-weight-medium mr-2"
              >
                {{ t("common.pilot") }}
              </v-chip>

              <v-chip
                v-if="process.isCritical"
                color="critical"
                class="font-weight-medium mr-2"
              >
                {{ t("common.critical") }}
              </v-chip>
            </div>
          </v-list-item>
        </v-list>
      </template>

      <template #right>
        <v-list density="compact">
          <v-list-item
            :title="t('views.detail.processTab.info.numberOfUsers')"
            :subtitle="numberOfUsersName"
          />

          <v-list-item
            v-if="process.timestampCreated"
            :title="t('views.detail.appTab.info.created')"
            :subtitle="toDateAndTimeString(new Date(process.timestampCreated))"
          />

          <v-list-item
            v-if="process.timestampUpdated"
            :title="t('views.detail.appTab.info.updated')"
            :subtitle="toDateAndTimeString(new Date(process.timestampUpdated))"
          />
        </v-list>
      </template>
    </widget-two-column-layout>

    <v-form
      v-else
      ref="editFormRef"
      class="fill-height"
      @submit.prevent="saveProcess"
    >
      <widget-two-column-layout>
        <template #left>
          <div class="pa-1">
            <v-select
              v-model="editForm.os"
              :label="t('views.detail.processTab.info.os')"
              :items="osOptions"
              item-title="title"
              item-value="value"
              class="mb-3"
            />

            <v-select
              v-model="editForm.status"
              :label="t('views.detail.processTab.info.status')"
              :items="statusOptions"
              item-title="title"
              item-value="value"
              class="mb-3"
            />

            <v-autocomplete
              v-model="editForm.selectedClientKeys"
              :label="t('views.detail.processTab.info.client')"
              :items="clientOptions"
              item-title="title"
              item-value="value"
              multiple
              clearable
            />
          </div>
        </template>

        <template #right>
          <div class="pa-1">
            <v-select
              v-model="editForm.numberOfUsers"
              :label="t('views.detail.processTab.info.numberOfUsers')"
              :items="numberOfUsersOptions"
              item-title="title"
              item-value="value"
              class="mb-3"
              clearable
            />

            <v-switch
              v-model="editForm.isPilot"
              color="pilot"
              :label="t('common.pilot')"
              class="mb-2"
            />

            <v-switch
              v-model="editForm.isCritical"
              color="critical"
              :label="t('common.critical')"
            />
          </div>
        </template>
      </widget-two-column-layout>
    </v-form>
  </base-widget-card>
</template>

<script setup lang="ts">
import type { AppProcessDetailDTO } from "@/api/generated/appdash-backend/models/AppProcessDetailDTO";
import type { InfoMappingDTO } from "@/api/generated/appdash-backend/models/InfoMappingDTO";
import type { AppProcessType } from "@/routes/apps/detail.vue";
import type { VForm } from "vuetify/components";

import { mdiInformationBox } from "@mdi/js";
import { computed, reactive, ref } from "vue";
import { useI18n } from "vue-i18n";
import { useRoute } from "vue-router";

import { Client } from "@/api/generated/appdash-backend/models/Client";
import { NumberOfUsers } from "@/api/generated/appdash-backend/models/NumberOfUsers";
import { OS } from "@/api/generated/appdash-backend/models/OS";
import { Status } from "@/api/generated/appdash-backend/models/Status";
import ClientsElement from "@/components/appcenter/common/element/ClientsElement.vue";
import BaseWidgetCard from "@/components/appcenter/common/widget/BaseWidgetCard.vue";
import WidgetHeaderActions from "@/components/appcenter/common/widget/WidgetHeaderActions.vue";
import WidgetTwoColumnLayout from "@/components/appcenter/common/widget/WidgetTwoColumnLayout.vue";
import { useEnum } from "@/composables/useEnum";
import { useAppStore } from "@/stores/app";
import { toDateAndTimeString } from "@/util/formatter";

interface EditFormState {
  os: OS;
  status: Status;
  numberOfUsers?: NumberOfUsers;
  isPilot: boolean;
  isCritical: boolean;
  mdm: string;
  selectedClientKeys: Client[];
}

const props = defineProps<{
  process: AppProcessType;
  appId?: number;
}>();

const emit = defineEmits<{
  "update-process": [updated: Partial<AppProcessType>];
  "update:process": [updated: Partial<AppProcessType>];
}>();

const { t } = useI18n();
const route = useRoute();
const appStore = useAppStore();
const { getOptions, getTitle } = useEnum();

const DEFAULT_OS = OS.ANDROID ?? Object.values(OS)[0];
const DEFAULT_STATUS = Status.PLANNED ?? Object.values(Status)[0];

const osOptions = computed(() => getOptions("os", OS));
const statusOptions = computed(() => getOptions("status", Status));
const clientOptions = computed(() => getOptions("client", Client));
const numberOfUsersOptions = computed(() =>
  getOptions("numberOfUsers", NumberOfUsers)
);

const editFormRef = ref<VForm | null>(null);
const isEditing = ref(false);
const isSaving = ref(false);

const editForm = reactive<EditFormState>({
  os: DEFAULT_OS,
  status: DEFAULT_STATUS,
  numberOfUsers: undefined,
  isPilot: false,
  isCritical: false,
  mdm: "",
  selectedClientKeys: [],
});

const isDirty = computed(() => {
  const initialOs = props.process.os ?? DEFAULT_OS;
  const initialStatus = props.process.status ?? DEFAULT_STATUS;
  const initialNumberOfUsers = props.process.numberOfUsers ?? undefined;
  const initialIsPilot = Boolean(props.process.isPilot);
  const initialIsCritical = Boolean(props.process.isCritical);
  const initialMdm = props.process.mdm ?? "";
  const initialClientKeys = (props.process.clientInfos ?? []).map(
    (c) => (c.key ?? c.value) as Client
  );

  const clientsChanged =
    editForm.selectedClientKeys.length !== initialClientKeys.length ||
    editForm.selectedClientKeys.some((k) => !initialClientKeys.includes(k));

  return (
    editForm.os !== initialOs ||
    editForm.status !== initialStatus ||
    editForm.numberOfUsers !== initialNumberOfUsers ||
    Boolean(editForm.isPilot) !== initialIsPilot ||
    Boolean(editForm.isCritical) !== initialIsCritical ||
    editForm.mdm.trim() !== initialMdm.trim() ||
    clientsChanged
  );
});

function startEditing() {
  editForm.os = props.process.os ?? DEFAULT_OS;
  editForm.status = props.process.status ?? DEFAULT_STATUS;
  editForm.numberOfUsers = props.process.numberOfUsers ?? undefined;
  editForm.isPilot = Boolean(props.process.isPilot);
  editForm.isCritical = Boolean(props.process.isCritical);
  editForm.mdm = props.process.mdm ?? "";

  const rawClients = props.process.clientInfos ?? [];
  editForm.selectedClientKeys = rawClients.map(
    (c) => (c.key ?? c.value) as Client
  );

  isEditing.value = true;
}

function cancelEditing() {
  isEditing.value = false;
}

async function saveProcess() {
  if (!isDirty.value) return;

  isSaving.value = true;
  try {
    const updatedClientInfos: InfoMappingDTO[] =
      editForm.selectedClientKeys.map((key) => {
        const match = clientOptions.value.find((c) => c.value === key);
        return {
          key,
          value: match ? match.title : key,
        };
      });

    const updatedData: Partial<AppProcessType> = {
      os: editForm.os,
      status: editForm.status,
      numberOfUsers: editForm.numberOfUsers,
      isPilot: editForm.isPilot,
      isCritical: editForm.isCritical,
      mdm: editForm.mdm.trim() || undefined,
      clientInfos: updatedClientInfos,
    };

    const routeId = "id" in route.params ? Number(route.params.id) : undefined;
    const targetAppId = props.appId ?? routeId ?? appStore.currentApp?.id;

    if (targetAppId && props.process.id) {
      await appStore.updateProcess(
        targetAppId,
        props.process.id,
        updatedData as AppProcessDetailDTO
      );
    }

    emit("update-process", updatedData);
    emit("update:process", updatedData);
    isEditing.value = false;
  } finally {
    isSaving.value = false;
  }
}

const osName = computed(() => getTitle("os", props.process.os) || "-");
const statusName = computed(
  () => getTitle("status", props.process.status) || "-"
);
const numberOfUsersName = computed(
  () => getTitle("numberOfUsers", props.process.numberOfUsers) || "-"
);
</script>
