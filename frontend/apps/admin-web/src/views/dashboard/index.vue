<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { RefreshRight } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BillingProgressPanel from '../../components/dashboard/BillingProgressPanel.vue'
import BuildingEnergyRanking from '../../components/dashboard/BuildingEnergyRanking.vue'
import DashboardMetricCard from '../../components/dashboard/DashboardMetricCard.vue'
import DashboardPanelHeader from '../../components/dashboard/DashboardPanelHeader.vue'
import DashboardState from '../../components/dashboard/DashboardState.vue'
import RealtimeAlerts from '../../components/dashboard/RealtimeAlerts.vue'
import UtilityTrendChart from '../../components/dashboard/UtilityTrendChart.vue'
import { loadUtilityDashboard, processUtilityAlert } from '../../services/dashboard-service'
import {
  MetricKind,
  type DashboardMetric,
  type UtilityAlert,
  type UtilityDashboardSnapshot
} from '../../types/dashboard'

const router = useRouter()
const snapshot = ref<UtilityDashboardSnapshot | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')
const processingAlertId = ref<string | null>(null)
const trendRange = ref<'7' | '30'>('30')

const pageState = computed<'loading' | 'empty' | 'error' | 'ready'>(() => {
  if (isLoading.value) return 'loading'
  if (errorMessage.value) return 'error'
  if (!snapshot.value || snapshot.value.metrics.length === 0) return 'empty'
  return 'ready'
})

const visibleTrend = computed(() => {
  const points = snapshot.value?.trend ?? []
  return trendRange.value === '7' ? points.slice(-7) : points
})

const headerDate = computed(() => {
  if (!snapshot.value) return ''
  return new Intl.DateTimeFormat('zh-CN', {
    timeZone: 'Asia/Shanghai',
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  }).format(new Date(snapshot.value.updatedAt))
})

const updatedTime = computed(() => {
  if (!snapshot.value) return ''
  return new Intl.DateTimeFormat('zh-CN', {
    timeZone: 'Asia/Shanghai',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  }).format(new Date(snapshot.value.updatedAt))
})

async function fetchDashboard(): Promise<void> {
  isLoading.value = true
  errorMessage.value = ''
  try {
    snapshot.value = await loadUtilityDashboard()
  } catch (error: unknown) {
    errorMessage.value = error instanceof Error ? error.message : '数据加载失败，请稍后重试'
  } finally {
    isLoading.value = false
  }
}

function handleMetricView(metric: DashboardMetric): void {
  if (metric.kind === MetricKind.FEE) {
    void router.push({ name: 'FeeManagement' })
    return
  }
  if (metric.kind === MetricKind.ALERT) {
    void router.push({ name: 'ExceptionHandling' })
    return
  }
}

function handleViewAlert(): void {
  void router.push({ name: 'ExceptionHandling' })
}

async function handleAlert(alert: UtilityAlert): Promise<void> {
  try {
    await ElMessageBox.confirm(`确认立即处理“${alert.title}”吗？`, '异常处置确认', {
      type: 'warning',
      confirmButtonText: '确认处理',
      cancelButtonText: '取消'
    })
    processingAlertId.value = alert.id
    await processUtilityAlert(alert.id)
    await fetchDashboard()
    ElMessage.success('异常已转入处置流程')
  } catch (error: unknown) {
    if (error !== 'cancel' && error !== 'close') {
      ElMessage.error(error instanceof Error ? error.message : '处理失败，请重试')
    }
  } finally {
    processingAlertId.value = null
  }
}

onMounted(() => {
  void fetchDashboard()
})
</script>

<template>
  <div class="dashboard-page">
    <header class="page-heading">
      <div class="title-block">
        <h1>水电运营工作台</h1>
        <p>实时掌握宿舍水电运行情况，保障学生良好生活环境。</p>
      </div>
      <div v-if="snapshot" class="update-block">
        <span>{{ headerDate }}</span>
        <span class="update-divider" aria-hidden="true"></span>
        <span>数据更新于 {{ updatedTime }}</span>
        <el-tooltip content="刷新数据" placement="bottom">
          <button type="button" class="refresh-button" aria-label="刷新水电运营数据" :disabled="isLoading" @click="fetchDashboard">
            <el-icon :class="{ 'is-spinning': isLoading }"><RefreshRight /></el-icon>
          </button>
        </el-tooltip>
      </div>
    </header>

    <DashboardState
      v-if="pageState !== 'ready'"
      :state="pageState"
      :message="errorMessage"
      @retry="fetchDashboard"
    />

    <template v-else-if="snapshot">
      <section class="metric-grid" aria-label="水电运营关键指标">
        <DashboardMetricCard
          v-for="metric in snapshot.metrics"
          :key="metric.id"
          :metric="metric"
          @view="handleMetricView"
        />
      </section>

      <section class="upper-grid">
        <article class="dashboard-panel trend-panel">
          <DashboardPanelHeader title="近30天用量趋势" :show-action="false">
            <template #actions>
              <el-select v-model="trendRange" class="range-select" aria-label="选择趋势时间范围">
                <el-option label="近30天" value="30" />
                <el-option label="近7天" value="7" />
              </el-select>
            </template>
          </DashboardPanelHeader>
          <UtilityTrendChart :points="visibleTrend" />
        </article>

        <RealtimeAlerts
          :alerts="snapshot.alerts"
          :processing-id="processingAlertId"
          @view-all="handleViewAlert"
          @view="handleViewAlert"
          @handle="handleAlert"
        />
      </section>

      <section class="lower-grid">
        <BuildingEnergyRanking :rankings="snapshot.rankings" />
        <BillingProgressPanel
          :progress-items="snapshot.billingProgress"
          :activities="snapshot.activities"
        />
      </section>
    </template>
  </div>
</template>

<style scoped>
.dashboard-page {
  min-width: 0;
  padding: 18px var(--space-8) var(--space-8);
}

.page-heading {
  display: flex;
  justify-content: space-between;
  align-items: center;
  min-height: 56px;
}

.title-block {
  display: flex;
  align-items: baseline;
  gap: var(--space-4);
  min-width: 0;
}

h1 {
  margin: 0;
  color: var(--color-text-primary);
  font-size: var(--font-size-xl);
  line-height: 1.2;
  letter-spacing: 0.4px;
  white-space: nowrap;
}

.title-block p {
  margin: 0;
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
}

.update-block {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  color: #53657e;
  font-size: var(--font-size-sm);
  white-space: nowrap;
}

.update-divider {
  width: 1px;
  height: 20px;
  background: var(--color-border-strong);
}

.refresh-button {
  display: grid;
  width: 34px;
  height: 34px;
  margin-left: var(--space-1);
  padding: 0;
  color: var(--color-text-secondary);
  background: transparent;
  border: 0;
  border-radius: var(--radius-sm);
  cursor: pointer;
  place-items: center;
  transition: color var(--transition-fast), background var(--transition-fast);
}

.refresh-button:hover {
  color: var(--color-primary);
  background: var(--color-primary-soft);
}

.refresh-button:disabled {
  cursor: wait;
  opacity: 0.6;
}

.refresh-button .el-icon {
  font-size: 19px;
}

.refresh-button .is-spinning {
  animation: spin 800ms linear infinite;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-3);
}

.upper-grid,
.lower-grid {
  display: grid;
  gap: var(--space-3);
  margin-top: var(--space-3);
}

.upper-grid {
  grid-template-columns: minmax(0, 1.42fr) minmax(470px, 1fr);
}

.lower-grid {
  grid-template-columns: minmax(0, 1.29fr) minmax(470px, 1fr);
}

.dashboard-panel {
  min-width: 0;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.trend-panel,
.upper-grid > :deep(.alert-panel) {
  height: 384px;
}

.lower-grid > * {
  min-height: 320px;
}

.range-select {
  width: 136px;
}

:deep(.range-select .el-select__wrapper) {
  min-height: 34px;
  box-shadow: 0 0 0 1px var(--color-border-strong) inset;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (prefers-reduced-motion: reduce) {
  .refresh-button .is-spinning {
    animation: none;
  }
}

@media (width <= 960px) {
  .dashboard-page {
    padding-right: var(--space-5);
    padding-left: var(--space-5);
  }

  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .upper-grid,
  .lower-grid {
    grid-template-columns: 1fr;
  }

  .trend-panel,
  .upper-grid > :deep(.alert-panel) {
    height: auto;
    min-height: 360px;
  }
}

@media (width <= 760px) {
  .page-heading,
  .title-block {
    align-items: flex-start;
    flex-direction: column;
  }

  .page-heading {
    gap: var(--space-3);
    padding-bottom: var(--space-4);
  }

  .title-block {
    gap: var(--space-1);
  }

  .update-block {
    width: 100%;
    white-space: normal;
  }

  .metric-grid {
    grid-template-columns: 1fr;
  }
}
</style>
