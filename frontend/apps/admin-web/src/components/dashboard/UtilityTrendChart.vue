<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, watch } from 'vue'
import { LineChart } from 'echarts/charts'
import { GridComponent, LegendComponent, TooltipComponent } from 'echarts/components'
import type { EChartsOption } from 'echarts'
import { init, use, type ECharts } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'

import type { UtilityTrendPoint } from '../../types/dashboard'

interface Props {
  points: UtilityTrendPoint[]
}

const props = defineProps<Props>()

use([LineChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])

let chartElement: HTMLDivElement | null = null
let chartInstance: ECharts | null = null
let resizeTimer: number | undefined

function setChartElement(element: unknown): void {
  chartElement = element instanceof HTMLDivElement ? element : null
}

function formatAxisDate(value: string): string {
  const [month, day] = value.split('-')
  return month && day ? `${Number(month)}月${Number(day)}日` : value
}

function renderChart(): void {
  if (!chartElement) return
  if (!chartInstance) {
    chartInstance = init(chartElement)
  }

  const option: EChartsOption = {
    animationDuration: 500,
    color: ['#2176ed', '#ff8208'],
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.96)',
      borderColor: '#dfe7ef',
      textStyle: { color: '#10213a', fontSize: 12 }
    },
    legend: {
      top: 0,
      right: 2,
      itemWidth: 32,
      itemHeight: 9,
      itemGap: 34,
      textStyle: { color: '#61728c', fontSize: 13 },
      data: ['用水（m³）', '用电（kWh）']
    },
    grid: {
      left: 54,
      right: 58,
      top: 52,
      bottom: 38,
      containLabel: false
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: props.points.map((point) => point.date),
      axisLine: { lineStyle: { color: '#aab7c7' } },
      axisTick: { show: false },
      axisLabel: {
        color: '#64758e',
        fontSize: 12,
        interval: 2,
        formatter: formatAxisDate,
        margin: 13
      },
      splitLine: { show: true, lineStyle: { color: '#edf1f5' } }
    },
    yAxis: [
      {
        type: 'value',
        name: '用水（m³）',
        min: 0,
        max: 1500,
        interval: 300,
        nameLocation: 'end',
        nameGap: 12,
        nameTextStyle: { color: '#64758e', fontSize: 12, align: 'right' },
        axisLabel: { color: '#64758e', fontSize: 12 },
        axisLine: { show: true, lineStyle: { color: '#aab7c7' } },
        splitLine: { lineStyle: { color: '#e7edf3' } }
      },
      {
        type: 'value',
        name: '用电（kWh）',
        min: 0,
        max: 25000,
        interval: 5000,
        nameGap: 12,
        nameTextStyle: { color: '#64758e', fontSize: 12, align: 'left' },
        axisLabel: {
          color: '#64758e',
          fontSize: 12,
          formatter: (value: number) => value.toLocaleString('zh-CN')
        },
        axisLine: { show: true, lineStyle: { color: '#aab7c7' } },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '用水（m³）',
        type: 'line',
        yAxisIndex: 0,
        data: props.points.map((point) => point.waterUsage),
        smooth: 0.25,
        symbol: 'circle',
        symbolSize: 7,
        lineStyle: { width: 2 },
        itemStyle: { borderWidth: 1, borderColor: '#ffffff' }
      },
      {
        name: '用电（kWh）',
        type: 'line',
        yAxisIndex: 1,
        data: props.points.map((point) => point.electricityUsage),
        smooth: 0.25,
        symbol: 'circle',
        symbolSize: 7,
        lineStyle: { width: 2 },
        itemStyle: { borderWidth: 1, borderColor: '#ffffff' }
      }
    ]
  }
  chartInstance.setOption(option, true)
}

function handleResize(): void {
  window.clearTimeout(resizeTimer)
  resizeTimer = window.setTimeout(() => chartInstance?.resize(), 120)
}

onMounted(async () => {
  await nextTick()
  renderChart()
  window.addEventListener('resize', handleResize)
})

watch(
  () => props.points,
  () => renderChart(),
  { deep: true }
)

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  window.clearTimeout(resizeTimer)
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<template>
  <div :ref="setChartElement" class="trend-chart" role="img" aria-label="近30天用水量和用电量趋势折线图"></div>
</template>

<style scoped>
.trend-chart {
  width: 100%;
  height: 292px;
}
</style>
