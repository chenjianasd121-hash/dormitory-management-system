<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { House, Phone, User } from '@element-plus/icons-vue'

import PortalPageState from '../../components/PortalPageState.vue'
import { usePortalStore } from '../../stores/portal'

const portalStore = usePortalStore()
const accommodation = computed(() => portalStore.snapshot?.accommodation ?? null)

onMounted(() => {
  void portalStore.load()
})
</script>

<template>
  <div class="student-page">
    <header class="student-page-heading">
      <h1>我的住宿</h1>
      <p>查看当前房间、床位和宿管服务信息。</p>
    </header>
    <PortalPageState
      v-if="!accommodation"
      :loading="portalStore.isLoading"
      :error-message="portalStore.errorMessage"
      @retry="portalStore.load(true)"
    />
    <template v-else>
      <section class="room-banner student-card">
        <div class="room-icon">
          <el-icon><House /></el-icon>
        </div>
        <div>
          <span>当前住宿位置</span>
          <h2>{{ accommodation.building }} {{ accommodation.room }}</h2>
          <p>{{ accommodation.bed }} · {{ accommodation.roomType }}</p>
        </div>
        <span class="active-badge">住宿中</span>
      </section>
      <section class="detail-grid">
        <article class="student-card detail-card">
          <h3>住宿信息</h3>
          <dl>
            <div>
              <dt>所属校区</dt>
              <dd>{{ accommodation.area }}</dd>
            </div>
            <div>
              <dt>楼栋名称</dt>
              <dd>{{ accommodation.building }}</dd>
            </div>
            <div>
              <dt>房间 / 床位</dt>
              <dd>{{ accommodation.room }} / {{ accommodation.bed }}</dd>
            </div>
            <div>
              <dt>入住日期</dt>
              <dd>{{ accommodation.checkInDate }}</dd>
            </div>
          </dl>
        </article>
        <article class="student-card service-card">
          <h3>宿管服务</h3>
          <div>
            <el-icon><User /></el-icon><span><small>本楼宿管员</small><strong>{{ accommodation.manager }}</strong></span>
          </div>
          <div>
            <el-icon><Phone /></el-icon><span><small>联系电话</small><strong>{{ accommodation.managerPhone }}</strong></span>
          </div>
        </article>
        <article class="student-card roommate-card">
          <h3>同住成员</h3>
          <ul>
            <li v-for="roommate in accommodation.roommates" :key="roommate">
              <el-avatar :size="34">{{ roommate.slice(0, 1) }}</el-avatar><span>{{ roommate }}</span>
            </li>
          </ul>
        </article>
      </section>
    </template>
  </div>
</template>

<style scoped>
.room-banner {
  display: grid;
  grid-template-columns: 72px minmax(0, 1fr) auto;
  align-items: center;
  gap: 20px;
  min-height: 146px;
  padding: 26px 30px;
}

.room-icon {
  display: grid;
  width: 68px;
  height: 68px;
  color: var(--student-primary);
  background: var(--student-primary-soft);
  border-radius: var(--student-radius-md);
  place-items: center;
}

.room-icon .el-icon {
  font-size: 37px;
}

.room-banner span,
.room-banner p {
  color: var(--student-text-secondary);
}

.room-banner h2 {
  margin: 7px 0 5px;
  font-size: 25px;
}

.room-banner p {
  margin: 0;
  font-size: 14px;
}

.room-banner .active-badge {
  padding: 7px 12px;
  color: var(--student-success);
  background: var(--student-success-soft);
  border-radius: var(--student-radius-sm);
}

.detail-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 16px;
  margin-top: 16px;
}

.detail-card,
.service-card,
.roommate-card {
  padding: 24px;
}

.roommate-card {
  grid-column: 1 / -1;
}

h3 {
  margin: 0 0 20px;
  font-size: 18px;
}

dl {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0;
  margin: 0;
}

dl div {
  padding: 16px 0;
  border-top: 1px solid var(--student-border);
}

dt {
  margin-bottom: 6px;
  color: var(--student-text-secondary);
  font-size: 12px;
}

dd {
  margin: 0;
  font-weight: 600;
}

.service-card > div {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 16px 0;
  border-top: 1px solid var(--student-border);
}

.service-card .el-icon {
  color: var(--student-primary);
  font-size: 22px;
}

.service-card span {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.service-card small {
  color: var(--student-text-secondary);
}

.roommate-card ul {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  margin: 0;
  padding: 0;
  list-style: none;
}

.roommate-card li {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 180px;
  padding: 12px 14px;
  background: var(--student-surface-muted);
  border-radius: var(--student-radius-sm);
}

@media (width <= 820px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .roommate-card {
    grid-column: auto;
  }
}

@media (width <= 520px) {
  .room-banner {
    grid-template-columns: 54px minmax(0, 1fr);
    padding: 20px;
  }

  .room-icon {
    width: 52px;
    height: 52px;
  }

  .active-badge {
    grid-column: 2;
    justify-self: start;
  }

  dl {
    grid-template-columns: 1fr;
  }
}
</style>
