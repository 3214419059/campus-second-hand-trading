<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="idle-details-container">
                <!-- 商品详情卡片 -->
                <el-card class="product-card" shadow="hover">
                    <!-- 卖家信用名片与操作区 -->
                    <div class="details-header">
                        <div class="details-header-user-info" @click="toSellerProfile">
                            <el-avatar :size="72" :src="idleItemInfo.user.avatar" class="user-avatar"></el-avatar>
                            <div class="user-info-text">
                                <div class="seller-name-row">
                                    <span class="details-header-user-info-nickname">{{ idleItemInfo.user.nickname }}</span>
                                    <el-tag :type="sellerAuthMeta.type" effect="dark" round size="small">
                                        {{ sellerAuthMeta.text }}
                                    </el-tag>
                                    <el-tag :type="sellerCreditMeta.type" effect="plain" round size="small">
                                        信用 {{ idleItemInfo.user.creditScore ?? 100 }}分 · {{ sellerCreditMeta.label }}
                                    </el-tag>
                                </div>
                                <div class="details-header-user-info-time">
                                    <span v-if="idleItemInfo.user.college">
                                        <el-icon><OfficeBuilding /></el-icon> {{ idleItemInfo.user.college }} ·
                                    </span>
                                    <el-icon><Clock /></el-icon>
                                    {{ idleItemInfo.user.signInTime ? idleItemInfo.user.signInTime.substring(0, 10) : '' }} 加入
                                    <span class="profile-link-hint">查看TA的主页 →</span>
                                </div>
                            </div>
                        </div>

                        <div class="details-header-buy" :class="{ 'owner-controls': isMaster }">
                            <div v-show="Number(idleItemInfo.idlePrice) > 0" class="product-price">
                                <span class="price-symbol">¥</span>{{ idleItemInfo.idlePrice }}
                            </div>
                            <div v-if="idleItemInfo.idleStatus === 4" class="product-status locked-status">
                                <el-icon><Lock /></el-icon> 交易中 · 卖家已接单锁定
                            </div>
                            <div v-else-if="idleItemInfo.idleStatus === 5" class="product-status sold-status">
                                <el-icon><CircleCheckFilled /></el-icon> 该闲置已售出并自动下架
                            </div>
                            <div v-else-if="!isMaster && idleItemInfo.idleStatus !== 1" class="product-status">
                                <el-icon><Warning /></el-icon> 闲置已下架或暂不可购买
                            </div>
                            <div class="action-buttons">
                                <el-button
                                    v-if="!isMaster && idleItemInfo.idleStatus === 1"
                                    type="success"
                                    icon="ChatDotRound"
                                    round
                                    @click="contactSeller">
                                    联系卖家
                                </el-button>
                                <el-button
                                    v-show="Number(idleItemInfo.idlePrice) > 0"
                                    v-if="!isMaster && idleItemInfo.idleStatus === 1"
                                    type="danger"
                                    icon="ShoppingCart"
                                    round
                                    @click="buyButton(idleItemInfo)">
                                    立即购买
                                </el-button>
                                <el-button
                                    v-show="Number(idleItemInfo.idlePrice) > 0"
                                    v-if="!isMaster && idleItemInfo.idleStatus === 1"
                                    :type="isFavorite ? 'warning' : 'primary'"
                                    :icon="isFavorite ? 'StarFilled' : 'Star'"
                                    plain
                                    round
                                    @click="favoriteButton(idleItemInfo)">
                                    {{ isFavorite ? '已收藏' : '收藏' }}
                                </el-button>
                                <el-button
                                    v-if="!isMaster"
                                    type="info"
                                    plain
                                    icon="WarningFilled"
                                    round
                                    @click="openReportDialog">
                                    举报
                                </el-button>

                                <!-- 卖家本人管理按钮 -->
                                <el-button
                                    v-if="isMaster && idleItemInfo.idleStatus !== 4 && idleItemInfo.idleStatus !== 5"
                                    type="primary"
                                    plain
                                    icon="Edit"
                                    round
                                    @click="$router.push({ path: '/release', query: { editId: idleItemInfo.id } })">
                                    编辑商品
                                </el-button>
                                <el-button
                                    v-if="isMaster && idleItemInfo.idleStatus === 1"
                                    type="danger"
                                    icon="Download"
                                    round
                                    @click="changeStatus(idleItemInfo, 2)">
                                    下架
                                </el-button>
                                <el-button
                                    v-if="isMaster && (idleItemInfo.idleStatus === 2 || idleItemInfo.idleStatus === 3)"
                                    type="success"
                                    icon="Upload"
                                    round
                                    @click="changeStatus(idleItemInfo, 1)">
                                    上架发布
                                </el-button>
                                <el-button
                                    v-if="isMaster && (idleItemInfo.idleStatus === 4 || idleItemInfo.idleStatus === 5)"
                                    type="primary"
                                    plain
                                    icon="Document"
                                    round
                                    @click="$router.push({ path: '/me', query: { tab: '4' } })">
                                    查看出售订单
                                </el-button>
                            </div>
                        </div>
                    </div>

                    <el-divider></el-divider>

                    <!-- 商品详情信息 -->
                    <div class="details-info">
                        <div class="details-info-title">
                            <span class="product-name">{{ idleItemInfo.idleName }}</span>
                            <el-tag v-if="idleItemInfo.idleLabel" :type="getCategoryTagType(idleItemInfo.idleLabel)">
                                {{ getCategoryName(idleItemInfo.idleLabel) }}
                            </el-tag>
                            <el-tag v-if="idleItemInfo.itemCondition" type="warning" effect="plain">
                                {{ idleItemInfo.itemCondition }}
                            </el-tag>
                            <el-tag v-if="idleItemInfo.idleStatus === 4" type="warning" effect="dark">
                                交易锁定中
                            </el-tag>
                            <el-tag v-else-if="idleItemInfo.idleStatus === 5" type="danger" effect="dark">
                                已售出
                            </el-tag>
                        </div>

                        <div class="product-location" v-if="idleItemInfo.idlePlace">
                            <el-icon><Location /></el-icon> 校内自提点：{{ idleItemInfo.idlePlace }}
                        </div>

                        <div class="details-info-main" v-html="idleItemInfo.idleDetails"></div>
                    </div>

                    <!-- 商品图片轮播 -->
                    <div class="details-picture">
                        <el-carousel
                            v-if="idleItemInfo.pictureList && idleItemInfo.pictureList.length > 0"
                            :interval="4000"
                            type="card"
                            height="380px"
                            indicator-position="outside">
                            <el-carousel-item v-for="(imgUrl, i) in idleItemInfo.pictureList" :key="i">
                                <el-image
                                    :src="imgUrl"
                                    fit="contain"
                                    class="carousel-image"
                                    :preview-src-list="idleItemInfo.pictureList">
                                </el-image>
                            </el-carousel-item>
                        </el-carousel>

                        <div v-else class="no-images">
                            <el-icon><Picture /></el-icon>
                            <p>暂无商品图片</p>
                        </div>
                    </div>
                </el-card>

                <!-- 公开留言板 -->
                <el-card class="message-card" shadow="hover" id="replyMessageLocation">
                    <template #header>
                        <div class="message-header">
                            <span><el-icon><ChatLineRound /></el-icon> 公开留言板</span>
                            <el-badge :value="messageList.length" :max="99" class="message-badge" type="primary" />
                        </div>
                    </template>

                    <div class="message-send">
                        <div v-if="isReply" class="reply-info">
                            <el-tag type="info" closable @close="cancelReply">
                                回复 @{{ replyData.toUserNickname }}：{{ replyData.toMessage }}
                            </el-tag>
                        </div>
                        <el-input
                            type="textarea"
                            :rows="3"
                            placeholder="公开提问商品细节，或点击上方「联系卖家」发起私信..."
                            v-model="messageContent"
                            maxlength="200"
                            show-word-limit
                            class="message-input">
                        </el-input>
                        <div class="message-send-button">
                            <el-button type="primary" icon="Promotion" @click="sendMessage" round>发送留言</el-button>
                        </div>
                    </div>

                    <div class="message-list">
                        <div v-if="messageList.length === 0" class="no-messages">
                            <el-icon><ChatDotSquare /></el-icon>
                            <p>暂无公开留言，快来提问吧！</p>
                        </div>

                        <el-timeline v-else>
                            <el-timeline-item
                                v-for="(mes, index) in messageList"
                                :key="mes.id || index"
                                :timestamp="mes.createTime"
                                placement="top"
                                :color="index % 2 === 0 ? '#137963' : '#67C23A'">
                                <el-card class="message-item-card" shadow="hover">
                                    <div class="message-container-list">
                                        <div class="message-container-list-left">
                                            <el-avatar
                                                :size="46"
                                                :src="mes.fromU && mes.fromU.avatar"
                                                style="cursor: pointer;"
                                                @click="toProfileById(mes.userId)">
                                            </el-avatar>
                                            <div class="message-container-list-text">
                                                <div class="message-nickname">
                                                    <span style="cursor: pointer;" @click="toProfileById(mes.userId)">
                                                        {{ mes.fromU && mes.fromU.nickname }}
                                                    </span>
                                                    <span v-if="mes.toU && mes.toU.nickname" class="reply-to">
                                                        回复 <strong>@{{ mes.toU.nickname }}</strong>：
                                                        <span class="quoted-message" v-if="mes.toM && mes.toM.content">
                                                            {{ mes.toM.content.substring(0, 12) }}{{ mes.toM.content.length > 12 ? '...' : '' }}
                                                        </span>
                                                    </span>
                                                </div>
                                                <div class="message-content" v-html="mes.content"></div>
                                            </div>
                                        </div>
                                        <div class="message-container-list-right">
                                            <el-button link type="primary" icon="ChatDotRound" @click="replyMessage(index)">回复</el-button>
                                        </div>
                                    </div>
                                </el-card>
                            </el-timeline-item>
                        </el-timeline>
                    </div>
                </el-card>

                <!-- 确认下单弹窗（支持校内当面交易 / 在线模拟支付与约定自提时间） -->
                <el-dialog title="确认下单 · 校内自提" v-model="orderDialogVisible" width="500px" center>
                    <el-alert
                        title="下单后系统将第一时间通知卖家，卖家点击「接单」后即为您锁定商品！"
                        type="info"
                        show-icon
                        :closable="false"
                        style="margin-bottom: 14px;" />
                    <el-form :model="orderForm" label-width="96px">
                        <el-form-item label="交易商品">
                            <b>{{ idleItemInfo.idleName }}</b>
                        </el-form-item>
                        <el-form-item label="交易金额" required>
                            <el-input-number
                                v-model="orderForm.orderPrice"
                                :precision="2"
                                :min="0.01"
                                :max="999999"
                                style="width: 180px;" />
                            <span style="margin-left: 10px; font-size: 12px; color: #909399;">
                                原价 ¥{{ idleItemInfo.idlePrice }}（若已议价可填协商价）
                            </span>
                        </el-form-item>
                        <el-form-item label="交易方式" required>
                            <el-radio-group v-model="orderForm.tradeType">
                                <el-radio :value="1">校内当面交易（推荐）</el-radio>
                                <el-radio :value="2">在线模拟支付</el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item label="约定自提时间">
                            <el-select
                                v-model="orderForm.meetupTime"
                                allow-create
                                filterable
                                placeholder="选择或填写方便当面自提的时间"
                                style="width: 100%;">
                                <el-option v-for="t in meetupTimeOptions" :key="t" :label="t" :value="t" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="下单备注">
                            <el-input
                                v-model="orderForm.orderRemark"
                                type="textarea"
                                :rows="2"
                                maxlength="200"
                                show-word-limit
                                placeholder="可注明约定自提点、议价说明或验货需求（选填）" />
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="orderDialogVisible = false">取消</el-button>
                        <el-button type="danger" :loading="orderSubmitting" @click="confirmCreateOrder">提交订单</el-button>
                    </template>
                </el-dialog>

                <!-- 违规举报弹窗 -->
                <el-dialog title="举报违规商品" v-model="reportDialogVisible" width="500px" center>
                    <el-form :model="reportForm" label-width="90px">
                        <el-form-item label="举报类型" required>
                            <el-select v-model="reportForm.reasonType" placeholder="请选择举报原因" style="width: 100%;">
                                <el-option v-for="r in reportReasons" :key="r" :label="r" :value="r" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="详细说明" required>
                            <el-input
                                type="textarea"
                                :rows="4"
                                v-model="reportForm.reasonDetail"
                                maxlength="400"
                                show-word-limit
                                placeholder="请具体说明该商品存在的违规情况，管理员核实后将下架商品并扣除卖家信用分" />
                        </el-form-item>
                        <el-form-item label="举证截图">
                            <el-upload
                                :action="uploadUrl"
                                :headers="uploadHeaders"
                                :limit="3"
                                :on-success="handleReportImgSuccess"
                                :on-remove="handleReportImgRemove"
                                accept="image/*"
                                list-type="picture-card">
                                <el-icon><Plus /></el-icon>
                            </el-upload>
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="reportDialogVisible = false">取消</el-button>
                        <el-button type="danger" :loading="reportSubmitting" @click="submitReport">提交举报</el-button>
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
import { getCurrentUserId, getUserToken, getUploadHeaders } from '../../utils/auth';
import {
  API_BASE_URL,
  REPORT_REASONS,
  MEETUP_TIME_OPTIONS,
  getCategoryName,
  getCategoryTagType,
  getAuthStatusMeta,
  getCreditLevel,
  safeParsePictureList
} from '../../utils/campus';

export default {
  name: 'idle-details',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      uploadUrl: `${API_BASE_URL}/file`,
      uploadHeaders: getUploadHeaders(),
      orderDialogVisible: false,
      orderSubmitting: false,
      meetupTimeOptions: MEETUP_TIME_OPTIONS,
      orderForm: {
        orderPrice: 0,
        tradeType: 1,
        meetupTime: '今天下课后 17:30 - 19:00',
        orderRemark: ''
      },
      reportReasons: REPORT_REASONS,
      reportDialogVisible: false,
      reportSubmitting: false,
      reportForm: {
        reasonType: '',
        reasonDetail: '',
        evidenceList: []
      },
      messageContent: '',
      toUser: null,
      toMessage: null,
      isReply: false,
      replyData: {
        toUserNickname: '',
        toMessage: ''
      },
      messageList: [],
      idleItemInfo: {
        id: '',
        idleName: '',
        idleDetails: '',
        pictureList: [],
        idlePrice: 0,
        idlePlace: '',
        idleLabel: '',
        itemCondition: '',
        idleStatus: -1,
        userId: '',
        user: {
          avatar: '',
          nickname: '',
          signInTime: '',
          college: '',
          authStatus: 0,
          creditScore: 100
        }
      },
      isMaster: false,
      isFavorite: false,
      favoriteId: 0
    };
  },
  computed: {
    sellerAuthMeta() {
      return getAuthStatusMeta(this.idleItemInfo.user && this.idleItemInfo.user.authStatus);
    },
    sellerCreditMeta() {
      return getCreditLevel(this.idleItemInfo.user && this.idleItemInfo.user.creditScore);
    }
  },
  created() {
    this.loadDetails();
  },
  watch: {
    '$route.query.id'() {
      this.loadDetails();
    }
  },
  methods: {
    getCategoryName,
    getCategoryTagType,
    loadDetails() {
      const id = this.$route.query.id;
      if (!id) return;
      this.$api.getIdleItem({ id }).then(res => {
        if (res.data) {
          const lines = (res.data.idleDetails || '').split(/\r?\n/);
          res.data.idleDetails = lines.map(l => `<p>${l}</p>`).join('');
          res.data.pictureList = safeParsePictureList(res.data.pictureList);
          if (!res.data.user) {
            res.data.user = { avatar: '', nickname: '校园用户', signInTime: '', authStatus: 0, creditScore: 100 };
          }
          this.idleItemInfo = res.data;
          const userId = getCurrentUserId();
          this.isMaster = Boolean(userId && String(userId) === String(this.idleItemInfo.userId));
          if (getUserToken()) {
            this.checkFavorite();
          } else {
            this.isFavorite = false;
          }
          this.getAllIdleMessage();
        }
        window.scrollTo({ top: 0, behavior: 'smooth' });
      });
    },
    toSellerProfile() {
      this.toProfileById(this.idleItemInfo.userId);
    },
    toProfileById(userId) {
      if (userId) {
        this.$router.push({ path: '/user-profile', query: { userId } });
      }
    },
    contactSeller() {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再联系卖家');
        this.$router.push('/login');
        return;
      }
      this.$router.push({
        path: '/message',
        query: {
          peerId: this.idleItemInfo.userId,
          idleId: this.idleItemInfo.id,
          peerNickname: this.idleItemInfo.user.nickname
        }
      });
    },
    openReportDialog() {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再举报商品');
        this.$router.push('/login');
        return;
      }
      this.reportForm = { reasonType: '', reasonDetail: '', evidenceList: [] };
      this.reportDialogVisible = true;
    },
    handleReportImgSuccess(res) {
      if (res && res.status_code === 1 && res.data) {
        this.reportForm.evidenceList.push(res.data);
      }
    },
    handleReportImgRemove(file) {
      const url = file && file.response && file.response.data;
      if (!url) return;
      const idx = this.reportForm.evidenceList.indexOf(url);
      if (idx !== -1) this.reportForm.evidenceList.splice(idx, 1);
    },
    submitReport() {
      if (!this.reportForm.reasonType || !this.reportForm.reasonDetail.trim()) {
        this.$message.warning('请选择举报类型并填写详细说明');
        return;
      }
      this.reportSubmitting = true;
      this.$api.submitReport({
        idleId: this.idleItemInfo.id,
        reasonType: this.reportForm.reasonType,
        reasonDetail: this.reportForm.reasonDetail.trim(),
        evidenceUrls: JSON.stringify(this.reportForm.evidenceList)
      }).then(res => {
        this.reportSubmitting = false;
        if (res.status_code === 1) {
          this.reportDialogVisible = false;
          this.$message.success('举报已提交，感谢共同维护校园交易环境');
        } else {
          this.$message.error(res.msg || '举报提交失败');
        }
      }).catch(() => {
        this.reportSubmitting = false;
        this.$message.error('网络异常，请稍后重试');
      });
    },
    getAllIdleMessage() {
      this.$api.getAllIdleMessage({ idleId: this.idleItemInfo.id }).then(res => {
        if (res.status_code === 1) {
          this.messageList = res.data || [];
        }
      }).catch(() => {});
    },
    checkFavorite() {
      this.$api.checkFavorite({ idleId: this.idleItemInfo.id }).then(res => {
        if (!res.data) {
          this.isFavorite = false;
        } else {
          this.isFavorite = true;
          this.favoriteId = res.data;
        }
      });
    },
    replyMessage(index) {
      const targetEl = document.getElementById('replyMessageLocation');
      if (targetEl) {
        const top = targetEl.getBoundingClientRect().top + window.scrollY - 100;
        window.scrollTo({ top, behavior: 'smooth' });
      }
      const m = this.messageList[index];
      this.isReply = true;
      this.replyData.toUserNickname = (m.fromU && m.fromU.nickname) || '';
      this.replyData.toMessage = (m.content || '').substring(0, 12) + ((m.content || '').length > 12 ? '...' : '');
      this.toUser = m.userId;
      this.toMessage = m.id;
    },
    changeStatus(idle, status) {
      this.$api.updateIdleItem({ id: idle.id, idleStatus: status }).then(res => {
        if (res.status_code === 1) {
          this.idleItemInfo.idleStatus = status;
          this.$message.success(status === 1 ? '商品已上架发布' : '商品已下架');
        } else {
          this.$message.error(res.msg || '操作失败');
        }
      });
    },
    buyButton(idleItemInfo) {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再下单购买');
        this.$router.push('/login');
        return;
      }
      this.orderForm = {
        orderPrice: Number(idleItemInfo.idlePrice || 0),
        tradeType: 1,
        meetupTime: '今天下课后 17:30 - 19:00',
        orderRemark: ''
      };
      this.orderDialogVisible = true;
    },
    confirmCreateOrder() {
      if (!this.orderForm.orderPrice || Number(this.orderForm.orderPrice) <= 0) {
        this.$message.warning('请确认有效的交易金额');
        return;
      }
      this.orderSubmitting = true;
      this.$api.addOrder({
        idleId: this.idleItemInfo.id,
        orderPrice: Number(this.orderForm.orderPrice),
        tradeType: this.orderForm.tradeType,
        meetupTime: this.orderForm.meetupTime,
        orderRemark: this.orderForm.orderRemark
      }).then(res => {
        this.orderSubmitting = false;
        if (res.status_code === 1 && res.data) {
          this.orderDialogVisible = false;
          this.$message.success('下单成功！已通知卖家接单锁定商品');
          this.$router.push({ path: '/order', query: { id: res.data.id } });
        } else {
          this.$message.error(res.msg || '下单失败');
        }
      }).catch(() => {
        this.orderSubmitting = false;
      });
    },
    favoriteButton(idleItemInfo) {
      if (!getUserToken()) {
        this.$message.warning('请先登录');
        this.$router.push('/login');
        return;
      }
      if (this.isFavorite) {
        this.$api.deleteFavorite({ id: this.favoriteId }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已取消收藏');
            this.isFavorite = false;
          } else {
            this.$message.error(res.msg);
          }
        });
      } else {
        this.$api.addFavorite({ idleId: idleItemInfo.id }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已加入收藏');
            this.isFavorite = true;
            this.favoriteId = res.data;
          } else {
            this.$message.error(res.msg);
          }
        });
      }
    },
    cancelReply() {
      this.isReply = false;
      this.toUser = this.idleItemInfo.userId;
      this.toMessage = null;
      this.replyData.toUserNickname = '';
      this.replyData.toMessage = '';
    },
    sendMessage() {
      if (!getUserToken()) {
        this.$message.warning('请先登录后再留言');
        this.$router.push('/login');
        return;
      }
      const content = this.messageContent.trim();
      if (!content) {
        this.$message.error('留言内容不能为空');
        return;
      }
      if (this.toUser == null) {
        this.toUser = this.idleItemInfo.userId;
      }
      const contentHtml = content.split(/\r?\n/).join('<br>');
      this.$api.sendMessage({
        idleId: this.idleItemInfo.id,
        content: contentHtml,
        toUser: this.toUser,
        toMessage: this.toMessage
      }).then(res => {
        if (res.status_code === 1) {
          this.$message.success('留言成功');
          this.messageContent = '';
          this.cancelReply();
          this.getAllIdleMessage();
        } else {
          this.$message.error('留言失败：' + (res.msg || ''));
        }
      });
    }
  }
};
</script>

<style scoped>
.idle-details-container {
    min-height: 85vh;
    padding: 20px 0;
}

.product-card, .message-card {
    margin-bottom: 26px;
    border-radius: 12px;
}

.details-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 0;
    flex-wrap: wrap;
    gap: 16px;
}

.details-header-user-info {
    display: flex;
    align-items: center;
    cursor: pointer;
    padding: 6px 10px;
    border-radius: 10px;
    transition: background-color 0.2s;
}

.details-header-user-info:hover {
    background-color: #f5f9ff;
}

.user-avatar {
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    border: 2px solid #fff;
}

.user-info-text {
    margin-left: 14px;
}

.seller-name-row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 8px;
}

.details-header-user-info-nickname {
    font-weight: 700;
    font-size: 18px;
    color: #303133;
}

.details-header-user-info-time {
    font-size: 13px;
    color: #909399;
    display: flex;
    align-items: center;
    gap: 5px;
}

.profile-link-hint {
    color: #137963;
    margin-left: 8px;
    font-weight: 500;
}

.details-header-buy {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
}

.product-price {
    font-size: 26px;
    font-weight: 700;
    color: #f56c6c;
    margin-bottom: 12px;
}

.price-symbol {
    font-size: 16px;
    margin-right: 2px;
}

.product-status {
    color: #f56c6c;
    font-size: 14px;
    margin-bottom: 10px;
    display: flex;
    align-items: center;
    gap: 4px;
    font-weight: 600;
}

.product-status.locked-status {
    color: #e6a23c;
}

.product-status.sold-status {
    color: #67c23a;
}

.action-buttons {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.details-info {
    padding: 14px 0;
}

.details-info-title {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    margin-bottom: 12px;
}

.product-name {
    font-size: 24px;
    font-weight: 700;
    color: #303133;
}

.product-location {
    font-size: 14px;
    color: #606266;
    margin-bottom: 16px;
    display: flex;
    align-items: center;
    gap: 6px;
}

.details-info-main {
    font-size: 15px;
    color: #606266;
    line-height: 1.8;
    background-color: #f8f9fa;
    padding: 18px;
    border-radius: 8px;
    margin-bottom: 18px;
}

.details-picture {
    margin: 10px 0 20px;
}

.carousel-image {
    height: 100%;
    width: 100%;
}

.no-images {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background-color: #f5f7fa;
    height: 240px;
    color: #909399;
    border-radius: 8px;
}

.message-header {
    display: flex;
    align-items: center;
    font-size: 17px;
    font-weight: 600;
    gap: 6px;
}

.message-badge {
    margin-left: 6px;
}

.message-send {
    margin-bottom: 24px;
}

.reply-info {
    margin-bottom: 10px;
}

.message-input {
    margin-bottom: 10px;
}

.message-send-button {
    display: flex;
    justify-content: flex-end;
}

.no-messages {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 130px;
    color: #909399;
}

.message-container-list {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
}

.message-container-list-left {
    display: flex;
    flex: 1;
}

.message-container-list-text {
    margin-left: 14px;
    flex: 1;
}

.message-nickname {
    font-weight: 600;
    font-size: 15px;
    color: #303133;
    margin-bottom: 6px;
}

.reply-to {
    font-size: 13px;
    font-weight: normal;
    color: #606266;
    margin-left: 8px;
}

.quoted-message {
    color: #909399;
    font-style: italic;
}

.message-content {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
}
</style>
