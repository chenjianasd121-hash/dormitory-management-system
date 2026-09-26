<script setup lang="ts">
import { computed } from 'vue'
import { ArrowDownBold, ArrowRight, ArrowUpBold } from '@element-plus/icons-vue'

import { METRIC_PRESENTATION } from '../../constants/dashboard'
import { MetricKind, TrendDirection, type DashboardMetric } from '../../types/dashboard'

interface Props {
  metric: DashboardMetric
}

const props = defineProps<Props>()
const emit = defineEmits<{
  view: [metric: DashboardMetric]
}>()

const presentation = computed(() => METRIC_PRESENTATION[props.metric.kind])
const trendIcon = computed(() =>
  props.metric.trendDirection === TrendDirection.UP ? ArrowUpBold : ArrowDownBold
)
</script>

<template>
  <article class="metric-card" :class="`tone-${presentation.tone}`">
    <div class="metric-icon" aria-hidden="true">
      <el-icon><component :is="presentation.icon" /></el-icon>
    </div>
    <div class="metric-content">
      <h2>{{ metric.label }}</h2>
      <div class="metric-value" :class="{ 'is-fee': metric.unit === null && metric.value.includes('¥') }">
        <strong>{{ metric.value }}</strong>
        <span v-if="metric.unit">{{ metric.unit }}</span>
      </div>
      <div class="metric-meta">
        <span>{{ metric.comparisonLabel }}</span>
        <span class="change" :class="metric.isFavorable ? 'is-good' : 'is-bad'">
          {{ metric.changeValue }}
          <el-icon><component :is="trendIcon" /></el-icon>
        </span>
      </div>
    </div>
    <button v-if="metric.kind === MetricKind.FEE || metric.kind === MetricKind.ALERT" class="detail-button" type="button" @click="emit('view', metric)">
      查看详情
      <el-icon><ArrowRight /></el-icon>
    </button>
  </article>
</template>

<style scoped>
.metric-card {
  position: relative;
  display: grid;
  grid-template-columns: clamp(56px, 4vw, 74px) minmax(0, 1fr);
  gap: clamp(10px, 1vw, 20px);
  min-width: 0;
  height: 132px;
  padding: 18px clamp(14px, 1.3vw, 20px);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.metric-icon {
  display: grid;
  width: clamp(56px, 4vw, 74px);
  height: 74px;
  border-radius: var(--radius-sm);
  place-items: center;
}

.metric-icon .el-icon {
  font-size: 45px;
}

.metric-content {
  min-width: 0;
}

h2 {
  margin: 0 0 5px;
  color: var(--color-text-primary);
  font-size: var(--font-size-md);
  font-weight: 600;
  line-height: 1.25;
}

.metric-value {
  display: flex;
  align-items: baseline;
  gap: 8px;
  line-height: 1.15;
  white-space: nowrap;
}

.metric-value strong {
  font-size: clamp(24px, 1.65vw, var(--font-size-metric));
  font-weight: 700;
  letter-spacing: 0.2px;
}

.metric-value.is-fee strong {
  font-size: clamp(21px, 1.45vw, 28px);
}

.metric-value span {
  font-size: clamp(12px, 0.9vw, var(--font-size-md));
  font-weight: 700;
}

.metric-meta {
  display: flex;
  align-items: center;
  gap: 7px;
  margin-top: 12px;
  color: var(--color-text-tertiary);
  font-size: var(--font-size-xs);
}

.change {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-weight: 600;
}

.change.is-good {
  color: var(--color-success);
}

.change.is-bad {
  color: var(--color-danger);
}

.change .el-icon {
  font-size: 10px;
}

.detail-button {
  position: absolute;
  right: 16px;
  bottom: 17px;
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 4px;
  color: var(--color-primary);
  font-size: var(--font-size-xs);
  background: transparent;
  border: 0;
  cursor: pointer;
}

.detail-button:hover {
  color: #145bbd;
}

.tone-blue .metric-icon {
  color: #3989f4;
  background: #eaf3ff;
}

.tone-blue .metric-value {
  color: #2176e9;
}

.tone-orange .metric-icon {
  color: #f68a0c;
  background: #fff5e5;
}

.tone-orange .metric-value {
  color: #ef7900;
}

.tone-green .metric-icon {
  color: #089755;
  background: #eaf8f0;
}

.tone-green .metric-value {
  color: #078b4e;
}

.tone-red .metric-icon {
  color: #ed3946;
  background: #fff0f2;
}

.tone-red .metric-value {
  color: #e72e3c;
}

@media (width <= 1500px) {
  .metric-card {
    grid-template-columns: 56px minmax(0, 1fr);
    gap: 10px;
    padding: 18px 14px;
  }

  .metric-icon {
    width: 56px;
    height: 70px;
  }

  .metric-value strong,
  .metric-value.is-fee strong {
    font-size: 24px;
  }

  .metric-value.is-fee strong {
    font-size: 21px;
  }
}
</style>
