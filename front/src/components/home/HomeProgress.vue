<template>
  <div class="home-progress">
    <header>
      <p class="eyebrow">PROGRESS</p>
      <h3>内容覆盖</h3>
    </header>
    <div v-for="item in items" :key="item.label" class="row">
      <div class="row-head">
        <span class="label">{{ item.label }}</span>
        <span class="value">{{ item.percent }}%</span>
      </div>
      <div class="bar">
        <div class="bar-fill" :style="{ width: item.percent + '%', background: item.color }"></div>
      </div>
      <p class="row-tip">{{ item.tip }}</p>
    </div>
  </div>
</template>
<script>
export default {
  data() {
    return {
      items: [
        { label: '已通过审核', percent: 0, color: '#d6502c', tip: '加载中…' },
        { label: '有照片的内容', percent: 0, color: '#4a443f', tip: '加载中…' },
        { label: '有评论的内容', percent: 0, color: '#b07a18', tip: '加载中…' },
      ],
    }
  },
  mounted() {
    this.loadRealRatios()
  },
  methods: {
    async fetchList(url) {
      try {
        const { data } = await this.$http({ url, method: 'get' })
        return data && data.code === 0 ? data.data?.list || [] : null
      } catch {
        return null
      }
    },
    async loadRealRatios() {
      // 真实占比：分母为美食总量，分子由同一批列表数据计算，不使用写死百分比
      const [foods, comments] = await Promise.all([
        this.fetchList('meishijianshang/list?page=1&limit=1000'),
        this.fetchList('discussmeishijianshang/list?page=1&limit=1000'),
      ])
      if (foods === null || comments === null) {
        this.items = this.items.map((item) => ({ ...item, tip: '加载失败，显示为 0' }))
        return
      }
      const total = foods.length
      if (!total) {
        this.items = this.items.map((item) => ({ ...item, tip: '暂无数据' }))
        return
      }
      const ratio = (n) => Math.round((n / total) * 100)
      const withPhoto = foods.filter((f) => f.meishizhaopian).length
      const approved = foods.filter((f) => !f.auditStatus || f.auditStatus === 'APPROVED').length
      const commentedIds = new Set(comments.map((c) => String(c.refid)))
      const withComments = foods.filter((f) => commentedIds.has(String(f.id))).length
      this.items = [
        {
          label: '已通过审核',
          percent: ratio(approved),
          color: '#d6502c',
          tip: `${approved} / ${total} 条`,
        },
        {
          label: '有照片的内容',
          percent: ratio(withPhoto),
          color: '#4a443f',
          tip: `${withPhoto} / ${total} 条`,
        },
        {
          label: '有评论的内容',
          percent: ratio(withComments),
          color: '#b07a18',
          tip: `${withComments} / ${total} 条`,
        },
      ]
    },
  },
}
</script>
<style lang="scss" scoped>
.home-progress {
  background: #fff;
  border: 1px solid var(--rule);
  border-radius: var(--r-2);
  padding: 22px 24px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  height: 360px;
  header {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }
  .eyebrow {
    margin: 0;
    font-family: var(--font-display);
    font-size: 11px;
    font-weight: 600;
    letter-spacing: 0.18em;
    text-transform: uppercase;
    color: var(--ink-soft);
  }
  h3 {
    margin: 0;
    font-family: var(--font-display);
    font-weight: 600;
    font-size: 18px;
    color: var(--ink);
  }
}
.row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.row-head {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.label {
  font-size: 14px;
  color: var(--ink-soft);
  font-weight: 500;
}
.value {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
  color: var(--ink);
}
.bar {
  height: 8px;
  border-radius: 999px;
  background: var(--paper-2);
  overflow: hidden;
}
.bar-fill {
  height: 100%;
  border-radius: 999px;
  transition: width 0.5s ease;
}
.row-tip {
  margin: 0;
  font-size: 12px;
  color: var(--ink-mute);
}
</style>
