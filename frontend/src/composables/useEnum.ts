import { useI18n } from "vue-i18n";

export interface EnumOption<T extends string = string> {
  value: T;
  title: string;
}

export function useEnum() {
  const { t, te } = useI18n();

  function getTitle<T extends string>(
    enumName: string,
    value?: T | null
  ): string {
    if (!value) return "";
    const key = `enums.${enumName}.${value}`;
    return te(key) ? t(key) : value;
  }

  function getOptions<T extends string>(
    enumName: string,
    enumObject: Record<string, T>
  ): EnumOption<T>[] {
    return Object.values(enumObject).map((val) => ({
      value: val,
      title: getTitle(enumName, val),
    }));
  }

  return {
    getTitle,
    getOptions,
  };
}
