<template>
  <div class="home-comment">
    <header>
      <p class="eyebrow">FEEDBACK</p>
      <h3>最近留言</h3>
    </header>
    <ul v-if="list.length" class="list">
      <li v-for="(item, i) in list" :key="item.id || i" class="item">
        <div class="avatar">{{ avatarText(item.name) }}</div>
        <div class="body">
          <div class="meta">
            <span class="name">{{ item.name }}</span>
            <span class="time">{{ item.createTime }}</span>
          </div>
          <p class="content">{{ item.content }}</p>
        </div>
      </li>
    </ul>
    <p v-else class="empty">{{ loadFailed ? '留言加载失败，请稍后重试。' : '还没有留言。' }}</p>
  </div>
</template>
<script>
export default {
  data() {
    return { list: [], loadFailed: false }
  },
  mounted() {
    this.loadLatest()
  },
  methods: {
    avatarText(name) {
      return (name || '?').slice(0, 1).toUpperCase()
    },
    async loadLatest() {
      // 真实评论：按时间倒序取最近 5 条，不使用任何写死留言
      try {
        const { data } = await this.$http({
          url: 'discussmeishijianshang/list?page=1&limit=1000',
          method: 'get',
        })
        if (!data || data.code !== 0) {
          this.loadFailed = true
          return
        }
        const items = data.data?.list || []
        items.sort((a, b) => String(b.addtime || '').localeCompare(String(a.addtime || '')))
        this.list = items.slice(0, 5).map((item) => ({
          id: item.id,
          name: item.nickname || item.userid || '匿名用户',
          content: item.content || '',
          createTime: item.addtime || '',
        }))
      } catch {
        this.list = []
        this.loadFailed = true
      }
    },
  },
}
</script>
<style lang="scss" scoped>
.home-comment {
  background: #fff;
  border: 1px solid var(--rule);
  border-radius: var(--r-2);
  padding: 22px 24px;
  display: flex;
  flex-direction: column;
  gap: 12px;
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
.empty {
  margin: 0;
  color: var(--ink-mute);
  font-size: 14px;
}
.list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
}
.item {
  display: flex;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px solid var(--rule);
  &:last-child {
    border-bottom: 0;
  }
}
.avatar {
  flex: 0 0 36px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--paper-2);
  color: var(--ink-soft);
  font-family: var(--font-display);
  font-weight: 700;
  font-size: 14px;
}
.body {
  flex: 1;
  min-width: 0;
}
.meta {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 4px;
  .name {
    font-weight: 600;
    color: var(--ink);
    font-size: 14px;
  }
  .time {
    color: var(--ink-mute);
    font-size: 12px;
  }
}
.content {
  margin: 0;
  color: var(--ink-soft);
  font-size: 14px;
  line-height: 1.6;
}
</style>
