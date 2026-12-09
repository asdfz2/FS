import { beforeEach, describe, expect, it, vi } from 'vitest'
import { defineComponent } from 'vue'
import { flushPromises, mount, shallowMount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'

vi.mock('@/utils/http', () => ({ default: vi.fn() }))

import http from '@/utils/http'
import FileUpload from '@/components/common/FileUpload.vue'
import AdminCrudPage from '@/components/admin/AdminCrudPage.vue'
import { useReviewCenter } from '@/composables/useReviewCenter'

const flush = async () => {
  await flushPromises()
  await flushPromises()
}

describe('FileUpload before-upload validation', () => {
  function mountUpload() {
    const message = { error: vi.fn() }
    const wrapper = shallowMount(FileUpload, {
      props: { action: 'file/upload', limit: 3, multiple: false, fileUrls: '' },
      global: { mocks: { $message: message } },
    })
    return { wrapper, message }
  }

  it('rejects non-image types with a message', () => {
    const { wrapper, message } = mountUpload()
    expect(wrapper.vm.handleBeforeUpload({ type: 'text/plain', size: 1024 })).toBe(false)
    expect(message.error).toHaveBeenCalled()
  })

  it('rejects images over 5MB', () => {
    const { wrapper, message } = mountUpload()
    expect(wrapper.vm.handleBeforeUpload({ type: 'image/png', size: 6 * 1024 * 1024 })).toBe(false)
    expect(message.error).toHaveBeenCalled()
  })

  it('accepts small jpeg images', () => {
    const { wrapper } = mountUpload()
    expect(wrapper.vm.handleBeforeUpload({ type: 'image/jpeg', size: 1024 })).toBe(true)
  })
})

describe('AdminCrudPage schema-driven list', () => {
  beforeEach(() => {
    http.mockReset()
  })

  it('loads rows from the schema endpoint and renders them', async () => {
    http.mockResolvedValue({
      data: { code: 0, data: { list: [{ id: 1, yonghuming: '用户1' }], total: 1 } },
    })
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [{ path: '/:pathMatch(.*)*', component: defineComponent({ template: '<div />' }) }],
    })
    await router.push('/yonghu')
    const schema = {
      endpoint: 'yonghu',
      eyebrow: 'USERS',
      title: '用户管理',
      lead: '测试',
      search: [{ prop: 'yonghuming', label: '用户名' }],
      columns: [{ prop: 'yonghuming', label: '用户名', minWidth: 120 }],
      fields: [{ prop: 'yonghuming', label: '用户名' }],
    }
    const wrapper = mount(AdminCrudPage, {
      props: { schema },
      global: { plugins: [router] },
    })
    await flush()
    expect(http).toHaveBeenCalledWith(
      expect.objectContaining({
        url: 'yonghu/page',
        method: 'get',
        params: expect.objectContaining({ page: 1, limit: 10 }),
      }),
    )
    expect(wrapper.text()).toContain('用户1')
  })
})

describe('useReviewCenter race guard', () => {
  function createDeferredHttp() {
    const pending = []
    const fn = vi.fn(
      (config) =>
        new Promise((resolve) => {
          pending.push({ config, resolve })
        }),
    )
    return { fn, pending }
  }

  it('slow earlier response does not overwrite a newer tab', async () => {
    const { fn: httpMock, pending } = createDeferredHttp()
    const message = { error: vi.fn(), warning: vi.fn(), success: vi.fn() }
    const Harness = defineComponent({
      template: '<div />',
      setup() {
        return useReviewCenter()
      },
    })
    const wrapper = mount(Harness, {
      global: { mocks: { $http: httpMock, $message: message } },
    })
    // onMounted loadAll：1 个列表请求(limit=100) + 3 个统计请求(limit=1)
    await flush()
    const pageOf = (url) => pending.filter((p) => p.config.url === url)
    const statsPending = pending.filter((p) => p.config.url.includes('limit=1'))
    statsPending.forEach((p) => p.resolve({ data: { code: 0, data: { total: 0, list: [] } } }))
    pageOf(pending[0].config.url).forEach((p) =>
      p.resolve({ data: { code: 0, data: { total: 0, list: [] } } }),
    )
    await flush()

    wrapper.vm.changeStatus('APPROVED')
    const approvedCall = pending[pending.length - 1]
    wrapper.vm.changeStatus('REJECTED')
    const rejectedCall = pending[pending.length - 1]
    // 上一请求应已被取消
    expect(approvedCall.config.signal.aborted).toBe(true)

    // 新 tab 先返回
    rejectedCall.resolve({
      data: { code: 0, data: { total: 1, list: [{ id: 2, meishimingcheng: '新列表' }] } },
    })
    await flush()
    expect(wrapper.vm.records.map((r) => r.meishimingcheng)).toEqual(['新列表'])

    // 旧 tab 后返回（已取消的 axios 在真实环境直接 reject，这里模拟忽略 signal 的晚响应）也不应覆盖
    approvedCall.resolve({
      data: { code: 0, data: { total: 1, list: [{ id: 1, meishimingcheng: '旧列表' }] } },
    })
    await flush()
    expect(wrapper.vm.records.map((r) => r.meishimingcheng)).toEqual(['新列表'])
  })
})
