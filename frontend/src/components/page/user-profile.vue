<template>
  <div>
    <app-head></app-head>
    <app-body>
      <div class="public-profile-page" v-loading="loading">
        <el-card class="hero-card" shadow="hover" v-if="profile.user">
          <div class="hero-content">
            <div class="hero-left">
              <el-avatar :size="96" :src="profile.user.avatar" class="hero-avatar">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <div class="hero-info">
                <div class="hero-name-row">
                  <span class="hero-name">{{ profile.user.nickname }}</span>
                  <el-tag :type="authMeta.type" effect="dark" round size="small">
                    {{ authMeta.text }}
                  </el-tag>
                </div>
                <div class="hero-meta">
                  <span v-if="profile.user.college">
                    <el-icon><OfficeBuilding /></el-icon> {{ profile.user.college }}
                  </span>
                  <span v-if="profile.user.signInTime">
                    <el-icon><Clock /></el-icon> {{ profile.user.signInTime.substring(0, 10) }} 加入校园集市
                  </span>
                </div>
                <div class="hero-actions" v-if="!isSelf">
                  <el-button type="primary" icon="ChatDotRound" round @click="contactUser">
                    站内私信联系
                  </el-button>
                </div>
              </div>
            </div>

            <!-- 个人主页三大核心指标：信用分 / 历史成交 / 好评率 -->
            <div class="credit-panel">
              <div class="credit-box">
                <div class="credit-num">{{ profile.user.creditScore ?? 100 }}</div>
                <div class="credit-label">校园信用分</div>
                <el-tag :type="creditMeta.type" size="small" effect="light">
                  {{ profile.creditLevel || creditMeta.label }}
                </el-tag>
              </div>
              <div class="credit-divider"></div>
              <div class="credit-box">
                <div class="credit-num deal-num">{{ profile.totalDealCount ?? 0 }}</div>
                <div class="credit-label">历史成交笔数</div>
                <span class="review-count">售出 {{ profile.soldCount ?? 0 }} · 购入 {{ profile.boughtCount ?? 0 }}</span>
              </div>
              <div class="credit-divider"></div>
              <div class="credit-box">
                <div class="credit-num good-rate">{{ profile.goodRate ?? 100 }}%</div>
                <div class="credit-label">交易好评率</div>
                <span class="review-count">共 {{ profile.reviews.length }} 条评价</span>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="content-card" shadow="hover">
          <el-tabs v-model="activeTab" type="border-card">
            <el-tab-pane :label="`在售闲置 (${profile.onlineItems.length})`" name="items">
              <div v-if="profile.onlineItems.length === 0" class="empty-block">
                <el-empty description="该同学暂时没有在售闲置" />
              </div>
              <el-row :gutter="20" v-else>
                <el-col
                  :xs="24"
                  :sm="12"
                  :md="6"
                  v-for="item in profile.onlineItems"
                  :key="item.id">
                  <div class="item-card" @click="toDetails(item.id)">
                    <div class="item-img-wrap">
                      <el-image :src="item.imgUrl" fit="cover" class="item-img">
                        <template #error>
                          <div class="img-slot"><el-icon><Picture /></el-icon></div>
                        </template>
                      </el-image>
                      <span class="cat-badge">{{ getCategoryName(item.idleLabel) }}</span>
                      <span class="cond-badge" v-if="item.itemCondition">{{ item.itemCondition }}</span>
                    </div>
                    <div class="item-body">
                      <div class="item-name">{{ item.idleName }}</div>
                      <div class="item-meta">
                        <span class="item-price" v-if="item.idlePrice > 0">¥{{ item.idlePrice }}</span>
                        <span class="item-price free" v-else>公告/面议</span>
                        <span class="item-place">{{ item.idlePlace }}</span>
                      </div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </el-tab-pane>

            <!-- 历史成交展示 -->
            <el-tab-pane :label="`历史成交 (${profile.soldOrders.length})`" name="deals">
              <div v-if="profile.soldOrders.length === 0" class="empty-block">
                <el-empty description="暂无历史成交记录" />
              </div>
              <el-row :gutter="20" v-else>
                <el-col
                  :xs="24"
                  :sm="12"
                  :md="6"
                  v-for="deal in profile.soldOrders"
                  :key="deal.id">
                  <div class="item-card sold-card" @click="deal.idleItem && toDetails(deal.idleItem.id)">
                    <div class="item-img-wrap">
                      <el-image :src="deal.imgUrl" fit="cover" class="item-img">
                        <template #error>
                          <div class="img-slot"><el-icon><Picture /></el-icon></div>
                        </template>
                      </el-image>
                      <span class="sold-stamp">已售出</span>
                      <span class="cond-badge" v-if="deal.idleItem && deal.idleItem.itemCondition">{{ deal.idleItem.itemCondition }}</span>
                    </div>
                    <div class="item-body">
                      <div class="item-name">{{ (deal.idleItem && deal.idleItem.idleName) || '校园闲置' }}</div>
                      <div class="item-meta">
                        <span class="item-price">成交价 ¥{{ deal.orderPrice }}</span>
                        <span class="item-place">{{ formatShortDate(deal.finishTime || deal.createTime) }}</span>
                      </div>
                    </div>
                  </div>
                </el-col>
              </el-row>
            </el-tab-pane>

            <el-tab-pane :label="`历史交易评价 (${profile.reviews.length})`" name="reviews">
              <div v-if="profile.reviews.length === 0" class="empty-block">
                <el-empty description="暂无历史交易评价" />
              </div>
              <div v-else class="review-list">
                <div v-for="rev in profile.reviews" :key="rev.id" class="review-item">
                  <el-avatar :size="44" :src="rev.reviewer && rev.reviewer.avatar">
                    <el-icon><UserFilled /></el-icon>
                  </el-avatar>
                  <div class="review-main">
                    <div class="review-top">
                      <span class="reviewer-name">{{ (rev.reviewer && rev.reviewer.nickname) || '校园用户' }}</span>
                      <el-tag size="small" :type="rev.reviewerRole === 'BUYER' ? 'primary' : 'success'" effect="plain">
                        {{ rev.reviewerRole === 'BUYER' ? '来自买家' : '来自卖家' }}
                      </el-tag>
                      <el-rate :model-value="Number(rev.rating)" disabled size="small" />
                      <el-tag
                        size="small"
                        :type="rev.creditDelta >= 0 ? 'success' : 'danger'"
                        effect="light">
                        信用分 {{ rev.creditDelta >= 0 ? `+${rev.creditDelta}` : rev.creditDelta }}
                      </el-tag>
                      <span class="review-time">{{ formatTimeStr(rev.createTime) }}</span>
                    </div>
                    <div class="review-content">{{ rev.content }}</div>
                    <div class="review-item-ref" v-if="rev.idleItem" @click="toDetails(rev.idleItem.id)">
                      关联商品：{{ rev.idleItem.idleName }} →
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </div>
      <app-foot></app-foot>
    </app-body>
  </div>
</template>

<script>
import AppHead from '../common/AppHeader.vue';
import AppBody from '../common/AppPageBody.vue';
import AppFoot from '../common/AppFoot.vue';
import { getCurrentUserId, getUserToken } from '../../utils/auth';
import {
  getAuthStatusMeta,
  getCreditLevel,
  getCategoryName,
  safeParsePictureList,
  formatTimeStr
} from '../../utils/campus';

export default {
  name: 'user-profile',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      loading: false,
      activeTab: 'items',
      profile: {
        user: null,
        creditLevel: '信用优秀',
        goodRate: 100,
        soldCount: 0,
        boughtCount: 0,
        totalDealCount: 0,
        onlineItems: [],
        soldOrders: [],
        reviews: []
      }
    };
  },
  computed: {
    authMeta() {
      return getAuthStatusMeta(this.profile.user && this.profile.user.authStatus);
    },
    creditMeta() {
      return getCreditLevel(this.profile.user && this.profile.user.creditScore);
    },
    isSelf() {
      const myId = getCurrentUserId();
      return myId && this.profile.user && String(this.profile.user.id) === String(myId);
    }
  },
  watch: {
    '$route.query.userId'() {
      this.fetchProfile();
    }
  },
  created() {
    this.fetchProfile();
  },
  methods: {
    getCategoryName,
    formatTimeStr,
    formatShortDate(val) {
      if (!val || typeof val !== 'string') return '';
      return val.substring(0, 10);
    },
    fetchProfile() {
      const userId = this.$route.query.userId;
      if (!userId) {
        this.$message.warning('缺少用户参数');
        this.$router.replace('/index');
        return;
      }
      this.loading = true;
      this.$api.getUserProfile({ userId }).then(res => {
        this.loading = false;
        if (res.status_code === 1 && res.data) {
          const data = res.data;
          const items = (data.onlineItems || []).map(it => {
            const pics = safeParsePictureList(it.pictureList);
            return { ...it, imgUrl: pics[0] || '' };
          });
          const soldOrders = (data.soldOrders || []).map(ord => {
            const pics = ord.idleItem ? safeParsePictureList(ord.idleItem.pictureList) : [];
            return { ...ord, imgUrl: pics[0] || '' };
          });
          this.profile = {
            user: data.user,
            creditLevel: data.creditLevel,
            goodRate: data.goodRate,
            soldCount: data.soldCount || 0,
            boughtCount: data.boughtCount || 0,
            totalDealCount: data.totalDealCount || 0,
            onlineItems: items,
            soldOrders,
            reviews: data.reviews || []
          };
        } else {
          this.$message.error(res.msg || '获取用户主页失败');
        }
      }).catch(() => {
        this.loading = false;
        this.$message.error('加载失败，请稍后重试');
      });
    },
    toDetails(id) {
      this.$router.push({ path: '/details', query: { id } });
    },
    contactUser() {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再发送私信');
        this.$router.push('/login');
        return;
      }
      this.$router.push({
        path: '/message',
        query: {
          peerId: this.profile.user.id,
          peerNickname: this.profile.user.nickname
        }
      });
    }
  }
};
</script>

<style scoped>
.public-profile-page {
  min-height: 82vh;
  padding: 20px 0 36px;
}

.hero-card {
  margin-bottom: 20px;
  border-radius: 12px;
  background: #ffffff;
}

.hero-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.hero-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.hero-avatar {
  border: 2px solid var(--campus-border, #e5e8e4);
}

.hero-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.hero-name {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: #606266;
  margin-bottom: 12px;
}

.hero-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.credit-panel {
  display: flex;
  align-items: center;
  background: var(--campus-bg, #f6f7f5);
  border: 1px solid var(--campus-border, #e5e8e4);
  border-radius: 10px;
  padding: 14px 20px;
  gap: 20px;
}

.credit-box {
  text-align: center;
  min-width: 96px;
}

.credit-num {
  font-size: 30px;
  font-weight: 700;
  color: #137963;
  line-height: 1.1;
}

.credit-num.deal-num {
  color: #e6a23c;
}

.credit-num.good-rate {
  color: #67c23a;
}

.credit-label {
  font-size: 12px;
  color: #909399;
  margin: 4px 0 6px;
}

.review-count {
  font-size: 12px;
  color: #606266;
}

.credit-divider {
  width: 1px;
  height: 54px;
  background: #ebeef5;
}

.content-card {
  border-radius: 12px;
}

.item-card {
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid #ebeef5;
  margin-bottom: 18px;
  cursor: pointer;
  transition: transform 0.25s, box-shadow 0.25s;
  background: #fff;
}

.item-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.sold-card {
  opacity: 0.94;
}

.item-img-wrap {
  position: relative;
  height: 165px;
  background: #f5f7fa;
}

.item-img {
  width: 100%;
  height: 100%;
}

.img-slot {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
  font-size: 28px;
}

.cat-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(64, 158, 255, 0.88);
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
}

.sold-stamp {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(245, 108, 108, 0.92);
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  padding: 3px 10px;
  border-radius: 12px;
}

.cond-badge {
  position: absolute;
  bottom: 8px;
  left: 8px;
  background: rgba(230, 162, 60, 0.9);
  color: #fff;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
}

.item-body {
  padding: 12px;
}

.item-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 8px;
}

.item-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: 700;
}

.item-price.free {
  color: #137963;
  font-size: 13px;
}

.item-place {
  font-size: 12px;
  color: #909399;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.review-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  border: 1px solid #f0f2f5;
  border-radius: 10px;
  background: #fafafa;
}

.review-main {
  flex: 1;
}

.review-top {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 8px;
}

.reviewer-name {
  font-weight: 600;
  color: #303133;
}

.review-time {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}

.review-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.review-item-ref {
  margin-top: 8px;
  font-size: 12px;
  color: #137963;
  cursor: pointer;
}

.review-item-ref:hover {
  text-decoration: underline;
}
</style>
