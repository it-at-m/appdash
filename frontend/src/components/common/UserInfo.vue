<template>
  <v-card
    min-width="300"
    elevation="6"
    rounded="xl"
    border
  >
    <div
      v-if="userInfoStore.userInfo"
      class="pa-4 pb-2"
    >
      <div class="d-flex align-center ga-3">
        <ad2-image-avatar
          :username="userInfoStore.userInfo.preferred_username"
        />
        <div class="min-width-0">
          <div class="text-subtitle-2 font-weight-bold text-truncate">
            {{
              userInfoStore.userInfo.name ||
              userInfoStore.userInfo.preferred_username
            }}
          </div>
          <div class="text-caption text-medium-emphasis text-truncate">
            {{ userInfoStore.userInfo.email || "-" }}
          </div>
        </div>
      </div>
    </div>

    <div
      v-else
      class="pa-4 text-caption text-medium-emphasis text-center"
    >
      {{ t("common.notLoggedIn") }}
    </div>

    <v-divider />

    <v-list
      density="compact"
      nav
    >
      <v-list-item
        v-if="jiraProfileUrl"
        :href="jiraProfileUrl"
        target="_blank"
        :append-icon="mdiOpenInNew"
        :title="t('common.jiraProfile')"
      />

      <v-list-item
        v-if="URL.CHANGE_PICTURE"
        :href="URL.CHANGE_PICTURE"
        target="_blank"
        :append-icon="mdiOpenInNew"
        :title="t('common.changePicture')"
      />

      <v-list-item
        :to="ROUTES.SETTINGS"
        :title="t('views.settings.navText')"
      />
    </v-list>
  </v-card>
</template>

<script setup lang="ts">
import { mdiOpenInNew } from "@mdi/js";
import { computed } from "vue";
import { useI18n } from "vue-i18n";

import Ad2ImageAvatar from "@/components/common/Ad2ImageAvatar.vue";
import { ROUTES, URL } from "@/constants";
import { useUserInfoStore } from "@/stores/userinfo";

const { t } = useI18n();
const userInfoStore = useUserInfoStore();

const jiraProfileUrl = computed(() => {
  const username = userInfoStore.userInfo?.preferred_username;
  return URL.JIRA_PROFILE && username ? `${URL.JIRA_PROFILE}${username}` : "";
});
</script>
