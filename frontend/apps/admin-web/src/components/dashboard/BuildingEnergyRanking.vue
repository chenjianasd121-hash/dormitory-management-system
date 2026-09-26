<script setup lang="ts">
import { computed, ref } from 'vue'
import { ArrowDownBold, ArrowUpBold } from '@element-plus/icons-vue'

import { TrendDirection, type BuildingEnergyRanking as RankingItem } from '../../types/dashboard'
import DashboardPanelHeader from './DashboardPanelHeader.vue'

interface Props {
  rankings: RankingItem[]
}

const props = defineProps<Props>()
const activeRanking = ref<'water' | 'electricity'>('electricity')
const visibleRankings = computed(() => {
  if (activeRanking.value === 'electricity') return props.rankings
  return [...props.rankings].sort((first, second) => {
    const firstValue = Number(first.waterUsage.replace(',', ''))
    const secondValue = Number(second.waterUsage.replace(',', ''))
    return secondValue - firstValue
  })
})

function getTrendIcon(item: RankingItem): typeof ArrowUpBold {
  return item.trendDirection === TrendDirection.UP ? ArrowUpBold : ArrowDownBold
}
</script>

<template>
  <section class="dashboard-panel ranking-panel">
    <DashboardPanelHeader title="楼栋能耗排行" :show-action="false">
      <template #heading-extra>
        <div class="ranking-tabs" role="tablist" aria-label="能耗排行类型">
          <button
            type="button"
            role="tab"
            :aria-selected="activeRanking === 'water'"
            :class="{ 'is-active': activeRanking === 'water' }"
            @click="activeRanking = 'water'"
          >
            用水排行
          </button>
          <button
            type="button"
            role="tab"
            :aria-selected="activeRanking === 'electricity'"
            :class="{ 'is-active': activeRanking === 'electricity' }"
            @click="activeRanking = 'electricity'"
          >
            用电排行
          </button>
        </div>
      </template>
    </DashboardPanelHeader>

    <div class="table-scroll">
      <table>
        <thead>
          <tr>
            <th scope="col">排名</th>
            <th scope="col">楼栋名称</th>
            <th scope="col">用电量（kWh）</th>
            <th scope="col">用水量（m³）</th>
            <th scope="col">费用（¥）</th>
            <th scope="col">同比变化</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in visibleRankings" :key="item.id">
            <td><span class="rank-badge" :class="`rank-${item.rank}`">{{ item.rank }}</span></td>
            <td class="building-name">{{ item.buildingName }}</td>
            <td>{{ item.electricityUsage }}</td>
            <td>{{ item.waterUsage }}</td>
            <td>{{ item.feeAmount }}</td>
            <td>
              <span class="change" :class="item.isFavorable ? 'is-good' : 'is-bad'">
                {{ item.yearOnYearChange }}
                <el-icon><component :is="getTrendIcon(item)" /></el-icon>
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<style scoped>
.dashboard-panel {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.ranking-tabs {
  display: flex;
  align-self: stretch;
  gap: var(--space-6);
}

.ranking-tabs button {
  position: relative;
  padding: 16px 2px 13px;
  color: var(--color-text-secondary);
  font-size: var(--font-size-sm);
  background: transparent;
  border: 0;
  cursor: pointer;
}

.ranking-tabs button::after {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 2px;
  background: transparent;
  content: '';
}

.ranking-tabs button.is-active {
  color: var(--color-accent);
}

.ranking-tabs button.is-active::after {
  background: var(--color-accent);
}

.table-scroll {
  padding: 0 var(--space-5) var(--space-5);
  overflow-x: auto;
}

table {
  width: 100%;
  min-width: 650px;
  color: var(--color-text-secondary);
  font-size: var(--font-size-xs);
  border-collapse: collapse;
}

th {
  height: 40px;
  padding: 0 var(--space-4);
  color: #536680;
  font-weight: 500;
  text-align: center;
  white-space: nowrap;
  background: #f3f7fa;
}

td {
  height: 39px;
  padding: 0 var(--space-4);
  text-align: center;
  white-space: nowrap;
  border-bottom: 1px solid var(--color-border);
}

tbody tr {
  transition: background var(--transition-fast);
}

tbody tr:hover {
  background: #f8fbfd;
}

.building-name {
  color: var(--color-text-primary);
  font-weight: 600;
}

.rank-badge {
  display: inline-grid;
  width: 24px;
  height: 24px;
  color: #4f6076;
  font-weight: 700;
  background: #e8edf2;
  border-radius: 50%;
  place-items: center;
}

.rank-1 {
  color: #fff;
  background: #d89c27;
}

.rank-2 {
  color: #fff;
  background: #9da9b8;
}

.rank-3 {
  color: #fff;
  background: #bf692f;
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
</style>
