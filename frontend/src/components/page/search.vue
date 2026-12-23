<template>
    <div>
        <app-head :searchInput="searchValue"></app-head>
        <app-body>
            <div class="search-page">
                <div class="search-summary">
                    <span class="summary-title">
                        关键词「<b>{{ searchValue || '全部闲置' }}</b>」共检索到 <b>{{ totalItem }}</b> 件校园闲置
                    </span>
                </div>

                <!-- 多维筛选栏 -->
                <el-card class="filter-bar-card" shadow="never">
                    <div class="filter-bar">
                        <div class="filter-group">
                            <span class="filter-label">分类：</span>
                            <el-select v-model="filters.idleLabel" clearable placeholder="全部分类" size="small" style="width: 118px;" @change="applyFilters">
                                <el-option v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
                            </el-select>
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">价格：</span>
                            <el-input-number v-model="filters.minPrice" :min="0" :controls="false" placeholder="最低" size="small" style="width: 82px;" />
                            <span class="price-sep">-</span>
                            <el-input-number v-model="filters.maxPrice" :min="0" :controls="false" placeholder="最高" size="small" style="width: 82px;" />
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">成色：</span>
                            <el-select v-model="filters.itemCondition" clearable placeholder="全部成色" size="small" style="width: 115px;" @change="applyFilters">
                                <el-option v-for="c in conditions" :key="c" :label="c" :value="c" />
                            </el-select>
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">时间：</span>
                            <el-select v-model="filters.days" clearable placeholder="不限" size="small" style="width: 100px;" @change="applyFilters">
                                <el-option label="近 3 天" :value="3" />
                                <el-option label="近 7 天" :value="7" />
                                <el-option label="近 30 天" :value="30" />
                            </el-select>
                        </div>

                        <div class="filter-group">
                            <span class="filter-label">排序：</span>
                            <el-select v-model="filters.sortBy" size="small" style="width: 128px;" @change="applyFilters">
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

                <!-- 检索结果 -->
                <div v-loading="loading" class="results-wrap">
                    <el-empty v-if="!loading && idleList.length === 0" description="暂无匹配的校园闲置物品" />
                    <el-row :gutter="20" v-else>
                        <el-col :xs="24" :sm="12" :md="6" v-for="(idle, index) in idleList" :key="idle.id || index">
                            <div class="item-card" @click="toDetails(idle)">
                                <div class="item-img-wrap">
                                    <el-image class="item-img" :src="idle.imgUrl" fit="cover">
                                        <template #error>
                                            <div class="image-slot">
                                                <el-icon><Picture /></el-icon> 无图
                                            </div>
                                        </template>
                                    </el-image>
                                    <span class="cat-badge">{{ getCategoryName(idle.idleLabel) }}</span>
                                    <span class="cond-badge" v-if="idle.itemCondition">{{ idle.itemCondition }}</span>
                                </div>
                                <div class="item-body">
                                    <div class="idle-title">{{ idle.idleName }}</div>
                                    <div class="item-meta">
                                        <span class="idle-price" v-if="Number(idle.idlePrice) > 0">¥{{ idle.idlePrice }}</span>
                                        <span class="idle-price free" v-else>公告 / 面议</span>
                                        <span class="idle-place"><el-icon><Location /></el-icon> {{ idle.idlePlace }}</span>
                                    </div>
                                    <div class="idle-time">{{ idle.timeStr }}</div>
                                    <div class="user-info" v-if="idle.user" @click.stop="toUserProfile(idle.userId)">
                                        <el-avatar :size="26" :src="idle.user.avatar"></el-avatar>
                                        <span class="user-nickname">{{ idle.user.nickname }}</span>
                                        <el-tag v-if="idle.user.authStatus === 2" size="small" type="success" effect="plain">已认证</el-tag>
                                    </div>
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </div>

                <div class="fenye">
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
  name: 'search',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      loading: false,
      idleList: [],
      currentPage: 1,
      searchValue: '',
      totalItem: 0,
      categories: CAMPUS_CATEGORIES,
      conditions: ITEM_CONDITIONS,
      filters: {
        idleLabel: null,
        minPrice: null,
        maxPrice: null,
        itemCondition: '',
        days: null,
        sortBy: 'latest'
      }
    };
  },
  created() {
    this.searchValue = this.$route.query.searchValue || '';
    this.currentPage = parseInt(this.$route.query.page, 10) || 1;
    this.findIdleItems();
  },
  watch: {
    '$route.query'(q) {
      this.searchValue = q.searchValue || '';
      this.currentPage = parseInt(q.page, 10) || 1;
      this.findIdleItems();
    }
  },
  methods: {
    getCategoryName,
    findIdleItems() {
      this.loading = true;
      const params = {
        page: this.currentPage,
        nums: 8,
        findValue: this.searchValue,
        sortBy: this.filters.sortBy || 'latest'
      };
      if (this.filters.idleLabel) params.idleLabel = this.filters.idleLabel;
      if (this.filters.minPrice !== null && this.filters.minPrice !== '' && this.filters.minPrice !== undefined) {
        params.minPrice = this.filters.minPrice;
      }
      if (this.filters.maxPrice !== null && this.filters.maxPrice !== '' && this.filters.maxPrice !== undefined) {
        params.maxPrice = this.filters.maxPrice;
      }
      if (this.filters.itemCondition) params.itemCondition = this.filters.itemCondition;
      if (this.filters.days) params.days = this.filters.days;

      this.$api.findIdleTiem(params).then(res => {
        if (res.status_code === 1 && res.data) {
          const list = res.data.list || [];
          this.idleList = list.map(it => {
            const pics = safeParsePictureList(it.pictureList);
            return {
              ...it,
              timeStr: formatTimeStr(it.releaseTime),
              imgUrl: pics.length > 0 ? pics[0] : ''
            };
          });
          this.totalItem = res.data.count || 0;
        }
      }).catch(() => {
        this.$message.error('搜索失败，请稍后重试');
      }).finally(() => {
        this.loading = false;
      });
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
      this.findIdleItems();
    },
    resetFilters() {
      this.filters = {
        idleLabel: null,
        minPrice: null,
        maxPrice: null,
        itemCondition: '',
        days: null,
        sortBy: 'latest'
      };
      this.currentPage = 1;
      this.findIdleItems();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.$router.replace({ query: { page: val, searchValue: this.searchValue } });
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
.search-page {
    min-height: 84vh;
    padding: 18px 0 30px;
}

.search-summary {
    margin-bottom: 14px;
    font-size: 15px;
    color: #606266;
}

.filter-bar-card {
    margin-bottom: 18px;
    border-radius: 10px;
}

.filter-bar {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
}

.filter-group {
    display: flex;
    align-items: center;
    gap: 6px;
}

.filter-label {
    font-size: 13px;
    color: #606266;
}

.price-sep {
    color: #909399;
}

.filter-actions {
    margin-left: auto;
    display: flex;
    gap: 8px;
}

.results-wrap {
    min-height: 360px;
}

.item-card {
    border-radius: 10px;
    overflow: hidden;
    border: 1px solid #ebeef5;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.06);
    margin-bottom: 20px;
    background: #fff;
    cursor: pointer;
    transition: all 0.25s;
}

.item-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 18px rgba(0, 0, 0, 0.12);
}

.item-img-wrap {
    position: relative;
    height: 170px;
    background: #f5f7fa;
}

.item-img {
    width: 100%;
    height: 100%;
}

.image-slot {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    font-size: 12px;
}

.cat-badge {
    position: absolute;
    top: 8px;
    right: 8px;
    background: rgba(19, 121, 99, 0.88);
    color: #fff;
    padding: 2px 8px;
    border-radius: 5px;
    font-size: 11px;
}

.cond-badge {
    position: absolute;
    bottom: 8px;
    left: 8px;
    background: rgba(28, 36, 32, 0.72);
    color: #fff;
    padding: 2px 8px;
    border-radius: 5px;
    font-size: 11px;
}

.item-body {
    padding: 12px;
}

.idle-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    margin-bottom: 8px;
}

.item-meta {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
}

.idle-price {
    font-size: 17px;
    font-weight: 700;
    color: var(--campus-price, #d94a2b);
}

.idle-price.free {
    font-size: 13px;
    color: var(--campus-primary, #137963);
}

.idle-place {
    font-size: 12px;
    color: #606266;
    max-width: 115px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.idle-time {
    color: #909399;
    font-size: 12px;
    margin-bottom: 8px;
}

.user-info {
    display: flex;
    align-items: center;
    gap: 6px;
    padding-top: 8px;
    border-top: 1px solid #f0f2f5;
}

.user-nickname {
    font-size: 12px;
    color: #606266;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.fenye {
    display: flex;
    justify-content: center;
    padding: 20px 0;
}
</style>
