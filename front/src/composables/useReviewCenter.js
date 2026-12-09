import { computed, getCurrentInstance, onMounted, ref } from 'vue'
import { resolveUploadUrl } from '@/utils/utils'
import { sanitizeHtml } from '@/utils/sanitize'

const statusTabs = [
  { value: 'PENDING', label: '待审核' },
  { value: 'APPROVED', label: '已通过' },
  { value: 'REJECTED', label: '已驳回' },
  { value: 'ALL', label: '全部' },
]

/**
 * 内容审核工作台：列表、统计、详情抽屉、审核动作。
 * 从 ReviewCenter.vue 拆出；依赖在 setup 时捕获实例，使用时再取 proxy。
 */
export function useReviewCenter() {
  const instance = getCurrentInstance()
  function dep(name) {
    return instance && instance.proxy ? instance.proxy[name] : undefined
  }

  const activeStatus = ref('PENDING')
  const keyword = ref('')
  const records = ref([])
  const summary = ref({ PENDING: 0, APPROVED: 0, REJECTED: 0 })
  const summaryLoading = ref(true)
  const loading = ref(false)
  const selected = ref(null)
  const drawerVisible = ref(false)
  const auditLogs = ref([])
  const logsLoading = ref(false)
  const reviewReason = ref('')
  const reviewing = ref(false)

  const summaryCards = computed(() => statusTabs.slice(0, 3))
  const selectedImages = computed(() =>
    String(selected.value?.meishizhaopian || '')
      .split(',')
      .filter(Boolean)
      .map(resolveUploadUrl),
  )
  const sanitizedDescription = computed(
    () => sanitizeHtml(selected.value?.meishijieshao) || '<p>暂无内容介绍。</p>',
  )

  function statusLabel(status) {
    return (
      {
        PENDING: '待审核',
        APPROVED: '已通过',
        REJECTED: '已驳回',
      }[status] ||
      status ||
      '未知'
    )
  }

  function buildPageUrl(status, limit = 100) {
    const params = new URLSearchParams({ page: '1', limit: String(limit) })
    if (status && status !== 'ALL') params.set('auditStatus', status)
    if (keyword.value.trim()) params.set('meishimingcheng', keyword.value.trim())
    return `meishijianshang/page?${params.toString()}`
  }

  async function loadSummary() {
    summaryLoading.value = true
    const statuses = ['PENDING', 'APPROVED', 'REJECTED']
    try {
      const results = await Promise.all(
        statuses.map(async (status) => {
          const { data } = await dep('$http')({ url: buildPageUrl(status, 1), method: 'get' })
          return [status, data?.data?.total || 0]
        }),
      )
      summary.value = Object.fromEntries(results)
    } catch {
      dep('$message').error('审核统计加载失败')
    } finally {
      summaryLoading.value = false
    }
  }

  let recordsVersion = 0
  let recordsAbort = null

  async function loadRecords() {
    // 与列表页相同的竞态双保险：版本号丢弃过期响应，AbortController 取消在途请求
    const version = ++recordsVersion
    if (recordsAbort) recordsAbort.abort()
    const controller = new AbortController()
    recordsAbort = controller
    loading.value = true
    try {
      const { data } = await dep('$http')({
        url: buildPageUrl(activeStatus.value),
        method: 'get',
        signal: controller.signal,
      })
      if (version !== recordsVersion) return
      if (data?.code === 0) records.value = data.data?.list || []
    } catch (err) {
      if (version !== recordsVersion || err?.name === 'AbortError') return
      dep('$message').error('审核列表加载失败')
    } finally {
      if (version === recordsVersion) loading.value = false
    }
  }

  async function loadAll() {
    await Promise.all([loadRecords(), loadSummary()])
  }

  function changeStatus(status) {
    activeStatus.value = status
    loadRecords()
  }

  let logsVersion = 0
  let logsAbort = null

  async function loadLogs(id) {
    const version = ++logsVersion
    if (logsAbort) logsAbort.abort()
    const controller = new AbortController()
    logsAbort = controller
    logsLoading.value = true
    try {
      const { data } = await dep('$http')({
        url: `meishijianshang/auditLogs/${id}`,
        method: 'get',
        signal: controller.signal,
      })
      if (version !== logsVersion) return
      auditLogs.value = data?.data || []
    } catch (err) {
      if (version !== logsVersion || err?.name === 'AbortError') return
      auditLogs.value = []
    } finally {
      if (version === logsVersion) logsLoading.value = false
    }
  }

  async function openReview(row) {
    selected.value = { ...row }
    reviewReason.value = ''
    drawerVisible.value = true
    await loadLogs(row.id)
  }

  async function review(action) {
    if (action === 'REJECT' && !reviewReason.value.trim()) {
      dep('$message').warning('驳回时必须填写审核意见')
      return
    }
    reviewing.value = true
    try {
      const { data } = await dep('$http')({
        url: 'meishijianshang/review',
        method: 'post',
        data: {
          id: selected.value.id,
          contentVersion: selected.value.contentVersion,
          action,
          reason: reviewReason.value,
        },
      })
      if (data?.code !== 0) {
        dep('$message').error(data?.msg || '审核失败')
        if (data?.code === 409) await loadAll()
        return
      }
      dep('$message').success(action === 'APPROVE' ? '已通过并发布' : '已驳回并退回修改')
      drawerVisible.value = false
      await loadAll()
    } catch {
      dep('$message').error('审核请求失败，请重试')
    } finally {
      reviewing.value = false
    }
  }

  onMounted(() => {
    loadAll()
  })

  return {
    statusTabs,
    activeStatus,
    keyword,
    records,
    summary,
    summaryLoading,
    loading,
    selected,
    drawerVisible,
    auditLogs,
    logsLoading,
    reviewReason,
    reviewing,
    summaryCards,
    selectedImages,
    sanitizedDescription,
    statusLabel,
    buildPageUrl,
    loadAll,
    loadSummary,
    loadRecords,
    changeStatus,
    loadLogs,
    openReview,
    review,
  }
}
