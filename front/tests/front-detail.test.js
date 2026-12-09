import { beforeEach, describe, expect, it, vi } from 'vitest'
import { shallowMount } from '@vue/test-utils'
import FrontDetail from '@/views/FrontDetail.vue'
import { authState } from '@/utils/authState'

const http = vi.fn()

function mountDetail() {
  authState.token = 'user-token'
  authState.adminName = '用户1'
  const message = {
    success: vi.fn(),
    warning: vi.fn(),
    error: vi.fn(),
  }
  const wrapper = shallowMount(FrontDetail, {
    global: {
      mocks: {
        $http: http,
        $storage: {
          get: (key) => (key === 'Token' ? 'user-token' : '用户1'),
        },
        $message: message,
        $route: { query: {} },
        $router: { push: vi.fn(), back: vi.fn() },
      },
    },
  })
  return { wrapper, message }
}

describe('food interactions', () => {
  beforeEach(() => {
    http.mockReset()
    http.mockResolvedValue({ data: { code: 0, data: { list: [] } } })
  })

  it('submits comments without a client-controlled user id', async () => {
    const { wrapper } = mountDetail()
    wrapper.vm.$route.query.id = '22'
    wrapper.vm.commentContent = '味道很好'

    wrapper.vm.submitComment()
    await Promise.resolve()

    expect(http).toHaveBeenCalledWith({
      url: 'discussmeishijianshang/save',
      method: 'post',
      data: { refid: '22', content: '味道很好' },
    })
  })

  it('submits collection ownership through the authenticated session', async () => {
    const { wrapper } = mountDetail()
    wrapper.vm.$route.query.id = '22'
    wrapper.vm.detailData = {
      id: 22,
      meishimingcheng: '牛肉面',
      meishizhaopian: '/api/upload/food.jpg',
    }

    // 后端 storeup/save 返回新建记录 id（R.ok().put("data", id)）
    http.mockResolvedValueOnce({ data: { code: 0, data: 1380000000797 } })

    await wrapper.vm.collect()

    expect(http).toHaveBeenCalledWith({
      url: 'storeup/save',
      method: 'post',
      data: {
        refid: '22',
        tablename: 'meishijianshang',
        name: '牛肉面',
        picture: '/api/upload/food.jpg',
      },
    })
    expect(wrapper.vm.isCollected).toBe(true)
    expect(wrapper.vm.collectId).toBe(1380000000797)
    expect(wrapper.vm.actionLoading).toBe(false)
  })

  it('cancels collection with the id returned by save', async () => {
    const { wrapper, message } = mountDetail()
    wrapper.vm.isCollected = true
    wrapper.vm.collectId = 1380000000797

    await wrapper.vm.collect()

    expect(http).toHaveBeenCalledWith({
      url: 'storeup/delete',
      method: 'post',
      data: [1380000000797],
    })
    expect(wrapper.vm.collectId).toBe(null)
    expect(wrapper.vm.isCollected).toBe(false)
    expect(message.success).toHaveBeenCalled()
  })

  it('rolls back the optimistic collection state when saving fails', async () => {
    const { wrapper, message } = mountDetail()
    wrapper.vm.$route.query.id = '22'
    wrapper.vm.detailData = {
      id: 22,
      meishimingcheng: '牛肉面',
      meishizhaopian: '/api/upload/food.jpg',
    }
    http.mockRejectedValueOnce(new Error('网络异常'))

    const saved = await wrapper.vm.collect()

    expect(saved).toBe(false)
    expect(wrapper.vm.isCollected).toBe(false)
    expect(wrapper.vm.actionLoading).toBe(false)
    expect(message.error).toHaveBeenCalledWith('网络异常')
  })

  it('adds the food author instead of the current user', async () => {
    const { wrapper } = mountDetail()
    wrapper.vm.$route.query.id = '22'
    wrapper.vm.detailData = {
      id: 22,
      yonghuming: '用户2',
      xingming: '周砚礼',
    }

    await wrapper.vm.addFriend()

    expect(http).toHaveBeenCalledWith({
      url: 'wodehaoyou/save',
      method: 'post',
      data: expect.objectContaining({
        yonghuming: '用户2',
        xingming: '周砚礼',
      }),
    })
  })

  it('labels the back link from the returnTo source', async () => {
    const cases = [
      ['/front/meishijianshang?category=日式料理&page=2&view=list', '返回列表'],
      ['/front?view=list', '返回发现'],
      ['/front', '返回发现'],
      ['/front/storeup', '返回收藏'],
    ]
    for (const [returnTo, label] of cases) {
      const { wrapper } = mountDetail()
      wrapper.vm.$route.query.returnTo = returnTo
      expect(wrapper.vm.backLabel).toBe(label)
      expect(wrapper.vm.backTarget()).toBe(returnTo)
    }
  })

  it('falls back to the same-category list without a returnTo', async () => {
    const { wrapper } = mountDetail()
    wrapper.vm.detailData = { id: 22, meishileibie: '日式料理' }

    expect(wrapper.vm.backLabel).toBe('返回列表')
    expect(wrapper.vm.backTarget()).toEqual({
      path: '/front/meishijianshang',
      query: { category: '日式料理' },
    })

    wrapper.vm.goBack()
    expect(wrapper.vm.$router.push).toHaveBeenCalledWith({
      path: '/front/meishijianshang',
      query: { category: '日式料理' },
    })
    expect(wrapper.vm.$router.back).not.toHaveBeenCalled()
  })

  it('falls back to the plain list when neither source nor category exists', async () => {
    const { wrapper } = mountDetail()
    wrapper.vm.detailData = { id: 22 }

    wrapper.vm.goBack()
    expect(wrapper.vm.$router.push).toHaveBeenCalledWith('/front/meishijianshang')
  })

  it('rejects external or self-referential returnTo values', async () => {
    for (const returnTo of [
      'https://evil.example/phish',
      '//evil.example/front/',
      '/front/meishijianshang/detail?id=9',
    ]) {
      const { wrapper } = mountDetail()
      wrapper.vm.$route.query.returnTo = returnTo
      wrapper.vm.detailData = { id: 22, meishileibie: '甜品' }

      expect(wrapper.vm.backTarget()).toEqual({
        path: '/front/meishijianshang',
        query: { category: '甜品' },
      })
    }
  })

  it('uses real history back when a known source and in-app history exist', async () => {
    const { wrapper } = mountDetail()
    wrapper.vm.$route.query.returnTo = '/front/meishijianshang?view=list'
    window.history.replaceState({ position: 3 }, '')
    try {
      wrapper.vm.goBack()
      expect(wrapper.vm.$router.back).toHaveBeenCalledTimes(1)
      expect(wrapper.vm.$router.push).not.toHaveBeenCalled()
    } finally {
      window.history.replaceState(null, '')
    }
  })

  it('rejects adding the current user as a friend', async () => {
    const { wrapper, message } = mountDetail()
    wrapper.vm.$route.query.id = '22'
    wrapper.vm.detailData = {
      id: 22,
      yonghuming: '用户1',
      xingming: '用户1',
    }

    await wrapper.vm.addFriend()

    expect(http).not.toHaveBeenCalled()
    expect(message.warning).toHaveBeenCalledWith('不能添加自己为好友')
  })
})
