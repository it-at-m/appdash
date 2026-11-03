import type { MaybeRefOrGetter } from "vue";
import type { VForm } from "vuetify/components";

import { computed, reactive, ref, toValue } from "vue";
import { useI18n } from "vue-i18n";

export interface KeyValueItem {
  key: string;
  value: string;
}

export function isValidHttpUrl(stringVal?: string): boolean {
  if (!stringVal) return false;
  try {
    const url = new URL(stringVal);
    return url.protocol === "http:" || url.protocol === "https:";
  } catch {
    return false;
  }
}

export interface UseKeyValueEditorOptions<
  T extends KeyValueItem = KeyValueItem,
> {
  items: MaybeRefOrGetter<T[] | undefined>;
  onSave: (updatedList: T[]) => Promise<void> | void;
}

function isEmpty(val: unknown): boolean {
  if (val === null || val === undefined) return true;
  if (typeof val === "string") return val.trim().length === 0;
  if (Array.isArray(val)) return val.length === 0;
  return false;
}

export function useKeyValueEditor<T extends KeyValueItem = KeyValueItem>(
  options: UseKeyValueEditorOptions<T>
) {
  const { t } = useI18n();

  const isEditorOpen = ref(false);
  const editingIndex = ref<number | null>(null);
  const formRef = ref<VForm | null>(null);
  const isFormValid = ref(false);

  const entryForm = reactive({ key: "", value: "" });

  const currentList = computed<T[]>(
    () => (toValue(options.items) ?? []) as T[]
  );

  function startAdd() {
    editingIndex.value = null;
    entryForm.key = "";
    entryForm.value = "";
    isEditorOpen.value = true;
    formRef.value?.resetValidation();
  }

  function startEdit(index: number) {
    const item = currentList.value[index];
    if (!item) return;

    editingIndex.value = index;
    entryForm.key = item.key;
    entryForm.value = item.value;
    isEditorOpen.value = true;
  }

  function cancelEditor() {
    isEditorOpen.value = false;
    editingIndex.value = null;
    entryForm.key = "";
    entryForm.value = "";
  }

  async function saveEntry() {
    const validation = await formRef.value?.validate();
    if (!validation?.valid) return;

    const nextList = [...currentList.value];
    const existing =
      editingIndex.value !== null ? nextList[editingIndex.value] : undefined;

    const newEntry = {
      ...(existing ?? {}),
      key: entryForm.key.trim(),
      value: entryForm.value.trim(),
    } as T;

    if (editingIndex.value !== null) {
      nextList[editingIndex.value] = newEntry;
    } else {
      nextList.push(newEntry);
    }

    await options.onSave(nextList);
    cancelEditor();
  }

  async function deleteItem(index: number) {
    const nextList = [...currentList.value];
    nextList.splice(index, 1);
    await options.onSave(nextList);
  }

  async function saveList(updatedList: T[]) {
    await options.onSave(updatedList);
  }

  const rules = {
    required: (v: unknown) => !isEmpty(v) || t("common.validationRequired"),
    url: (v: string) => !v || isValidHttpUrl(v) || t("common.invalidUrl"),
  };

  return {
    isEditorOpen,
    editingIndex,
    formRef,
    isFormValid,
    entryForm,
    currentList,
    rules,
    isValidHttpUrl,
    startAdd,
    startEdit,
    cancelEditor,
    saveEntry,
    deleteItem,
    saveList,
  };
}
