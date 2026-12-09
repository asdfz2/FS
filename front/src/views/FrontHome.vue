<template>
  <FoodListPage
    eyebrow="DISCOVER"
    :title="pageTitle"
    :lead="pageLead"
    :search-placeholder="searchPlaceholder"
    :search-label="searchLabel"
    :skeleton-count="6"
    :empty-text="empty.title"
  />
</template>

<script setup>
import { computed } from 'vue'
import FoodListPage from '@/components/front/FoodListPage.vue'
import { c } from '@/utils/copy'

const pageTitle = computed(() => '发现身边的味道')
const pageLead = computed(() => '同学们最近在吃什么 — 一份持续更新的校园周边美食指南。')
const searchPlaceholder = computed(() => c('misc.search'))
const searchLabel = computed(() => c('cta.search'))
const empty = computed(() => c('empty.foodList'))
</script>
