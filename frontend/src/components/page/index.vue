<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div style="min-height: 85vh;">
                <!-- 校园集市页头 -->
                <div class="market-head">
                    <div class="market-head-text">
                        <h1 class="page-title">校内闲置集市</h1>
                        <p class="page-description">本校实名校友交易 · 教材数码与宿舍好物 · 线下自提免运费</p>
                    </div>
                    <div class="header-quick-bar">
                        <el-button plain size="default" @click="$router.push('/wanted')">没找到？去求购广场</el-button>
                        <el-button type="primary" size="default" icon="Plus" @click="$router.push('/release')">发布闲置</el-button>
                    </div>
                </div>

                <!-- 6大校园分类标签 -->
                <div class="category-bar">
                    <button
                        type="button"
                        class="cat-pill"
                        :class="{ active: labelName === '0' }"
                        @click="handleCategoryChange('0')">
                        <el-icon><Grid /></el-icon>
                        <span>全部闲置</span>
                    </button>
                    <button
                        v-for="cat in categories"
                        :key="cat.value"
                        type="button"
                        class="cat-pill"
                        :class="{ active: labelName === String(cat.value) }"
                        @click="handleCategoryChange(String(cat.value))">
                        <el-icon><component :is="cat.icon" /></el-icon>
                        <span>{{ cat.label }}</span>
                    </button>
                </div>

                <!-- 多维组合筛选栏 -->
                <el-card class="filter-bar-card" shadow="never">
                    <div class="filter-bar">
                        <div class="filter-group">
                            <span class="filter-label">价格：</span>
                            <el-input-number
                                v-model="filters.minPrice"
                                :min="0"
                                :controls="false"
                                placeholder="最低价"
                                size="small"
                                style="width: 90px;" />
                            <span class="price-sep">-</span>
                            <el-input-number
                                v-model="filters.maxPrice"
                                :min="0"
                                :controls="false"
                                placeholder="最高价"
                                size="small"
                                style="width: 90px;" />
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">成色：</span>
                            <el-select v-model="filters.itemCondition" clearable placeholder="全部成色" size="small" style="width: 118px;" @change="applyFilters">
                                <el-option v-for="c in conditions" :key="c" :label="c" :value="c" />
                            </el-select>
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">时间：</span>
                            <el-select v-model="filters.days" clearable placeholder="全部时间" size="small" style="width: 110px;" @change="applyFilters">
                                <el-option label="近 3 天" :value="3" />
                                <el-option label="近 7 天" :value="7" />
                                <el-option label="近 30 天" :value="30" />
                            </el-select>
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">排序：</span>
                            <el-select v-model="filters.sortBy" size="small" style="width: 132px;" @change="applyFilters">
                                <el-option label="最新发布" value="latest" />
                                <el-option label="价格从低到高" value="price_asc" />
                                <el-option label="价格从高到低" value="price_desc" />
                            </el-select>
                        </div>

                        <div class="filter-actions">
                            <el-button type="primary" size="small" icon="Filter" @click="applyFilters">筛选</el-button>
                            <el-button size="small" icon="Refresh" @click="resetFilters">重置</el-button>
                        </div>
                    </div>
                </el-card>

                <!-- 商品卡片网格 -->
                <div class="items-container" v-loading="loading">
                    <el-empty v-if="!loading && idleList.length === 0" description="当前筛选条件下暂无校园闲置，换个条件试试吧" />
                    <el-row :gutter="20" v-else>
                        <el-col :xs="24" :sm="12" :md="6" v-for="(idle, index) in idleList" :key="idle.id || index">
                            <div class="item-card" @click="toDetails(idle)">
                                <div class="item-image-container">
                                    <el-image class="item-image" :src="idle.imgUrl" fit="cover">
                                        <template #error>
                                            <div class="image-slot">
                                                <el-icon><Picture /></el-icon>
                                                <span>暂无图片</span>
                                            </div>
                                        </template>
                                    </el-image>
                                    <span class="condition-tag" v-if="idle.itemCondition">{{ idle.itemCondition }}</span>
                                </div>
                                <div class="item-content">
                                    <div class="item-cat-row">
                                        <span class="item-cat-label">{{ getCategoryName(idle.idleLabel) }}</span>
                                        <span class="item-time-short">{{ idle.timeStr }}</span>
                                    </div>
                                    <h3 class="item-title">{{ idle.idleName }}</h3>
                                    <div class="item-meta">
                                        <div class="item-price" v-if="Number(idle.idlePrice) > 0">
                                            <span class="yen">¥</span>{{ idle.idlePrice }}
                                        </div>
                                        <div class="item-price free" v-else>校园公告 / 面议</div>
                                        <div class="item-place" :title="idle.idlePlace">
                                            <el-icon><Location /></el-icon> {{ idle.idlePlace }}
                                        </div>
                                    </div>
                                    <div class="user-info" v-if="idle.user" @click.stop="toUserProfile(idle.userId)">
                                        <el-avatar :size="24" :src="idle.user.avatar"></el-avatar>
                                        <div class="user-nickname">{{ idle.user.nickname }}</div>
                                        <span v-if="idle.user.authStatus === 2" class="auth-dot-tag">已认证</span>
                                        <span class="credit-mini" v-if="idle.user.creditScore != null">{{ idle.user.creditScore }}分</span>
                                    </div>
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </div>

                <!-- 分页 -->
                <div class="pagination-container">
                    <el-pagination
                        background
                        @current-change="handleCurrentChange"
                        v-model:current-page="currentPage"
                        :page-size="8"
                        layout="total, prev, pager, next, jumper"
                        :total="totalItem">
                    </el-pagination>
                </div>
            </div>
            <app-foot></app-foot>
        </app-body>
    </div>
</template>

<script>
import AppHead from '../common/AppHeader.vue';
import AppBody from '../common/AppPageBody.vue';
import AppFoot from '../common/AppFoot.vue';
import {
  CAMPUS_CATEGORIES,
  ITEM_CONDITIONS,
  getCategoryName,
  safeParsePictureList,
  formatTimeStr
} from '../../utils/campus';

export default {
  name: 'index',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      labelName: '0',
      idleList: [],
      currentPage: 1,
      totalItem: 0,
      loading: false,
      categories: CAMPUS_CATEGORIES,
      conditions: ITEM_CONDITIONS,
      filters: {
        minPrice: null,
        maxPrice: null,
        itemCondition: '',
        days: null,
        sortBy: 'latest'
      }
    };
  },
  created() {
    this.syncFromRoute(this.$route.query);
    this.fetchItems();
  },
  watch: {
    '$route.query'(q) {
      this.syncFromRoute(q);
      this.fetchItems();
    }
  },
  methods: {
    getCategoryName,
    syncFromRoute(q) {
      this.labelName = q.labelName ? String(q.labelName) : '0';
      this.currentPage = parseInt(q.page, 10) || 1;
    },
    fetchItems() {
      this.loading = true;
      const params = {
        page: this.currentPage,
        nums: 8,
        sortBy: this.filters.sortBy || 'latest'
      };
      if (Number(this.labelName) > 0) {
        params.idleLabel = Number(this.labelName);
      }
      if (this.filters.minPrice !== null && this.filters.minPrice !== '' && this.filters.minPrice !== undefined) {
        params.minPrice = this.filters.minPrice;
      }
      if (this.filters.maxPrice !== null && this.filters.maxPrice !== '' && this.filters.maxPrice !== undefined) {
        params.maxPrice = this.filters.maxPrice;
      }
      if (this.filters.itemCondition) {
        params.itemCondition = this.filters.itemCondition;
      }
      if (this.filters.days) {
        params.days = this.filters.days;
      }

      this.$api.findIdleTiem(params).then(res => {
        if (res.status_code === 1 && res.data) {
          const list = res.data.list || [];
          this.idleList = list.map(item => {
            const pics = safeParsePictureList(item.pictureList);
            return {
              ...item,
              timeStr: formatTimeStr(item.releaseTime),
              imgUrl: pics.length > 0 ? pics[0] : ''
            };
          });
          this.totalItem = res.data.count || 0;
        }
      }).catch(() => {
        this.$message.error('获取数据失败，请稍后重试');
      }).finally(() => {
        this.loading = false;
      });
    },
    handleCategoryChange(tabName) {
      this.labelName = String(tabName);
      this.currentPage = 1;
      this.$router.replace({ query: { page: 1, labelName: this.labelName } });
    },
    applyFilters() {
      if (
        this.filters.minPrice != null &&
        this.filters.maxPrice != null &&
        Number(this.filters.minPrice) > Number(this.filters.maxPrice)
      ) {
        this.$message.warning('最低价不能高于最高价');
        return;
      }
      this.currentPage = 1;
      this.fetchItems();
    },
    resetFilters() {
      this.filters = {
        minPrice: null,
        maxPrice: null,
        itemCondition: '',
        days: null,
        sortBy: 'latest'
      };
      this.currentPage = 1;
      this.fetchItems();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.$router.replace({ query: { page: val, labelName: this.labelName } });
    },
    toDetails(idle) {
      this.$router.push({ path: '/details', query: { id: idle.id } });
    },
    toUserProfile(userId) {
      if (userId) {
        this.$router.push({ path: '/user-profile', query: { userId } });
      }
    }
  }
};
</script>

<style scoped>
.market-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 14px;
    padding: 4px 2px 16px;
}

.page-title {
    font-size: 22px;
    font-weight: 700;
    color: var(--campus-text, #1c2420);
    margin: 0 0 4px;
    letter-spacing: -0.2px;
}

.page-description {
    font-size: 13.5px;
    color: var(--campus-text-muted, #86918b);
    margin: 0;
}

.header-quick-bar {
    display: flex;
    align-items: center;
    gap: 10px;
}

.category-bar {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    padding: 12px 14px;
    background: #ffffff;
    border: 1px solid var(--campus-border, #e5e8e4);
    border-radius: 10px;
    margin-bottom: 12px;
}

.cat-pill {
    border: 1px solid transparent;
    background: transparent;
    color: var(--campus-text-secondary, #525e58);
    font-size: 13.5px;
    font-weight: 500;
    padding: 6px 13px;
    border-radius: 8px;
    cursor: pointer;
    display: inline-flex;
    align-items: center;
    gap: 5px;
    transition: all 0.16s ease;
}

.cat-pill:hover {
    background-color: var(--campus-surface-muted, #f2f4f2);
    color: var(--campus-text, #1c2420);
}

.cat-pill.active {
    background-color: var(--campus-primary, #137963);
    color: #ffffff;
}

.filter-bar-card {
    margin-bottom: 18px;
    border-radius: 10px;
}

.filter-bar-card :deep(.el-card__body) {
    padding: 12px 16px;
}

.filter-bar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 14px;
}

.filter-group {
    display: flex;
    align-items: center;
    gap: 6px;
}

.filter-label {
    font-size: 13px;
    color: var(--campus-text-secondary, #525e58);
    white-space: nowrap;
}

.price-sep {
    color: var(--campus-text-muted, #86918b);
}

.filter-actions {
    margin-left: auto;
    display: flex;
    gap: 8px;
}

.items-container {
    min-height: 360px;
}

.item-card {
    border-radius: 10px;
    overflow: hidden;
    border: 1px solid var(--campus-border, #e5e8e4);
    box-shadow: var(--campus-shadow-xs);
    transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
    margin-bottom: 20px;
    background: #ffffff;
    cursor: pointer;
}

.item-card:hover {
    transform: translateY(-2px);
    border-color: var(--campus-border-strong, #d5dad4);
    box-shadow: var(--campus-shadow-sm);
}

.item-image-container {
    position: relative;
    aspect-ratio: 4 / 3;
    overflow: hidden;
    background: var(--campus-surface-muted, #f2f4f2);
}

.item-image {
    width: 100%;
    height: 100%;
    transition: transform 0.28s ease;
}

.item-card:hover .item-image {
    transform: scale(1.03);
}

.condition-tag {
    position: absolute;
    top: 10px;
    left: 10px;
    background: rgba(28, 36, 32, 0.72);
    color: #ffffff;
    padding: 2px 8px;
    border-radius: 5px;
    font-size: 11px;
    font-weight: 500;
}

.item-content {
    padding: 12px 14px 13px;
}

.item-cat-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 5px;
    font-size: 11.5px;
}

.item-cat-label {
    color: var(--campus-primary, #137963);
    background: var(--campus-primary-soft, #ecf5f2);
    padding: 1px 7px;
    border-radius: 4px;
    font-weight: 500;
}

.item-time-short {
    color: var(--campus-text-muted, #86918b);
}

.item-title {
    font-size: 15px;
    font-weight: 600;
    color: var(--campus-text, #1c2420);
    margin: 0 0 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.item-meta {
    display: flex;
    justify-content: space-between;
    align-items: baseline;
    gap: 8px;
    margin-bottom: 10px;
}

.item-price {
    font-size: 19px;
    font-weight: 700;
    color: var(--campus-price, #d94a2b);
    letter-spacing: -0.3px;
}

.item-price .yen {
    font-size: 13px;
    margin-right: 1px;
    font-weight: 600;
}

.item-price.free {
    font-size: 13px;
    color: var(--campus-primary, #137963);
}

.item-place {
    font-size: 12px;
    color: var(--campus-text-muted, #86918b);
    max-width: 125px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    display: inline-flex;
    align-items: center;
    gap: 2px;
}

.user-info {
    display: flex;
    align-items: center;
    padding-top: 9px;
    border-top: 1px solid #f0f2ef;
    gap: 6px;
}

.user-nickname {
    font-size: 12.5px;
    color: var(--campus-text-secondary, #525e58);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    flex: 1;
}

.auth-dot-tag {
    font-size: 11px;
    color: #2a8a56;
    background: #eef8f2;
    padding: 1px 6px;
    border-radius: 4px;
    font-weight: 500;
}

.credit-mini {
    font-size: 11.5px;
    color: var(--campus-text-muted, #86918b);
    font-weight: 600;
}

.pagination-container {
    display: flex;
    justify-content: center;
    padding: 16px 0 8px;
}

.image-slot {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: var(--campus-surface-muted, #f2f4f2);
    color: var(--campus-text-muted, #86918b);
    font-size: 12px;
    gap: 4px;
}
</style>
