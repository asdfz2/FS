<template>
  <PageShell>
    <div v-if="pageLoading" class="detail-loading">
      <div class="loading-title"></div>
      <div class="loading-grid">
        <div class="loading-image"></div>
        <div class="loading-side">
          <div class="line" style="width: 90%"></div>
          <div class="line" style="width: 72%"></div>
          <div class="line" style="width: 48%"></div>
        </div>
      </div>
    </div>

    <el-result
      v-else-if="loadError || !detailData.id"
      icon="warning"
      :title="notFoundTitle"
      :sub-title="notFoundSub"
    >
      <template #extra>
        <button class="btn-text" @click="goBack">{{ backLabel }}</button>
        <button class="btn-primary" @click="reload">重试</button>
      </template>
    </el-result>

    <article v-else class="detail-article">
      <header class="detail-header">
        <button type="button" class="back-link" @click="goBack">
          <ui-icon name="arrow_left" :size="14" />
          {{ backLabel }}
        </button>
        <p class="eyebrow">
          <span class="dot" aria-hidden="true"></span>
          DETAIL · {{ detailData.meishileibie || '美食' }}
        </p>
        <h1 class="detail-title">{{ detailData.meishimingcheng }}</h1>
        <p class="detail-meta">
          <span>{{ detailData.yonghuming || '匿名' }}</span>
          <span class="dot" aria-hidden="true">·</span>
          <span>{{ formatRelative(detailData.fabushijian) || '未知时间' }}</span>
          <span class="dot" aria-hidden="true">·</span>
          <span>{{ detailData.clicknum || 0 }} 次浏览</span>
        </p>
      </header>

      <div class="detail-body">
        <div class="detail-image-wrap">
          <el-image
            class="detail-image"
            :src="firstImage"
            :alt="detailData.meishimingcheng || '美食图片'"
            fit="cover"
            :preview-src-list="[firstImage]"
            preview-teleported
          >
            <template #error>
              <div class="image-placeholder">暂无图片</div>
            </template>
          </el-image>
        </div>

        <aside class="detail-side">
          <p class="price-eyebrow">PRICE</p>
          <p class="price-value">¥{{ formatPrice(detailData.shangpinjiage) }}</p>

          <dl class="info-list">
            <div>
              <dt>类别</dt>
              <dd>{{ detailData.meishileibie || '未填写' }}</dd>
            </div>
            <div>
              <dt>位置</dt>
              <dd>{{ detailData.shangpusuozaidi || '未填写' }}</dd>
            </div>
            <div>
              <dt>发布</dt>
              <dd>{{ detailData.fabushijian || '未知' }}</dd>
            </div>
            <div>
              <dt>分享人</dt>
              <dd>{{ detailData.yonghuming || '匿名' }}</dd>
            </div>
          </dl>

          <div class="side-actions">
            <button
              class="round-btn"
              :class="{ 'is-active': isThumb }"
              :disabled="actionLoading || !isLogin"
              :aria-pressed="isThumb"
              @click="thumbUp"
              aria-label="点赞"
            >
              <ui-icon name="thumb_up" :size="18" />
              <span class="badge">{{ detailData.thumbsupnum || 0 }}</span>
            </button>
            <button
              class="round-btn"
              :class="{ 'is-active-d': isCrazy }"
              :disabled="actionLoading || !isLogin"
              :aria-pressed="isCrazy"
              @click="crazy"
              aria-label="踩"
            >
              <ui-icon name="thumb_down" :size="18" />
              <span class="badge">{{ detailData.crazilynum || 0 }}</span>
            </button>
            <button
              class="round-btn"
              :class="{ 'is-active': isCollected }"
              :disabled="actionLoading || !isLogin"
              :aria-pressed="isCollected"
              @click="collect"
              aria-label="收藏"
            >
              <ui-icon :name="isCollected ? 'star_filled' : 'star'" :size="18" />
            </button>
            <button
              class="round-btn"
              :class="{ 'is-active': isFriend }"
              :disabled="actionLoading || isFriend || isOwnPost || !isLogin"
              @click="addFriend"
              aria-label="加好友"
            >
              <ui-icon name="plus" :size="18" />
            </button>
            <button
              class="link-btn"
              :class="{ 'is-disabled': !isLogin }"
              @click="isLogin ? addFriend() : goLogin()"
            >
              {{
                isOwnPost
                  ? '这是你的分享'
                  : isFriend
                    ? '已是好友'
                    : isLogin
                      ? '加入吃货圈'
                      : '登录后互动'
              }}
            </button>
          </div>
        </aside>
      </div>

      <section class="intro-section">
        <p class="eyebrow"><span class="dot" aria-hidden="true"></span>关于这家</p>
        <!-- eslint-disable-next-line vue/no-v-html -- 已经过 sanitizeHtml 白名单净化 -->
        <div class="intro" v-html="sanitizedIntro"></div>
      </section>

      <AiSummaryCard :content-id="$route.query.id" />

      <section class="comment-section">
        <p class="eyebrow">
          <span class="dot" aria-hidden="true"></span>评论区 · {{ commentList.length }}
        </p>

        <div v-if="isLogin" class="comment-editor">
          <textarea
            v-model="commentContent"
            class="comment-input"
            :rows="3"
            maxlength="300"
            placeholder="说说你的用餐体验..."
            aria-label="发表评论"
          ></textarea>
          <div class="editor-actions">
            <span class="char-count">{{ commentContent.length }} / 300</span>
            <button class="btn-primary" :disabled="commentSubmitting" @click="submitComment">
              {{ commentSubmitting ? '发送中…' : '发出去' }}
            </button>
          </div>
        </div>
        <div v-else class="comment-locked">
          <span>{{ toastLogin }}</span>
          <button class="link-btn" @click="goLogin">立即登录</button>
        </div>

        <div v-if="commentLoadError" class="comment-locked">
          <span>评论加载失败。</span>
          <button class="link-btn" type="button" @click="getComment">重试</button>
        </div>

        <ul v-if="commentList.length" class="comment-list">
          <li v-for="(item, index) in commentList" :key="item.id || index" class="comment-item">
            <div class="avatar">{{ avatarText(item) }}</div>
            <div class="comment-main">
              <div class="comment-header">
                <span class="comment-user">{{ item.nickname || item.userid || '匿名用户' }}</span>
                <span class="comment-time">{{ formatRelative(item.addtime) || '' }}</span>
              </div>
              <p class="comment-content">{{ item.content }}</p>
              <div v-if="item.reply" class="comment-reply">
                <strong>回复 ·</strong>{{ item.reply }}
              </div>
            </div>
          </li>
        </ul>
        <p v-else class="comment-empty">还没有评论 — 来聊两句。</p>
      </section>
    </article>
  </PageShell>
</template>

<script setup>
import PageShell from '@/components/ui/PageShell.vue'
import UiIcon from '@/components/ui/Icon.vue'
import AiSummaryCard from '@/components/front/AiSummaryCard.vue'
import { useFoodDetail } from '@/composables/useFoodDetail'

const {
  detailData,
  pageLoading,
  loadError,
  isLogin,
  isThumb,
  isCrazy,
  isCollected,
  isFriend,
  isOwnPost,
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
  backLabel,
  backTarget,
  formatRelative,
  formatPrice,
  getComment,
  thumbUp,
  crazy,
  collect,
  addFriend,
  submitComment,
  goLogin,
  goBack,
  avatarText,
  reload,
} = useFoodDetail()

// 暴露给测试与父级ref：单测通过组件实例驱动状态，此处集中声明暴露面
defineExpose({
  detailData,
  pageLoading,
  loadError,
  isLogin,
  isThumb,
  isCrazy,
  isCollected,
  isFriend,
  isOwnPost,
  actionLoading,
  commentContent,
  commentSubmitting,
  commentList,
  commentLoadError,
  collectId,
  sanitizedIntro,
  firstImage,
  backLabel,
  backTarget,
  getComment,
  thumbUp,
  crazy,
  collect,
  addFriend,
  submitComment,
  goLogin,
  goBack,
})
</script>

<style lang="scss" scoped src="./FrontDetail.scss"></style>
