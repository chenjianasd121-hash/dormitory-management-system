<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Bell, Document, House, Money, Tools } from '@element-plus/icons-vue'

import PortalPageState from '../../components/PortalPageState.vue'
import PortalStatusTag from '../../components/PortalStatusTag.vue'
import { usePortalStore } from '../../stores/portal'

const router = useRouter()
const portalStore = usePortalStore()
const notices = computed(() => portalStore.snapshot?.sections.announcements.slice(0, 3) ?? [])
const applications = computed(() => portalStore.snapshot?.applications.slice(0, 3) ?? [])

const quickActions = [
  { label: '调宿申请', route: 'StudentTransfer', icon: House },
  { label: '我要报修', route: 'StudentRepairs', icon: Tools },
  { label: '访客预约', route: 'StudentVisitors', icon: Document },
  { label: '查看账单', route: 'StudentBills', icon: Money }
]

onMounted(() => {
  void portalStore.load()
})
</script>

<template>
  <div class="student-page home-page">
    <PortalPageState
      v-if="!portalStore.snapshot"
      :loading="portalStore.isLoading"
      :error-message="portalStore.errorMessage"
      @retry="portalStore.load(true)"
    />
    <template v-else>
      <header class="welcome-banner">
        <div>
          <p>上午好，{{ portalStore.snapshot.profile.name }}同学</p>
          <h1>欢迎回到学生住宿服务</h1>
          <span>今天是 2026年9月14日，愿你在校园里拥有舒适安心的一天。</span>
        </div>
        <el-icon aria-hidden="true"><House /></el-icon>
      </header>

      <section class="metric-grid" aria-label="住宿服务摘要">
        <button
          v-for="metric in portalStore.snapshot.metrics"
          :key="metric.id"
          type="button"
          class="metric-card"
          :class="`is-${metric.tone}`"
          @click="router.push({ name: metric.routeName })"
        >
          <span>{{ metric.label }}</span><strong>{{ metric.value }}</strong><small>{{ metric.note }}</small>
          <el-icon><ArrowRight /></el-icon>
        </button>
      </section>

      <section class="content-grid">
        <article class="student-card quick-panel">
          <h2>快捷服务</h2>
          <div class="quick-grid">
            <button
              v-for="item in quickActions"
              :key="item.route"
              type="button"
              @click="router.push({ name: item.route })"
            >
              <el-icon><component :is="item.icon" /></el-icon><span>{{ item.label }}</span>
            </button>
          </div>
        </article>

        <article class="student-card application-panel">
          <header>
            <h2>申请进度</h2>
            <button class="section-link" type="button" @click="router.push({ name: 'StudentTransfer' })">
              查看全部
            </button>
          </header>
          <div v-for="item in applications" :key="item.id" class="list-row">
            <el-icon><Document /></el-icon>
            <div>
              <strong class="record-title">{{ item.values.type }}</strong><span>{{ item.values.orderNo }} · {{ item.values.result }}</span>
            </div>
            <PortalStatusTag :status="item.status" />
          </div>
        </article>

        <article class="student-card notice-panel">
          <header>
            <h2>通知公告</h2>
            <button class="section-link" type="button" @click="router.push({ name: 'StudentAnnouncements' })">
              查看全部
            </button>
          </header>
          <div v-for="notice in notices" :key="notice.id" class="notice-row">
            <el-icon><Bell /></el-icon>
            <div>
              <strong class="record-title">{{ notice.values.title }}</strong><span>{{ notice.values.publisher }} · {{ notice.values.publishedAt }}</span>
            </div>
          </div>
        </article>
      </section>
    </template>
  </div>
</template>

<style scoped>
.welcome-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 154px;
  padding: 28px 34px;
  color: #fff;
  background: linear-gradient(115deg, #ff5a22, #ff7b42);
  border-radius: var(--student-radius-lg);
}

.welcome-banner p,
.welcome-banner h1,
.welcome-banner span {
  margin: 0;
}

.welcome-banner p {
  margin-bottom: 7px;
  opacity: 0.88;
}

.welcome-banner h1 {
  font-size: 28px;
}

.welcome-banner span {
  display: block;
  margin-top: 12px;
  font-size: 13px;
  opacity: 0.85;
}

.welcome-banner > .el-icon {
  margin-right: 30px;
  font-size: 78px;
  opacity: 0.18;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--student-space-3);
  margin-top: var(--student-space-4);
}

.metric-card {
  position: relative;
  display: flex;
  align-items: flex-start;
  flex-direction: column;
  min-height: 122px;
  padding: 20px;
  color: var(--student-text-primary);
  text-align: left;
  background: var(--student-surface);
  border: 1px solid var(--student-border);
  border-radius: var(--student-radius-md);
  cursor: pointer;
}

.metric-card > span,
.metric-card small {
  color: var(--student-text-secondary);
}

.metric-card strong {
  margin: 10px 0 4px;
  font-size: 23px;
}

.metric-card small {
  font-size: 12px;
}

.metric-card > .el-icon {
  position: absolute;
  right: 18px;
  bottom: 18px;
}

.metric-card.is-blue strong {
  color: var(--student-primary);
}

.metric-card.is-green strong {
  color: var(--student-success);
}

.metric-card.is-orange strong {
  color: var(--student-brand);
}

.metric-card.is-red strong {
  color: var(--student-danger);
}

.content-grid {
  display: grid;
  grid-template-columns: minmax(0, 0.75fr) minmax(0, 1.25fr);
  gap: var(--student-space-4);
  margin-top: var(--student-space-4);
}

.quick-panel,
.application-panel,
.notice-panel {
  padding: var(--student-space-5);
}

.notice-panel {
  grid-column: 1 / -1;
}

h2 {
  margin: 0;
  font-size: 18px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-top: 18px;
}

.quick-grid button {
  display: flex;
  align-items: center;
  gap: 10px;
  min-height: 58px;
  padding: 0 14px;
  color: var(--student-text-primary);
  background: var(--student-surface-muted);
  border: 1px solid transparent;
  border-radius: var(--student-radius-sm);
  cursor: pointer;
}

.quick-grid button:hover {
  color: var(--student-brand);
  border-color: #ffd7c8;
}

.application-panel header,
.notice-panel header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.section-link {
  color: var(--student-primary);
  background: transparent;
  border: 0;
  cursor: pointer;
}

.list-row,
.notice-row {
  display: grid;
  align-items: center;
  gap: 12px;
  min-height: 66px;
  border-top: 1px solid var(--student-border);
}

.list-row {
  grid-template-columns: 28px minmax(0, 1fr) auto;
}

.notice-row {
  grid-template-columns: 28px minmax(0, 1fr);
}

.list-row > .el-icon,
.notice-row > .el-icon {
  color: var(--student-primary);
  font-size: 20px;
}

.list-row div,
.notice-row div {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.record-title {
  overflow: hidden;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.list-row span,
.notice-row span {
  color: var(--student-text-secondary);
  font-size: 12px;
}

@media (width <= 1100px) {
  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (width <= 820px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .notice-panel {
    grid-column: auto;
  }
}

@media (width <= 520px) {
  .welcome-banner {
    padding: 24px 20px;
  }

  .welcome-banner > .el-icon {
    display: none;
  }

  .metric-grid {
    grid-template-columns: 1fr;
  }
}
</style>
