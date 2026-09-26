import { ref } from 'vue'
import { defineStore } from 'pinia'

import { loadStudentPortal } from '../services/student-service'
import type { StudentPortalSnapshot } from '../types/student'

export const usePortalStore = defineStore('student-portal', () => {
  const snapshot = ref<StudentPortalSnapshot | null>(null)
  const isLoading = ref(false)
  const errorMessage = ref('')

  async function load(force = false): Promise<void> {
    if (snapshot.value && !force) return
    isLoading.value = true
    errorMessage.value = ''
    try {
      snapshot.value = await loadStudentPortal()
    } catch (error: unknown) {
      errorMessage.value = error instanceof Error ? error.message : '数据加载失败，请稍后重试'
    } finally {
      isLoading.value = false
    }
  }

  return { snapshot, isLoading, errorMessage, load }
})
