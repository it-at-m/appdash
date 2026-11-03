// see https://vite.dev/guide/env-and-mode#intellisense-for-typescript
interface ViteTypeOptions {
  strictImportMetaEnv: unknown;
}

interface ImportMetaEnv {
  readonly VITE_AD2IMAGE_URL: string;
  readonly VITE_APPSWITCHER_URL: string;
  readonly VITE_BASE_API_PATH: string;
  // add more custom env variables
  readonly VITE_MDM_URL?: string;
  readonly VITE_JIRA_URL?: string;
  readonly VITE_JIRA_PROFILE_URL?: string;
  readonly VITE_CHANGE_PICTURE_URL?: string;
  readonly VITE_GOOGLEPLAY_URL?: string;
  readonly VITE_APPSTORE_URL?: string;
  readonly VITE_CONTACT_MAIL?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
