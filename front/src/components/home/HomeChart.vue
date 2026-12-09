<template>
  <div class="home-chart">
    <header>
      <p class="eyebrow">TREND</p>
      <h3>最近月份新增趋势</h3>
    </header>
    <p v-if="chartEmpty" class="chart-empty">暂无可统计的月份数据（加载失败或暂无记录）</p>
    <div ref="chart" class="chart"></div>
  </div>
</template>
<script>
export default {
  data() {
    return { chart: null, resizeHandler: null, chartEmpty: true }
  },
  mounted() {
    this.render()
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.resizeHandler)
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
  },
  methods: {
    monthKey(value) {
      const text = String(value || '')
      return /^\d{4}-\d{2}/.test(text) ? text.slice(0, 7) : null
    },
    async loadMonthlySeries() {
      // 真实数据：按发布时间/注册时间/评论时间聚合成月份新增量，不使用任何写死序列
      const fetchList = async (url) => {
        try {
          const { data } = await this.$http({ url, method: 'get' })
          return data && data.code === 0 ? data.data?.list || [] : []
        } catch {
          return []
        }
      }
      const [foods, users, comments] = await Promise.all([
        fetchList('meishijianshang/list?page=1&limit=1000'),
        fetchList('yonghu/list?page=1&limit=1000'),
        fetchList('discussmeishijianshang/list?page=1&limit=1000'),
      ])
      const countByMonth = (items, field) => {
        const counts = {}
        items.forEach((item) => {
          const key = this.monthKey(item[field])
          if (key) counts[key] = (counts[key] || 0) + 1
        })
        return counts
      }
      const foodCounts = countByMonth(foods, 'fabushijian')
      const userCounts = countByMonth(users, 'addtime')
      const commentCounts = countByMonth(comments, 'addtime')
      const allMonths = [
        ...new Set([
          ...Object.keys(foodCounts),
          ...Object.keys(userCounts),
          ...Object.keys(commentCounts),
        ]),
      ].sort()
      const months = allMonths.length ? allMonths.slice(-12) : []
      return {
        labels: months.map((m) => `${m.slice(5)}月`),
        series: [
          { name: '美食发布', data: months.map((m) => foodCounts[m] || 0) },
          { name: '新增用户', data: months.map((m) => userCounts[m] || 0) },
          { name: '新增评论', data: months.map((m) => commentCounts[m] || 0) },
        ],
      }
    },
    async render() {
      const { labels, series } = await this.loadMonthlySeries()
      this.chartEmpty = !labels.length
      const [
        echarts,
        { LineChart },
        { GridComponent, LegendComponent, TooltipComponent },
        { CanvasRenderer },
      ] = await Promise.all([
        import('echarts/core'),
        import('echarts/charts'),
        import('echarts/components'),
        import('echarts/renderers'),
      ])
      echarts.use([LineChart, GridComponent, LegendComponent, TooltipComponent, CanvasRenderer])
      const dom = this.$refs.chart
      if (!dom) return
      this.chart = echarts.init(dom, null, { renderer: 'canvas' })
      this.chart.setOption({
        color: ['#d6502c', '#4a443f', '#b07a18'],
        tooltip: {
          trigger: 'axis',
          backgroundColor: '#161413',
          borderWidth: 0,
          textStyle: { color: '#fbf7f0' },
        },
        grid: { left: 8, right: 18, top: 18, bottom: 8, containLabel: true },
        legend: {
          right: 0,
          top: 0,
          icon: 'roundRect',
          itemWidth: 10,
          itemHeight: 10,
          textStyle: { color: '#4a443f', fontFamily: 'var(--font-body)' },
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: labels,
          axisLine: { lineStyle: { color: '#e6dfd2' } },
          axisLabel: { color: '#8a847b', fontFamily: 'var(--font-body)' },
          axisTick: { show: false },
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#ede4d2' } },
          axisLabel: { color: '#8a847b' },
        },
        series: series.map((item, index) => ({
          name: item.name,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: { width: 2.5 },
          areaStyle: { opacity: index === 0 ? 0.12 : 0.08 },
          data: item.data,
        })),
      })
      this.resizeHandler = () => this.chart && this.chart.resize()
      window.addEventListener('resize', this.resizeHandler)
    },
  },
}
</script>
<style lang="scss" scoped>
.home-chart {
  background: #fff;
  border: 1px solid var(--rule);
  border-radius: var(--r-2);
  padding: 22px 24px 18px;
  display: flex;
  flex-direction: column;
  gap: 14px;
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
  .chart {
    flex: 1;
    min-height: 0;
  }
  .chart-empty {
    margin: 0;
    color: var(--ink-mute);
    font-size: 13px;
  }
}
</style>
