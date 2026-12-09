<template>
  <button
    v-if="mobileOpen"
    type="button"
    class="nav-backdrop"
    aria-label="关闭导航菜单"
    @click="mobileOpen = false"
  ></button>
  <aside class="admin-aside" :class="{ 'is-open': mobileOpen }" aria-label="后台导航">
    <p class="aside-eyebrow">NAVIGATION</p>
    <nav>
      <button
        type="button"
        class="menu-item"
        :class="{ 'is-active': $route.path === '/index' }"
        @click="go('/index')"
      >
        <span class="bar" aria-hidden="true"></span>
        <span class="label">工作台</span>
      </button>

      <button
        v-for="item in menuItems"
        :key="item.path"
        type="button"
        class="menu-item"
        :class="{ 'is-active': $route.path === item.path }"
        @click="go(item.path)"
      >
        <span class="bar" aria-hidden="true"></span>
        <span class="label">{{ item.label }}</span>
      </button>
    </nav>
  </aside>
</template>

<script>
import menu from '@/utils/menu'
import storage from '@/utils/storage'

export default {
  data() {
    return { mobileOpen: false }
  },
  watch: {
    '$route.path'() {
      this.mobileOpen = false
    },
  },
  mounted() {
    this.onNavToggle = (event) => {
      this.mobileOpen = Boolean(event.detail && event.detail.open)
    }
    window.addEventListener('admin-nav-toggle', this.onNavToggle)
  },
  beforeUnmount() {
    window.removeEventListener('admin-nav-toggle', this.onNavToggle)
  },
  computed: {
    menuItems() {
      const role = storage.get('role')
      const roleMenu = menu.list().find((item) => item.roleName === role)
      return (roleMenu?.backMenu || [])
        .map((group) => {
          const child = group.child?.[0]
          return { label: group.menu, path: child ? `/${child.tableName}` : '' }
        })
        .filter((item) => item.path)
    },
  },
  methods: {
    go(path) {
      this.mobileOpen = false
      if (path && this.$route.path !== path) this.$router.push(path)
    },
  },
}
</script>

<style lang="scss" scoped>
.admin-aside {
  flex: 0 0 240px;
  min-height: calc(100vh - 64px);
  padding: 32px 18px 48px;
  background: var(--paper);
  border-right: 1px solid var(--rule);
  overflow-y: auto;
  position: sticky;
  top: 64px;
  align-self: flex-start;
}

.aside-eyebrow {
  margin: 0 12px 14px;
  font-family: var(--font-display);
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.24em;
  text-transform: uppercase;
  color: var(--ink-mute);
}

nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.menu-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 0;
  padding: 12px 14px;
  background: transparent;
  border: 0;
  border-radius: var(--r-1);
  color: var(--ink-soft);
  font-family: var(--font-body);
  font-size: 14px;
  font-weight: 500;
  text-align: left;
  cursor: pointer;
  transition:
    background-color 0.15s ease,
    color 0.15s ease;
  overflow: hidden;
}
.menu-item .bar {
  display: inline-block;
  width: 2px;
  height: 18px;
  margin-right: 12px;
  background: transparent;
  border-radius: 2px;
  transition: background-color 0.15s ease;
}
.menu-item:hover {
  color: var(--ink);
  background: var(--paper-2);
}
.menu-item.is-active {
  color: var(--ink);
  background: var(--paper-2);
  font-weight: 600;
}
.menu-item.is-active .bar {
  background: var(--accent);
}

.nav-backdrop {
  display: none;
}

@media (max-width: 860px) {
  .nav-backdrop {
    display: block;
    position: fixed;
    inset: 64px 0 0 0;
    z-index: 39;
    background: rgba(22, 20, 19, 0.45);
    border: 0;
    cursor: pointer;
  }
  .admin-aside {
    position: fixed;
    top: 64px;
    left: 0;
    bottom: 0;
    z-index: 40;
    width: 240px;
    min-height: 0;
    transform: translateX(-100%);
    transition: transform 0.2s ease;
    box-shadow: var(--shadow-2);
  }
  .admin-aside.is-open {
    transform: translateX(0);
  }
}
</style>
