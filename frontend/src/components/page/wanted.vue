<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="wanted-page">
                <!-- 页头 Banner -->
                <div class="wanted-hero">
                    <div class="hero-left">
                        <h1 class="hero-title">校园<span class="highlight">求购广场</span></h1>
                        <p class="hero-desc">找不到心仪闲置？发布求购需求与预算，让手头有闲置的实名校友主动联系你当面自提</p>
                    </div>
                    <div class="hero-actions">
                        <el-button type="primary" size="large" round icon="Plus" @click="openPublishDialog">
                            发布求购需求
                        </el-button>
                        <el-button size="large" round icon="Back" @click="$router.push('/index')">
                            返回闲置集市
                        </el-button>
                    </div>
                </div>

                <!-- 筛选条 -->
                <el-card class="filter-card" shadow="never">
                    <div class="filter-row">
                        <el-input
                            v-model="query.keyword"
                            placeholder="搜索求购关键词（如高数教材、台灯、键盘）"
                            clearable
                            prefix-icon="Search"
                            style="width: 280px;"
                            @keyup.enter="applySearch" />

                        <el-select v-model="query.categoryLabel" clearable placeholder="全部分类" style="width: 140px;" @change="applySearch">
                            <el-option v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
                        </el-select>

                        <el-radio-group v-model="query.status" @change="applySearch">
                            <el-radio-button :value="1">求购中</el-radio-button>
                            <el-radio-button :value="2">已求到</el-radio-button>
                            <el-radio-button :value="0">全部</el-radio-button>
                        </el-radio-group>

                        <div class="filter-btns">
                            <el-button type="primary" icon="Search" @click="applySearch">搜索</el-button>
                            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
                        </div>
                    </div>
                </el-card>

                <!-- 求购列表 -->
                <div class="wanted-list-wrap" v-loading="loading">
                    <el-empty v-if="!loading && list.length === 0" description="当前暂无符合条件的求购信息，快来发布第一条求购吧！" />
                    <el-row :gutter="18" v-else>
                        <el-col :xs="24" :md="12" v-for="item in list" :key="item.id">
                            <el-card class="wanted-card" shadow="hover" :class="{ fulfilled: item.status === 2 }">
                                <div class="wanted-card-head">
                                    <div class="wanted-tags">
                                        <el-tag :type="item.status === 1 ? 'success' : 'info'" effect="dark" size="small">
                                            {{ item.status === 1 ? '求购中' : '已求到' }}
                                        </el-tag>
                                        <el-tag :type="getCategoryTagType(item.categoryLabel)" effect="plain" size="small">
                                            {{ getCategoryName(item.categoryLabel) }}
                                        </el-tag>
                                        <el-tag type="warning" effect="plain" size="small">
                                            期望 {{ item.itemCondition }}
                                        </el-tag>
                                    </div>
                                    <div class="wanted-budget">
                                        <span class="budget-label">预算上限</span>
                                        <span class="budget-price">¥{{ item.maxPrice }}</span>
                                    </div>
                                </div>

                                <h3 class="wanted-title">{{ item.title }}</h3>
                                <p class="wanted-desc">{{ item.description }}</p>

                                <div class="wanted-meta-line">
                                    <span><el-icon><Location /></el-icon> 期望自提点：{{ item.tradePlace }}</span>
                                    <span><el-icon><Clock /></el-icon> {{ formatTimeStr(item.createTime) }}</span>
                                </div>

                                <div class="wanted-card-foot">
                                    <div class="poster-info" v-if="item.user" @click="toUserProfile(item.userId)">
                                        <el-avatar :size="32" :src="item.user.avatar">
                                            <el-icon><UserFilled /></el-icon>
                                        </el-avatar>
                                        <div>
                                            <div class="poster-name-row">
                                                <span class="poster-name">{{ item.user.nickname }}</span>
                                                <el-tag v-if="item.user.authStatus === 2" size="small" type="success" effect="plain">已认证</el-tag>
                                            </div>
                                            <div class="poster-sub">
                                                {{ item.user.college || '本校学生' }} · 信用 {{ item.user.creditScore ?? 100 }}分
                                            </div>
                                        </div>
                                    </div>

                                    <div class="wanted-ops">
                                        <template v-if="isMine(item)">
                                            <el-button
                                                v-if="item.status === 1"
                                                type="success"
                                                size="small"
                                                plain
                                                round
                                                @click="markFulfilled(item, 2)">
                                                标记已求到
                                            </el-button>
                                            <el-button
                                                v-else
                                                type="primary"
                                                size="small"
                                                plain
                                                round
                                                @click="markFulfilled(item, 1)">
                                                重新开启
                                            </el-button>
                                            <el-button
                                                type="danger"
                                                size="small"
                                                plain
                                                round
                                                @click="deleteItem(item)">
                                                删除
                                            </el-button>
                                        </template>
                                        <el-button
                                            v-else-if="item.status === 1"
                                            type="primary"
                                            round
                                            icon="ChatDotRound"
                                            @click="offerToBuyer(item)">
                                            我有此物 · 私信报价
                                        </el-button>
                                        <el-tag v-else type="info" effect="plain">已完成求购</el-tag>
                                    </div>
                                </div>
                            </el-card>
                        </el-col>
                    </el-row>
                </div>

                <!-- 分页 -->
                <div class="pagination-wrap" v-if="total > 0">
                    <el-pagination
                        background
                        v-model:current-page="query.page"
                        :page-size="query.nums"
                        layout="total, prev, pager, next"
                        :total="total"
                        @current-change="fetchList" />
                </div>

                <!-- 发布求购弹窗 -->
                <el-dialog title="发布校内求购需求" v-model="publishDialogVisible" width="560px" center>
                    <el-alert
                        v-if="$globalData.userInfo.authStatus !== 2"
                        type="warning"
                        show-icon
                        :closable="false"
                        style="margin-bottom: 14px;">
                        <template #title>
                            发布求购需完成校园实名认证，
                            <el-button link type="primary" @click="goVerify">前往实名认证 →</el-button>
                        </template>
                    </el-alert>

                    <el-form :model="form" label-width="100px">
                        <el-form-item label="求购标题" required>
                            <el-input v-model="form.title" maxlength="50" show-word-limit placeholder="如：求购高等数学同济第七版教材 / iPad 手写笔" />
                        </el-form-item>
                        <el-row :gutter="14">
                            <el-col :span="12">
                                <el-form-item label="所属分类" required>
                                    <el-select v-model="form.categoryLabel" placeholder="请选择分类" style="width: 100%;">
                                        <el-option v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
                                    </el-select>
                                </el-form-item>
                            </el-col>
                            <el-col :span="12">
                                <el-form-item label="期望成色">
                                    <el-select v-model="form.itemCondition" style="width: 100%;">
                                        <el-option v-for="cond in conditions" :key="cond" :label="cond" :value="cond" />
                                    </el-select>
                                </el-form-item>
                            </el-col>
                        </el-row>
                        <el-form-item label="最高预算(元)" required>
                            <el-input-number v-model="form.maxPrice" :precision="2" :min="1" :max="99999" :step="10" style="width: 200px;" />
                            <span style="margin-left: 10px; font-size: 12px; color: #909399;">填写您能接受的最高心理价位</span>
                        </el-form-item>
                        <el-form-item label="快选自提点">
                            <el-cascader
                                :options="campusPlaces"
                                v-model="selectedPlace"
                                :separator="' '"
                                placeholder="级联选择宿舍楼栋或校内公共自提点"
                                style="width: 100%;"
                                @change="onPlaceChange" />
                        </el-form-item>
                        <el-form-item label="期望自提点" required>
                            <el-input v-model="form.tradePlace" maxlength="50" placeholder="如：图书馆一楼大厅 / 男生宿舍 11号楼" />
                        </el-form-item>
                        <el-form-item label="求购详情" required>
                            <el-input
                                v-model="form.description"
                                type="textarea"
                                :rows="4"
                                maxlength="500"
                                show-word-limit
                                placeholder="请说明需要的版本、型号、配件要求以及方便面交的时间..." />
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="publishDialogVisible = false">取消</el-button>
                        <el-button type="primary" :loading="submitting" @click="submitWanted">立即发布求购</el-button>
                    </template>
                </el-dialog>
            </div>
            <app-foot></app-foot>
        </app-body>
    </div>
</template>

<script>
import AppHead from '../common/AppHeader.vue';
import AppBody from '../common/AppPageBody.vue';
import AppFoot from '../common/AppFoot.vue';
import campusPlaces from '../common/country-data.js';
import { getCurrentUserId, getUserToken } from '../../utils/auth';
import {
  WANTED_CATEGORIES,
  ITEM_CONDITIONS,
  getCategoryName,
  getCategoryTagType,
  formatTimeStr
} from '../../utils/campus';

export default {
  name: 'wanted',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      loading: false,
      submitting: false,
      list: [],
      total: 0,
      categories: WANTED_CATEGORIES,
      conditions: ITEM_CONDITIONS,
      campusPlaces,
      selectedPlace: [],
      query: {
        keyword: '',
        categoryLabel: null,
        status: 1,
        page: 1,
        nums: 8
      },
      publishDialogVisible: false,
      form: {
        title: '',
        categoryLabel: 2,
        maxPrice: 50,
        itemCondition: '9成新',
        tradePlace: '',
        description: ''
      }
    };
  },
  created() {
    this.fetchList();
  },
  methods: {
    getCategoryName,
    getCategoryTagType,
    formatTimeStr,
    isMine(item) {
      const uid = getCurrentUserId();
      return uid && String(uid) === String(item.userId);
    },
    fetchList() {
      this.loading = true;
      const params = {
        page: this.query.page,
        nums: this.query.nums,
        status: this.query.status
      };
      if (this.query.keyword && this.query.keyword.trim()) {
        params.keyword = this.query.keyword.trim();
      }
      if (this.query.categoryLabel) {
        params.categoryLabel = this.query.categoryLabel;
      }
      this.$api.listWantedItems(params).then(res => {
        this.loading = false;
        if (res.status_code === 1 && res.data) {
          this.list = res.data.list || [];
          this.total = res.data.count || 0;
        }
      }).catch(() => {
        this.loading = false;
      });
    },
    applySearch() {
      this.query.page = 1;
      this.fetchList();
    },
    resetSearch() {
      this.query = {
        keyword: '',
        categoryLabel: null,
        status: 1,
        page: 1,
        nums: 8
      };
      this.fetchList();
    },
    openPublishDialog() {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再发布求购');
        this.$router.push('/login');
        return;
      }
      this.form = {
        title: '',
        categoryLabel: 2,
        maxPrice: 50,
        itemCondition: '9成新',
        tradePlace: '',
        description: ''
      };
      this.selectedPlace = [];
      this.publishDialogVisible = true;
    },
    onPlaceChange(val) {
      if (Array.isArray(val) && val.length > 0) {
        this.form.tradePlace = val.join(' ');
      }
    },
    goVerify() {
      this.publishDialogVisible = false;
      this.$router.push({ path: '/me', query: { verify: '1' } });
    },
    submitWanted() {
      if (!this.form.title.trim() || !this.form.description.trim() || !this.form.tradePlace.trim()) {
        this.$message.warning('请完整填写求购标题、详情描述和期望自提点');
        return;
      }
      this.submitting = true;
      this.$api.createWantedItem({
        title: this.form.title.trim(),
        categoryLabel: this.form.categoryLabel,
        maxPrice: Number(this.form.maxPrice || 0),
        itemCondition: this.form.itemCondition,
        tradePlace: this.form.tradePlace.trim(),
        description: this.form.description.trim()
      }).then(res => {
        this.submitting = false;
        if (res.status_code === 1) {
          this.publishDialogVisible = false;
          this.$message.success('求购需求发布成功！');
          this.query.status = 1;
          this.query.page = 1;
          this.fetchList();
        } else {
          this.$message.error(res.msg || '发布失败');
        }
      }).catch(() => {
        this.submitting = false;
      });
    },
    offerToBuyer(item) {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再私信报价');
        this.$router.push('/login');
        return;
      }
      const prefill = `同学你好，看到你在求购《${item.title}》（预算 ¥${item.maxPrice}），我这边正好有闲置想出，方便沟通下成色和校内自提时间吗？`;
      this.$router.push({
        path: '/message',
        query: {
          peerId: item.userId,
          peerNickname: (item.user && item.user.nickname) || '',
          prefill
        }
      });
    },
    markFulfilled(item, nextStatus) {
      this.$api.updateWantedItem({ id: item.id, status: nextStatus }).then(res => {
        if (res.status_code === 1) {
          this.$message.success(nextStatus === 2 ? '已标记为“已求到”' : '已重新开启求购');
          this.fetchList();
        } else {
          this.$message.error(res.msg || '操作失败');
        }
      });
    },
    deleteItem(item) {
      this.$confirm('确定删除该条求购需求吗？', '提示', { type: 'warning' }).then(() => {
        this.$api.deleteWantedItem(item.id).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已删除');
            this.fetchList();
          }
        });
      }).catch(() => {});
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
.wanted-page {
  min-height: 84vh;
  padding: 20px 0 36px;
}

.wanted-hero {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  padding: 20px 24px;
  margin-bottom: 16px;
  border-radius: 10px;
  background: #ffffff;
  border: 1px solid var(--campus-border, #e5e8e4);
  border-left: 4px solid var(--campus-primary, #137963);
}

.hero-title {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 700;
  color: var(--campus-text, #1c2420);
}

.highlight {
  color: var(--campus-primary, #137963);
}

.hero-desc {
  margin: 0;
  font-size: 13.5px;
  color: var(--campus-text-secondary, #525e58);
}

.hero-actions {
  display: flex;
  gap: 10px;
}

.filter-card {
  margin-bottom: 18px;
  border-radius: 10px;
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.filter-btns {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.wanted-list-wrap {
  min-height: 360px;
}

.wanted-card {
  border-radius: 12px;
  margin-bottom: 18px;
  transition: transform 0.2s;
}

.wanted-card:hover {
  transform: translateY(-3px);
}

.wanted-card.fulfilled {
  opacity: 0.85;
  background: #fafafa;
}

.wanted-card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  gap: 10px;
}

.wanted-tags {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.wanted-budget {
  text-align: right;
  flex-shrink: 0;
}

.budget-label {
  font-size: 11px;
  color: #909399;
  margin-right: 4px;
}

.budget-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--campus-price, #d94a2b);
}

.wanted-title {
  margin: 0 0 8px;
  font-size: 17px;
  font-weight: 700;
  color: #303133;
}

.wanted-desc {
  margin: 0 0 12px;
  font-size: 14px;
  color: #606266;
  line-height: 1.65;
  height: 46px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.wanted-meta-line {
  display: flex;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 12px;
  color: #909399;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f2f5;
  margin-bottom: 12px;
}

.wanted-meta-line span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.wanted-card-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.poster-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.poster-name-row {
  display: flex;
  align-items: center;
  gap: 6px;
}

.poster-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.poster-sub {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.wanted-ops {
  display: flex;
  gap: 8px;
  align-items: center;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
