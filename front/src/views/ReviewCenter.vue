<template>
  <section class="review-center">
    <header class="review-heading">
      <div>
        <p class="eyebrow">MODERATION</p>
        <h1>内容审核</h1>
        <p class="lead">核对投稿内容、通过或驳回，并保留每次审核记录。</p>
      </div>
      <button class="refresh-button" type="button" :disabled="loading" @click="loadAll">
        {{ loading ? '刷新中…' : '刷新数据' }}
      </button>
    </header>

    <div class="summary-grid">
      <article v-for="item in summaryCards" :key="item.value" class="summary-card">
        <span>{{ item.label }}</span>
        <strong>{{ summaryLoading ? '—' : summary[item.value] || 0 }}</strong>
      </article>
    </div>

    <section class="review-panel">
      <div class="toolbar">
        <div class="status-tabs" role="tablist" aria-label="审核状态">
          <button
            v-for="tab in statusTabs"
            :key="tab.value"
            type="button"
            role="tab"
            :aria-selected="activeStatus === tab.value"
            :class="{ 'is-active': activeStatus === tab.value }"
            @click="changeStatus(tab.value)"
          >
            {{ tab.label }}
          </button>
        </div>
        <div class="search-box">
          <input
            v-model="keyword"
            type="search"
            placeholder="搜索美食名称"
            aria-label="搜索美食名称"
            @keyup.enter="loadRecords"
          />
          <button type="button" @click="loadRecords">搜索</button>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="records"
        row-key="id"
        class="review-table"
        empty-text="当前筛选条件下没有投稿"
      >
        <el-table-column prop="meishimingcheng" label="内容" min-width="180">
          <template #default="{ row }">
            <div class="content-cell">
              <strong>{{ row.meishimingcheng }}</strong>
              <span
                >{{ row.meishileibie || '未分类' }} ·
                {{ row.shangpusuozaidi || '未填写位置' }}</span
              >
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="yonghuming" label="投稿人" width="120" />
        <el-table-column prop="contentVersion" label="版本" width="80">
          <template #default="{ row }">v{{ row.contentVersion || 1 }}</template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" min-width="170" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span class="status-tag" :class="`is-${row.auditStatus?.toLowerCase()}`">
              {{ statusLabel(row.auditStatus) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <button class="row-button" type="button" @click="openReview(row)">
              {{ row.auditStatus === 'PENDING' ? '开始审核' : '查看详情' }}
            </button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-drawer
      v-model="drawerVisible"
      title="投稿审核详情"
      size="620px"
      destroy-on-close
      @closed="selected = null"
    >
      <div v-if="selected" class="review-drawer">
        <div class="drawer-title">
          <div>
            <p class="drawer-eyebrow">{{ selected.meishileibie || '未分类' }}</p>
            <h2>{{ selected.meishimingcheng }}</h2>
          </div>
          <span class="status-tag" :class="`is-${selected.auditStatus?.toLowerCase()}`">
            {{ statusLabel(selected.auditStatus) }}
          </span>
        </div>

        <dl class="meta-grid">
          <div>
            <dt>投稿人</dt>
            <dd>{{ selected.yonghuming || '未知' }}</dd>
          </div>
          <div>
            <dt>版本</dt>
            <dd>v{{ selected.contentVersion || 1 }}</dd>
          </div>
          <div>
            <dt>价格</dt>
            <dd>¥{{ selected.shangpinjiage || '未填写' }}</dd>
          </div>
          <div>
            <dt>推荐指数</dt>
            <dd>{{ selected.tuijianzhishu ? selected.tuijianzhishu + '星' : '未填写' }}</dd>
          </div>
          <div>
            <dt>位置</dt>
            <dd>{{ selected.shangpusuozaidi || '未填写' }}</dd>
          </div>
          <div>
            <dt>提交时间</dt>
            <dd>{{ selected.submitTime || '未知' }}</dd>
          </div>
        </dl>

        <section class="content-section">
          <h3>内容预览</h3>
          <div class="preview-images">
            <el-image
              v-for="image in selectedImages"
              :key="image"
              :src="image"
              :alt="selected.meishimingcheng || '待审内容图片'"
              fit="cover"
              lazy
              :preview-src-list="selectedImages"
            />
          </div>
          <!-- eslint-disable-next-line vue/no-v-html -- 已经过 sanitizeHtml 白名单净化 -->
          <div class="rich-preview" v-html="sanitizedDescription"></div>
        </section>

        <section class="content-section">
          <h3>审核记录</h3>
          <div v-if="logsLoading" class="muted">正在加载审核记录…</div>
          <ol v-else-if="auditLogs.length" class="audit-timeline">
            <li v-for="log in auditLogs" :key="log.id">
              <span class="timeline-dot" aria-hidden="true"></span>
              <div>
                <strong>{{ statusLabel(log.action) }}</strong>
                <p>{{ log.operator }} · {{ log.createdAt }} · v{{ log.contentVersion }}</p>
                <blockquote v-if="log.reason">{{ log.reason }}</blockquote>
              </div>
            </li>
          </ol>
          <p v-else class="muted">尚无审核记录。</p>
        </section>

        <section v-if="selected.auditStatus === 'PENDING'" class="review-actions">
          <label for="review-reason">审核意见</label>
          <textarea
            id="review-reason"
            v-model="reviewReason"
            rows="4"
            maxlength="500"
            placeholder="通过时可留空；驳回时必须说明可执行的修改建议。"
          ></textarea>
          <div class="action-row">
            <button
              class="approve-button"
              type="button"
              :disabled="reviewing"
              @click="review('APPROVE')"
            >
              通过并发布
            </button>
            <button
              class="reject-button"
              type="button"
              :disabled="reviewing"
              @click="review('REJECT')"
            >
              驳回并退回修改
            </button>
          </div>
        </section>
      </div>
    </el-drawer>
  </section>
</template>

<script setup>
import { useReviewCenter } from '@/composables/useReviewCenter'

const {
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
  loadAll,
  loadRecords,
  changeStatus,
  openReview,
  review,
} = useReviewCenter()
</script>

<style lang="scss" scoped src="./ReviewCenter.scss"></style>
