import { Category } from "@/api/generated/appdash-backend/models/Category";
import { Mbuc } from "@/api/generated/appdash-backend/models/Mbuc";
import { OS } from "@/api/generated/appdash-backend/models/OS";
import { Priority } from "@/api/generated/appdash-backend/models/Priority";
import { Status } from "@/api/generated/appdash-backend/models/Status";
import { Visibility } from "@/api/generated/appdash-backend/models/Visibility";

export const AD2IMAGE_URL = import.meta.env.VITE_AD2IMAGE_URL;
export const APPSWITCHER_URL = import.meta.env.VITE_APPSWITCHER_URL;
export const BASE_API_PATH = import.meta.env.VITE_BASE_API_PATH;

export const EMPTY_PLACEHOLDER = "-";

export const STATUS_INDICATORS = {
  SUCCESS: "success",
  INFO: "info",
  WARNING: "warning",
  ERROR: "error",
} as const;

export type STATUS_INDICATORS =
  (typeof STATUS_INDICATORS)[keyof typeof STATUS_INDICATORS];

export const THEME_COLORS = {
  ...STATUS_INDICATORS,
  PRIMARY: "primary",
  SECONDARY: "secondary",
  ACCENT: "accent",
  MEDIUM_EMPHASIS: "medium-emphasis",
  INTERNAL: "internal",
  PILOT: "pilot",
  CRITICAL: "critical",
  SUNSET_ORANGE: "sunsetOrange",
  AMBER_FLAME: "amberFlame",
  DEEP_SKY: "deepSky",
  AURORA_GREEN: "auroraGreen",
  DIGITAL_CYAN: "digitalCyan",
  COSMIC_INDIGO: "cosmicIndigo",
  SUBMARINE_BLUE: "submarineBlue",
  PACIFIC_BLUE: "pacificBlue",
} as const;

export type THEME_COLORS = (typeof THEME_COLORS)[keyof typeof THEME_COLORS];

export const ROUTES = {
  ROOT: "/",
  HOME: "/home",
  APPS: "/apps",
  CREATE: "/create",
  UPDATES: "/updates",
  COSU: "/cosu",
  OVERVIEW: "/overview",
  DETAIL: "/detail",
  DASHBOARD: "/dashboard",
  SETTINGS: "/settings",
} as const;

export type ROUTES = (typeof ROUTES)[keyof typeof ROUTES];

export const API_ENDPOINTS = {
  ACTUATOR_INFO: "/actuator/info",
  ACTUATOR_HEALTH: "/actuator/health",
  BACKEND_ACTUATOR_HEALTH: "/api/backend/actuator/health",
  USERINFO: "/api/sso/userinfo",
} as const;

export type API_ENDPOINTS = (typeof API_ENDPOINTS)[keyof typeof API_ENDPOINTS];

export const COOKIE_KEYS = {
  UI_PREFS: "appdash_ui_prefs",
} as const;

export type COOKIE_KEYS = (typeof COOKIE_KEYS)[keyof typeof COOKIE_KEYS];

export const STORAGE_KEYS = {
  RETRY_ROUTE_PREFIX: "retry-route-",
} as const;

export type STORAGE_KEYS = (typeof STORAGE_KEYS)[keyof typeof STORAGE_KEYS];

export const EnumName = {
  CATEGORY: "category",
  MBUC: "mbuc",
  VISIBILITY: "visibility",
  PRIORITY: "priority",
  OS: "os",
  STATUS: "status",
  PROTECTION_LEVEL: "protectionLevel",
  NUMBER_OF_USERS: "numberOfUsers",
  CLIENT: "client",
  TREND: "trend",
  PROVIDER: "provider",
  FILE_TYPE: "fileType",
  UPDATE_TYPE: "updateType",
  FILTER_CONJUNCTION: "filterConjunction",
  FILTER_OPERATOR: "filterOperator",
  FILTER_FIELD: "filterField",
  CHANGE_ACTION: "changeAction",
  CHANGE_FIELD: "changeField",
  APP_SORT: "appSort",
} as const;

export type EnumName = (typeof EnumName)[keyof typeof EnumName];

export const FilterTab = {
  SIMPLE: "simple",
  ADVANCED: "advanced",
  SAVED: "saved",
} as const;

export type FilterTab = (typeof FilterTab)[keyof typeof FilterTab];

export const DetailViewMode = {
  CONTROL: "control",
  PUBLIC: "public",
} as const;

export type DetailViewMode =
  (typeof DetailViewMode)[keyof typeof DetailViewMode];

export const AppSetupMode = {
  AUTO: "auto",
  MANUAL: "manual",
} as const;

export type AppSetupMode = (typeof AppSetupMode)[keyof typeof AppSetupMode];

export const VivField = {
  CONFIDENTIALITY: "confidentiality",
  INTEGRITY: "integrity",
  AVAILABILITY: "availability",
} as const;

export type VivField = (typeof VivField)[keyof typeof VivField];

export const APP_DEFAULTS = {
  CATEGORY: Category.DEFAULT,
  MBUC: Mbuc.USE,
  VISIBILITY: Visibility.PUBLIC,
  PRIORITY: Priority.DEFAULT,
} as const;

export const PROCESS_DEFAULTS = {
  OS: OS.ANDROID,
  STATUS: Status.PLANNED,
} as const;

export const URL = {
  MDM_URL: import.meta.env.VITE_MDM_URL,
  TASK_URL: import.meta.env.VITE_TASK_URL,
  PROFILE_URL: import.meta.env.VITE_PROFILE_URL,
  CHANGE_PICTURE_URL: import.meta.env.VITE_CHANGE_PICTURE_URL,
  GOOGLEPLAY_URL: import.meta.env.VITE_GOOGLEPLAY_URL,
  APPSTORE_URL: import.meta.env.VITE_APPSTORE_URL,
  CONTACT_MAIL: import.meta.env.VITE_CONTACT_MAIL,
} as const;

export type URL = (typeof URL)[keyof typeof URL];
