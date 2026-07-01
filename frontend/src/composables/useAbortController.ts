import { ref, computed, onUnmounted } from 'vue'

export function useAbortController() {
  const controller = ref(new AbortController())
  const signal = computed(() => controller.value.signal)

  onUnmounted(() => {
    controller.value.abort()
  })

  function resetController() {
    controller.value.abort()
    controller.value = new AbortController()
  }

  return {
    signal,
    reset: resetController,
  }
}