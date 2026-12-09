import { computed, getCurrentInstance, onMounted, ref, watch } from 'vue'
import { resolveUploadUrl } from '@/utils/utils'
import { sanitizeHtml } from '@/utils/sanitize'
import { formatRelative } from '@/utils/formatRelative'
import { c } from '@/utils/copy'
import { authState, isLoggedIn } from '@/utils/authState'

/**
 * 美食详情页的加载、收藏、点赞、评论、好友交互。
 * 从 FrontDetail.vue 拆出，降低单文件体积；ctx 为组件代理，
 * 依赖在使用时从组件代理取（setup 阶段 mocks 尚未注入，不能提前捕获）。
 */
export function useFoodDetail() {
  // setup 时捕获实例引用；mocks 在 mount 后才挂到 proxy 上，不能提前取值
  const instance = getCurrentInstance()
  function dep(name) {
    return instance && instance.proxy ? instance.proxy[name] : undefined
  }

  const detailData = ref({})
  const pageLoading = ref(true)
  const loadError = ref(false)
  // 登录态走全局响应式单例，不再在 onMounted 里一次性读 localStorage
  const isLogin = isLoggedIn
  const isThumb = ref(false)
  const isCrazy = ref(false)
  const isCollected = ref(false)
  const isFriend = ref(false)
  const actionLoading = ref(false)
  const commentContent = ref('')
  const commentSubmitting = ref(false)
  const commentList = ref([])
  const commentLoadError = ref(false)
  const collectId = ref(null)

  const sanitizedIntro = computed(
    () => sanitizeHtml(detailData.value.meishijieshao) || '<p>暂无介绍</p>',
  )
  const firstImage = computed(() => {
    const picture = detailData.value.meishizhaopian
    return resolveUploadUrl(picture ? picture.split(',')[0] : '')
  })
  const notFoundTitle = computed(() => '内容走丢了')
  const notFoundSub = computed(() => c('error.notFound'))
  const toastLogin = computed(() => c('toast.loginToAct'))
  const isOwnPost = computed(() =>
    Boolean(detailData.value.yonghuming && detailData.value.yonghuming === authState.adminName),
  )

  function getDetail() {
    pageLoading.value = true
    loadError.value = false
    return dep('$http')({ url: `meishijianshang/info/${dep('$route').query.id}`, method: 'get' })
      .then(({ data }) => {
        if (data && data.code === 0 && data.data) detailData.value = data.data
        else loadError.value = true
      })
      .catch(() => {
        loadError.value = true
      })
      .finally(() => {
        pageLoading.value = false
      })
  }

  function reload() {
    if (!dep('$route').query.id) return
    getDetail()
    getComment()
  }

  function getComment() {
    commentLoadError.value = false
    return dep('$http')({
      url: `discussmeishijianshang/list?page=1&limit=100&refid=${dep('$route').query.id}`,
      method: 'get',
    })
      .then(({ data }) => {
        if (data && data.code === 0) {
          commentList.value = data.data.list || []
        } else {
          commentLoadError.value = true
        }
      })
      .catch(() => {
        commentLoadError.value = true
      })
  }

  function checkCollect() {
    return dep('$http')({
      url: `storeup/list?page=1&limit=1&refid=${dep('$route').query.id}&tablename=meishijianshang`,
      method: 'get',
    })
      .then(({ data }) => {
        if (data && data.code === 0 && data.data.list && data.data.list.length > 0) {
          isCollected.value = true
          collectId.value = data.data.list[0].id
        }
      })
      .catch(() => {})
  }

  function runAction(request) {
    actionLoading.value = true
    return request().finally(() => {
      actionLoading.value = false
    })
  }

  function thumbUp() {
    return runAction(() =>
      dep('$http')({
        url: `meishijianshang/thumbsup/${dep('$route').query.id}?type=1`,
        method: 'get',
      }),
    ).then(({ data }) => {
      if (data && data.code === 0 && !isThumb.value) {
        isThumb.value = true
        detailData.value.thumbsupnum = (detailData.value.thumbsupnum || 0) + 1
        dep('$message').success(c('toast.thumbOk'))
      } else if (data && data.code !== 0) {
        dep('$message').warning(data.msg || '点赞失败')
      }
    })
  }

  function crazy() {
    return runAction(() =>
      dep('$http')({
        url: `meishijianshang/thumbsup/${dep('$route').query.id}?type=2`,
        method: 'get',
      }),
    ).then(({ data }) => {
      if (data && data.code === 0 && !isCrazy.value) {
        isCrazy.value = true
        detailData.value.crazilynum = (detailData.value.crazilynum || 0) + 1
      } else if (data && data.code !== 0) {
        dep('$message').warning(data.msg || '操作失败')
      }
    })
  }

  async function collect() {
    if (!isLogin.value || actionLoading.value) return false

    const wasCollected = isCollected.value
    const previousCollectId = collectId.value
    isCollected.value = !wasCollected
    if (wasCollected) collectId.value = null
    actionLoading.value = true

    try {
      const request = wasCollected
        ? dep('$http')({ url: 'storeup/delete', method: 'post', data: [previousCollectId] })
        : dep('$http')({
            url: 'storeup/save',
            method: 'post',
            data: {
              refid: dep('$route').query.id,
              tablename: 'meishijianshang',
              name: detailData.value.meishimingcheng,
              picture: detailData.value.meishizhaopian,
            },
          })

      const { data } = await request
      if (!data || data.code !== 0) throw new Error(data?.msg || '收藏操作失败')

      if (wasCollected) {
        collectId.value = null
        dep('$message').success(c('toast.uncollectOk'))
      } else {
        collectId.value = data.data
        dep('$message').success(c('toast.collectOk'))
      }
      return true
    } catch (error) {
      isCollected.value = wasCollected
      collectId.value = previousCollectId
      dep('$message').error(error?.message || '收藏操作失败，请重试')
      return false
    } finally {
      actionLoading.value = false
    }
  }

  function checkFriend() {
    const yonghuming = detailData.value.yonghuming
    if (!yonghuming) return Promise.resolve()
    return dep('$http')({
      url: `wodehaoyou/list?page=1&limit=1&yonghuming=${encodeURIComponent(yonghuming)}`,
      method: 'get',
    })
      .then(({ data }) => {
        if (data && data.code === 0 && data.data.list && data.data.list.length > 0)
          isFriend.value = true
      })
      .catch(() => {})
  }

  function goLogin() {
    dep('$router').push({ path: '/login', query: { redirect: dep('$route').fullPath } })
  }

  function addFriend() {
    if (!isLogin.value) return goLogin()
    const yonghuming = detailData.value.yonghuming
    if (!yonghuming) {
      dep('$message').warning('无法确定这位分享者')
      return
    }
    if (isOwnPost.value) {
      dep('$message').warning('不能添加自己为好友')
      return
    }
    if (isFriend.value) return
    return runAction(() =>
      dep('$http')({
        url: 'wodehaoyou/save',
        method: 'post',
        data: {
          yonghuming,
          xingming: detailData.value.xingming || yonghuming,
          tianjiashijian: new Date().toISOString().slice(0, 19).replace('T', ' '),
        },
      }),
    ).then(({ data }) => {
      if (data && data.code === 0) {
        isFriend.value = true
        dep('$message').success(c('toast.friendOk'))
      } else {
        dep('$message').error(data?.msg || '添加好友失败')
      }
    })
  }

  function submitComment() {
    const content = commentContent.value.trim()
    if (!content) return dep('$message').warning(c('toast.commentEmpty'))
    commentSubmitting.value = true
    return dep('$http')({
      url: 'discussmeishijianshang/save',
      method: 'post',
      data: { refid: dep('$route').query.id, content },
    })
      .then(({ data }) => {
        if (data && data.code === 0) {
          dep('$message').success('评论成功')
          commentContent.value = ''
          getComment()
        } else {
          dep('$message').warning((data && data.msg) || '评论发送失败')
        }
      })
      .finally(() => {
        commentSubmitting.value = false
      })
  }

  function validReturnTo(value) {
    return (
      typeof value === 'string' &&
      (value === '/front' || value.startsWith('/front/') || value.startsWith('/front?')) &&
      !value.includes('/detail')
    )
  }

  // 页内返回的目标：来源页优先（带筛选/页码的完整路径），无来源（直达/刷新/外链）时回同类列表
  function backTarget() {
    const returnTo = dep('$route')?.query?.returnTo
    if (validReturnTo(returnTo)) {
      return returnTo
    }
    const category = detailData.value.meishileibie
    return category
      ? { path: '/front/meishijianshang', query: { category } }
      : '/front/meishijianshang'
  }

  const backLabel = computed(() => {
    const returnTo = dep('$route')?.query?.returnTo
    const target = typeof returnTo === 'string' ? returnTo : ''
    if (target.startsWith('/front/storeup')) return '返回收藏'
    if (/^\/front(\?|$)/.test(target)) return '返回发现'
    return '返回列表'
  })

  function goBack() {
    // 已知来源且确有站内历史时真返回：保住前进栈，上一条历史即来源页；
    // 无来源（直达/外链，浏览器历史里可能混着 app 外的起始条目）一律 push 目标，永不试图离站
    const position = typeof window !== 'undefined' ? window.history?.state?.position : undefined
    const returnTo = dep('$route')?.query?.returnTo
    if (
      validReturnTo(returnTo) &&
      typeof position === 'number' &&
      position > 0 &&
      dep('$router')?.back
    ) {
      dep('$router').back()
      return
    }
    dep('$router').push(backTarget())
  }

  function avatarText(item) {
    const name = item.nickname || item.userid || '用'
    return String(name).slice(0, 1).toUpperCase()
  }

  function formatPrice(value) {
    const price = Number(value || 0)
    return Number.isFinite(price) ? price.toFixed(2) : '0.00'
  }

  function loadForCurrentId() {
    detailData.value = {}
    isThumb.value = false
    isCrazy.value = false
    isCollected.value = false
    isFriend.value = false
    collectId.value = null
    commentContent.value = ''
    commentList.value = []
    loadError.value = false
    if (dep('$route').query.id) {
      getDetail().then(() => {
        if (isLogin.value) {
          checkCollect()
          checkFriend()
        }
      })
      getComment()
    } else {
      pageLoading.value = false
    }
  }

  onMounted(loadForCurrentId)

  // 同路由换 id（如详情跳详情）时组件复用，必须重新拉取而不是沿用旧详情
  watch(
    () => dep('$route')?.query?.id,
    (newId, oldId) => {
      if (newId && newId !== oldId) loadForCurrentId()
    },
  )

  return {
    detailData,
    pageLoading,
    loadError,
    isLogin,
    isThumb,
    isCrazy,
    isCollected,
    isFriend,
    actionLoading,
    commentContent,
    commentSubmitting,
    commentList,
    commentLoadError,
    collectId,
    sanitizedIntro,
    firstImage,
    notFoundTitle,
    notFoundSub,
    toastLogin,
    isOwnPost,
    backLabel,
    backTarget,
    formatRelative,
    getDetail,
    reload,
    getComment,
    checkCollect,
    thumbUp,
    crazy,
    collect,
    checkFriend,
    addFriend,
    runAction,
    submitComment,
    goLogin,
    goBack,
    avatarText,
    formatPrice,
  }
}
