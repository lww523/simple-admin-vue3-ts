import { ref } from 'vue'
import { getDictDataByType } from '@/api/dict'
import type { DictDataVO } from '@/types'

const dictCache = new Map<string, DictDataVO[]>()
const pendingTasks = new Map<string, Promise<DictDataVO[]>>()

export function loadDict(dictType: string): Promise<DictDataVO[]> {
  const cached = dictCache.get(dictType)
  if (cached) return Promise.resolve(cached)

  const pending = pendingTasks.get(dictType)
  if (pending) return pending

  const task = getDictDataByType(dictType)
    .then(res => {
      const list = res.data || []
      dictCache.set(dictType, list)
      return list
    })
    .finally(() => {
      pendingTasks.delete(dictType)
    })

  pendingTasks.set(dictType, task)
  return task
}

export function clearDictCache(dictType?: string) {
  if (dictType) {
    dictCache.delete(dictType)
    return
  }
  dictCache.clear()
}

export function useDict(dictType: string) {
  const list = ref<DictDataVO[]>([])
  const loading = ref(false)

  async function load() {
    loading.value = true
    try {
      list.value = await loadDict(dictType)
    } catch (e) {
    } finally {
      loading.value = false
    }
  }

  function getLabel(value: string | number | null | undefined): string {
    if (value == null || value === '') return '-'
    const item = list.value.find(d => String(d.dictValue) === String(value))
    return item ? item.dictLabel : String(value)
  }

  function getValue(label: string): string {
    const item = list.value.find(d => d.dictLabel === label)
    return item ? item.dictValue : label
  }

  load()

  return { list, loading, load, getLabel, getValue }
}
