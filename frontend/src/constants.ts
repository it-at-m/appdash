export const AD2IMAGE_URL = import.meta.env.VITE_AD2IMAGE_URL;
export const APPSWITCHER_URL = import.meta.env.VITE_APPSWITCHER_URL;
export const BASE_API_PATH = import.meta.env.VITE_BASE_API_PATH;

export const enum STATUS_INDICATORS {
  SUCCESS = "success",
  INFO = "info",
  WARNING = "warning",
  ERROR = "error",
}

export const enum ROUTES {
  HOME = "/home",
  APPS = "/apps",
  UPDATES = "/updates",
  COSU = "/cosu",
  OVERVIEW = "/overview",
  DETAIL = "/detail",
  DASHBOARD = "/dashboard",
  SETTINGS = "/settings",
}

export const URL = {
  MDM: import.meta.env.VITE_MDM_URL || "",
  JIRA: import.meta.env.VITE_JIRA_URL || "",
  JIRA_PROFILE: import.meta.env.VITE_JIRA_PROFILE_URL || "",
  CHANGE_PICTURE: import.meta.env.VITE_CHANGE_PICTURE_URL || "",
  GOOGLEPLAY: import.meta.env.VITE_GOOGLEPLAY_URL || "",
  APPSTORE: import.meta.env.VITE_APPSTORE_URL || "",
  CONTACT_MAIL: import.meta.env.VITE_CONTACT_MAIL || "",
} as const;

export type URL = (typeof URL)[keyof typeof URL];
