<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="message-center-page">
                <el-tabs v-model="activeTab" type="border-card" class="msg-tabs" @tab-change="onTabChange">
                    <!-- Tab 1: 站内实时私信 IM（含议价与约定自提点） -->
                    <el-tab-pane name="chat">
                        <template #label>
                            <el-icon class="tab-ic"><ChatDotRound /></el-icon>
                            站内实时私信
                            <el-badge v-if="$globalData.unreadSummary.chatUnread > 0" :value="$globalData.unreadSummary.chatUnread" :max="99" style="margin-left: 4px;" />
                        </template>

                        <div class="im-layout">
                            <!-- 左侧会话列表 -->
                            <div class="im-sidebar">
                                <div class="im-sidebar-header">
                                    <span>最近会话 ({{ sessions.length }})</span>
                                    <el-tag size="small" :type="wsConnected ? 'success' : 'info'" effect="plain">
                                        {{ wsConnected ? '实时在线' : '离线降级' }}
                                    </el-tag>
                                </div>
                                <div class="session-list">
                                    <div v-if="sessions.length === 0" class="empty-sessions">
                                        暂无私信会话，去商品详情页或求购广场点击「联系卖家 / 私信报价」开始沟通吧
                                    </div>
                                    <div
                                        v-for="s in sessions"
                                        :key="s.peerId"
                                        class="session-item"
                                        :class="{ active: activePeerId === s.peerId }"
                                        @click="selectSession(s)">
                                        <el-badge :value="s.unreadCount" :hidden="!s.unreadCount" :max="99">
                                            <el-avatar :size="44" :src="s.peerAvatar">
                                                <el-icon><UserFilled /></el-icon>
                                            </el-avatar>
                                        </el-badge>
                                        <div class="session-meta">
                                            <div class="session-top">
                                                <span class="peer-name">{{ s.peerNickname || '校园用户' }}</span>
                                                <span class="session-time">{{ formatShortTime(s.lastTime) }}</span>
                                            </div>
                                            <div class="session-last">{{ s.lastContent || '点击发起对话' }}</div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <!-- 右侧聊天主窗 -->
                            <div class="im-main">
                                <div v-if="!activePeerId" class="im-empty-main">
                                    <el-icon size="56" color="#c0c4cc"><ChatLineRound /></el-icon>
                                    <p>请选择左侧会话开始校内实时沟通与议价</p>
                                </div>

                                <template v-else>
                                    <!-- 会话顶栏 -->
                                    <div class="im-chat-header">
                                        <div class="chat-peer-info">
                                            <span class="chat-peer-name">{{ activePeerNickname }}</span>
                                            <el-tag v-if="activeSession && activeSession.peerAuthStatus === 2" size="small" type="success" effect="plain">
                                                校内已认证
                                            </el-tag>
                                        </div>
                                        <el-button link type="primary" @click="toUserProfile(activePeerId)">查看 TA 的主页 →</el-button>
                                    </div>

                                    <!-- 关联商品条（支持直连下单与发起议价） -->
                                    <div v-if="activeIdleItem" class="linked-idle-bar" @click="toDetails(activeIdleItem.id)">
                                        <el-image :src="activeIdleItem.imgUrl" fit="cover" class="linked-img">
                                            <template #error><div class="linked-img-err"><el-icon><Picture /></el-icon></div></template>
                                        </el-image>
                                        <div class="linked-info">
                                            <div class="linked-name">
                                                {{ activeIdleItem.idleName }}
                                                <el-tag v-if="activeIdleItem.idleStatus === 4" size="small" type="warning" effect="dark" style="margin-left: 6px;">交易锁定</el-tag>
                                                <el-tag v-else-if="activeIdleItem.idleStatus === 5" size="small" type="danger" effect="dark" style="margin-left: 6px;">已售出</el-tag>
                                            </div>
                                            <div class="linked-price">
                                                <span v-if="Number(activeIdleItem.idlePrice) > 0">¥{{ activeIdleItem.idlePrice }}</span>
                                                <span v-else>校园公告</span>
                                                <span class="linked-place" v-if="activeIdleItem.idlePlace"> · {{ activeIdleItem.idlePlace }}</span>
                                            </div>
                                        </div>
                                        <div class="linked-actions" @click.stop>
                                            <el-button
                                                v-if="canBuyerOrderLinkedIdle"
                                                size="small"
                                                type="warning"
                                                plain
                                                round
                                                @click="openBargainDialog">
                                                发起议价
                                            </el-button>
                                            <el-button
                                                v-if="canBuyerOrderLinkedIdle"
                                                size="small"
                                                type="danger"
                                                round
                                                @click="openQuickOrderDialog(Number(activeIdleItem.idlePrice), '')">
                                                直接下单
                                            </el-button>
                                            <el-button size="small" type="primary" plain round @click="toDetails(activeIdleItem.id)">
                                                查看详情
                                            </el-button>
                                        </div>
                                    </div>

                                    <!-- 消息记录区 -->
                                    <div class="im-messages" ref="msgScrollBox">
                                        <div v-if="chatMessages.length === 0" class="no-chat-yet">
                                            暂无聊天记录，可发起议价、约定校内自提点或使用快捷短语快速打招呼~
                                        </div>
                                        <div
                                            v-for="msg in chatMessages"
                                            :key="msg.id || msg._tmpId"
                                            class="msg-row"
                                            :class="isMyMessage(msg) ? 'mine' : 'theirs'">
                                            <el-avatar
                                                v-if="!isMyMessage(msg)"
                                                :size="36"
                                                :src="(msg.sender && msg.sender.avatar) || (activeSession && activeSession.peerAvatar)"
                                                class="msg-avatar" />
                                            <div class="msg-bubble-wrap">
                                                <!-- 议价卡片消息（msgType === 4） -->
                                                <div v-if="msg.msgType === 4" class="bargain-card">
                                                    <div class="bargain-head">
                                                        <span class="bargain-title"><el-icon><PriceTag /></el-icon> 校内议价申请</span>
                                                        <el-tag size="small" :type="bargainStatusMeta(msg).type" effect="dark">
                                                            {{ bargainStatusMeta(msg).text }}
                                                        </el-tag>
                                                    </div>
                                                    <div class="bargain-item-name" v-if="parseBargain(msg).idleName">
                                                        商品：{{ parseBargain(msg).idleName }}
                                                    </div>
                                                    <div class="bargain-price-row">
                                                        期望成交价：<span class="bargain-price">¥{{ parseBargain(msg).price }}</span>
                                                    </div>
                                                    <div class="bargain-note" v-if="parseBargain(msg).note">
                                                        说明：{{ parseBargain(msg).note }}
                                                    </div>
                                                    <div class="bargain-note" v-if="parseBargain(msg).replyNote">
                                                        回复：{{ parseBargain(msg).replyNote }}
                                                    </div>
                                                    <!-- 接收方（卖家）响应按钮 -->
                                                    <div
                                                        v-if="!isMyMessage(msg) && parseBargain(msg).status === 'PENDING'"
                                                        class="bargain-actions">
                                                        <el-button size="small" type="success" round @click="handleRespondBargain(msg, true)">
                                                            同意此议价
                                                        </el-button>
                                                        <el-button size="small" type="danger" plain round @click="handleRespondBargain(msg, false)">
                                                            婉拒
                                                        </el-button>
                                                    </div>
                                                    <!-- 议价达成后：买家一键按协商价下单 -->
                                                    <div
                                                        v-else-if="isMyMessage(msg) && parseBargain(msg).status === 'ACCEPTED' && canBuyerOrderLinkedIdle"
                                                        class="bargain-actions">
                                                        <el-button
                                                            size="small"
                                                            type="danger"
                                                            round
                                                            icon="ShoppingCart"
                                                            @click="openQuickOrderDialog(Number(parseBargain(msg).price), `IM议价达成：¥${parseBargain(msg).price}`)">
                                                            按议价 ¥{{ parseBargain(msg).price }} 立即下单
                                                        </el-button>
                                                    </div>
                                                </div>

                                                <!-- 普通文本 / 自提约定气泡 -->
                                                <div v-else class="msg-bubble" :class="{ 'pickup-bubble': msg.msgType === 3 }">
                                                    <div v-if="msg.msgType === 3" class="pickup-tag">
                                                        <el-icon><Location /></el-icon> 校内自提约定
                                                    </div>
                                                    <div class="msg-text">{{ msg.content }}</div>
                                                </div>
                                                <div class="msg-time">{{ formatTimeStr(msg.createTime) }}</div>
                                            </div>
                                            <el-avatar
                                                v-if="isMyMessage(msg)"
                                                :size="36"
                                                :src="$globalData.userInfo.avatar"
                                                class="msg-avatar" />
                                        </div>
                                    </div>

                                    <!-- 校内自提快捷短语 -->
                                    <div class="quick-phrases-bar">
                                        <span class="quick-title">快捷短语：</span>
                                        <el-tag
                                            v-for="(phrase, idx) in quickPhrases"
                                            :key="idx"
                                            size="small"
                                            effect="plain"
                                            class="phrase-chip"
                                            @click="sendQuickPhrase(phrase)">
                                            {{ phrase }}
                                        </el-tag>
                                    </div>

                                    <!-- 输入发送栏 -->
                                    <div class="im-input-area">
                                        <el-input
                                            v-model="chatInput"
                                            type="textarea"
                                            :rows="2"
                                            resize="none"
                                            maxlength="500"
                                            placeholder="输入消息，按 Enter 发送（Shift+Enter 换行）..."
                                            @keydown.enter.exact.prevent="handleSendChat(1)" />
                                        <div class="send-btn-col">
                                            <el-button type="primary" icon="Promotion" :loading="sending" @click="handleSendChat(1)">
                                                发送
                                            </el-button>
                                            <div class="mini-tool-btns">
                                                <el-button type="success" plain size="small" @click="openMeetupCardDialog">
                                                    约自提点
                                                </el-button>
                                                <el-button
                                                    v-if="activeIdleItem && Number(activeIdleItem.idlePrice) > 0"
                                                    type="warning"
                                                    plain
                                                    size="small"
                                                    @click="openBargainDialog">
                                                    议价
                                                </el-button>
                                            </div>
                                        </div>
                                    </div>
                                </template>
                            </div>
                        </div>
                    </el-tab-pane>

                    <!-- Tab 2: 新订单与交易动态提醒 -->
                    <el-tab-pane name="ORDER">
                        <template #label>
                            <el-icon class="tab-ic"><ShoppingBag /></el-icon>
                            订单提醒
                            <el-badge v-if="$globalData.unreadSummary.orderUnread > 0" :value="$globalData.unreadSummary.orderUnread" :max="99" style="margin-left: 4px;" />
                        </template>
                        <div class="notify-toolbar">
                            <span class="notify-tip">实时接收新订单、卖家接单锁定、拒单/取消、当面交接与确认收货通知</span>
                            <el-button type="primary" link @click="markAllRead('ORDER')">全部标为已读</el-button>
                        </div>
                        <div class="notify-list">
                            <el-empty v-if="orderNotifications.length === 0" description="暂无订单与交易提醒" />
                            <div
                                v-for="n in orderNotifications"
                                :key="n.id"
                                class="notify-card"
                                :class="{ unread: n.isRead === 0 }"
                                @click="openNotification(n)">
                                <div class="notify-card-head">
                                    <span class="unread-dot" v-if="n.isRead === 0"></span>
                                    <el-tag size="small" type="warning" effect="plain">订单动态</el-tag>
                                    <span class="notify-title">{{ n.title }}</span>
                                    <span class="notify-time">{{ formatTimeStr(n.createTime) }}</span>
                                </div>
                                <div class="notify-content">{{ n.content }}</div>
                            </div>
                        </div>
                    </el-tab-pane>

                    <!-- Tab 3: 新评价与信用分提醒 -->
                    <el-tab-pane name="REVIEW">
                        <template #label>
                            <el-icon class="tab-ic"><StarFilled /></el-icon>
                            新评价提醒
                            <el-badge v-if="$globalData.unreadSummary.reviewUnread > 0" :value="$globalData.unreadSummary.reviewUnread" :max="99" style="margin-left: 4px;" />
                        </template>
                        <div class="notify-toolbar">
                            <span class="notify-tip">实时接收买家/卖家双向评价与校园信用分变动通知</span>
                            <el-button type="primary" link @click="markAllRead('REVIEW')">全部标为已读</el-button>
                        </div>
                        <div class="notify-list">
                            <el-empty v-if="reviewNotifications.length === 0" description="暂无新评价提醒" />
                            <div
                                v-for="n in reviewNotifications"
                                :key="n.id"
                                class="notify-card"
                                :class="{ unread: n.isRead === 0 }"
                                @click="openNotification(n)">
                                <div class="notify-card-head">
                                    <span class="unread-dot" v-if="n.isRead === 0"></span>
                                    <el-tag size="small" type="success" effect="plain">交易评价</el-tag>
                                    <span class="notify-title">{{ n.title }}</span>
                                    <span class="notify-time">{{ formatTimeStr(n.createTime) }}</span>
                                </div>
                                <div class="notify-content">{{ n.content }}</div>
                            </div>
                        </div>
                    </el-tab-pane>

                    <!-- Tab 4: 新咨询（商品公开留言与系统通知） -->
                    <el-tab-pane name="CONSULT">
                        <template #label>
                            <el-icon class="tab-ic"><Bell /></el-icon>
                            新咨询与留言
                            <el-badge
                                v-if="($globalData.unreadSummary.consultUnread + $globalData.unreadSummary.systemUnread) > 0"
                                :value="$globalData.unreadSummary.consultUnread + $globalData.unreadSummary.systemUnread"
                                :max="99"
                                style="margin-left: 4px;" />
                        </template>

                        <div class="notify-toolbar">
                            <span class="notify-tip">包含商品新咨询通知、议价动态、系统裁决反馈及公开留言记录</span>
                            <el-button type="primary" link @click="markAllRead('CONSULT')">咨询通知全部已读</el-button>
                        </div>

                        <div v-if="consultNotifications.length > 0" class="notify-list" style="margin-bottom: 18px;">
                            <div
                                v-for="n in consultNotifications"
                                :key="n.id"
                                class="notify-card"
                                :class="{ unread: n.isRead === 0 }"
                                @click="openNotification(n)">
                                <div class="notify-card-head">
                                    <span class="unread-dot" v-if="n.isRead === 0"></span>
                                    <el-tag size="small" :type="n.type === 'SYSTEM' ? 'danger' : 'primary'" effect="plain">
                                        {{ n.type === 'SYSTEM' ? '系统通知' : '新咨询' }}
                                    </el-tag>
                                    <span class="notify-title">{{ n.title }}</span>
                                    <span class="notify-time">{{ formatTimeStr(n.createTime) }}</span>
                                </div>
                                <div class="notify-content">{{ n.content }}</div>
                            </div>
                        </div>

                        <el-divider content-position="left">收到的商品公开留言 ({{ meslist.length }})</el-divider>
                        <div class="public-msg-list">
                            <el-empty v-if="meslist.length === 0" description="暂无收到的商品公开留言" />
                            <div
                                v-for="(mes, index) in meslist"
                                :key="mes.id || index"
                                class="message-container-list"
                                @click="toDetails(mes.idle.id)">
                                <div class="message-container-list-left">
                                    <el-avatar :size="50" :src="mes.fromU && mes.fromU.avatar"></el-avatar>
                                    <div class="message-container-list-text">
                                        <div class="message-nickname">{{ mes.fromU && mes.fromU.nickname }}</div>
                                        <div class="message-content">{{ mes.content }}</div>
                                        <div class="message-time">{{ mes.createTime }}</div>
                                    </div>
                                </div>
                                <div class="message-container-list-right" v-if="mes.idle">
                                    <el-image
                                        style="width: 100px; height: 72px; border-radius: 6px;"
                                        :src="mes.idle.imgUrl"
                                        fit="cover">
                                        <template #error><div class="linked-img-err"><el-icon><Picture /></el-icon></div></template>
                                    </el-image>
                                </div>
                            </div>
                        </div>
                    </el-tab-pane>
                </el-tabs>

                <!-- 发起议价弹窗 -->
                <el-dialog title="发起站内议价" v-model="bargainDialogVisible" width="440px" center>
                    <el-form :model="bargainForm" label-width="95px">
                        <el-form-item label="议价商品" v-if="activeIdleItem">
                            <b>{{ activeIdleItem.idleName }}</b>（标价 ¥{{ activeIdleItem.idlePrice }}）
                        </el-form-item>
                        <el-form-item label="期望价格" required>
                            <el-input-number v-model="bargainForm.price" :precision="2" :min="0.01" :max="999999" style="width: 200px;" />
                        </el-form-item>
                        <el-form-item label="议价说明">
                            <el-input
                                v-model="bargainForm.note"
                                type="textarea"
                                :rows="3"
                                maxlength="150"
                                show-word-limit
                                placeholder="如：同学这个价格合适吗？今天下午就能图书馆一楼面交自提" />
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="bargainDialogVisible = false">取消</el-button>
                        <el-button type="warning" @click="sendBargainCard">发送议价卡片</el-button>
                    </template>
                </el-dialog>

                <!-- 约定校内自提点弹窗 -->
                <el-dialog title="发送校内自提约定" v-model="meetupCardDialogVisible" width="460px" center>
                    <el-form :model="meetupCardForm" label-width="92px">
                        <el-form-item label="自提区域">
                            <el-cascader
                                :options="campusPlaces"
                                v-model="meetupCardForm.placeCascader"
                                :separator="' '"
                                placeholder="级联选择宿舍楼栋或公共自提点"
                                style="width: 100%;"
                                @change="onMeetupPlaceChange" />
                        </el-form-item>
                        <el-form-item label="具体地点" required>
                            <el-input v-model="meetupCardForm.place" placeholder="如：图书馆一楼东侧大门 / 一食堂门口" />
                        </el-form-item>
                        <el-form-item label="约定时间" required>
                            <el-select v-model="meetupCardForm.time" allow-create filterable style="width: 100%;" placeholder="选择或填写面交时间">
                                <el-option v-for="t in meetupTimeOptions" :key="t" :label="t" :value="t" />
                            </el-select>
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="meetupCardDialogVisible = false">取消</el-button>
                        <el-button type="success" @click="sendMeetupCard">发送自提约定</el-button>
                    </template>
                </el-dialog>

                <!-- 聊天窗直连下单确认弹窗（支持带入议价达成价格） -->
                <el-dialog title="确认下单 · 校内自提" v-model="quickOrderDialogVisible" width="480px" center>
                    <el-form :model="quickOrderForm" label-width="95px">
                        <el-form-item label="下单商品" v-if="activeIdleItem">
                            <b>{{ activeIdleItem.idleName }}</b>
                        </el-form-item>
                        <el-form-item label="成交金额" required>
                            <el-input-number v-model="quickOrderForm.orderPrice" :precision="2" :min="0.01" :max="999999" style="width: 190px;" />
                        </el-form-item>
                        <el-form-item label="交易方式">
                            <el-radio-group v-model="quickOrderForm.tradeType">
                                <el-radio :value="1">校内当面交易</el-radio>
                                <el-radio :value="2">在线模拟支付</el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item label="自提时间">
                            <el-select v-model="quickOrderForm.meetupTime" allow-create filterable style="width: 100%;">
                                <el-option v-for="t in meetupTimeOptions" :key="t" :label="t" :value="t" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="下单备注">
                            <el-input v-model="quickOrderForm.orderRemark" maxlength="200" placeholder="可备注议价金额或校内自提点" />
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="quickOrderDialogVisible = false">取消</el-button>
                        <el-button type="danger" :loading="quickOrderSubmitting" @click="submitQuickOrder">确认提交订单</el-button>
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
import bus from '../common/bus';
import wsClient from '../../utils/wsClient';
import { getCurrentUserId } from '../../utils/auth';
import {
  CAMPUS_QUICK_PHRASES,
  MEETUP_TIME_OPTIONS,
  safeParsePictureList,
  formatTimeStr
} from '../../utils/campus';

export default {
  name: 'message',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      activeTab: 'chat',
      myUserId: '',
      sessions: [],
      activePeerId: null,
      activePeerNickname: '',
      activeIdleId: null,
      activeIdleItem: null,
      chatMessages: [],
      chatInput: '',
      sending: false,
      quickPhrases: CAMPUS_QUICK_PHRASES,
      meetupTimeOptions: MEETUP_TIME_OPTIONS,
      campusPlaces,
      wsConnected: wsClient.isConnected(),
      meslist: [],
      allNotifications: [],
      bargainDialogVisible: false,
      bargainForm: {
        price: 0,
        note: ''
      },
      meetupCardDialogVisible: false,
      meetupCardForm: {
        placeCascader: [],
        place: '图书馆 一楼大厅',
        time: '今天下课后 17:30 - 19:00'
      },
      quickOrderDialogVisible: false,
      quickOrderSubmitting: false,
      quickOrderForm: {
        orderPrice: 0,
        tradeType: 1,
        meetupTime: '今天下课后 17:30 - 19:00',
        orderRemark: ''
      }
    };
  },
  computed: {
    activeSession() {
      return this.sessions.find(s => Number(s.peerId) === Number(this.activePeerId)) || null;
    },
    canBuyerOrderLinkedIdle() {
      return (
        this.activeIdleItem &&
        this.activeIdleItem.idleStatus === 1 &&
        Number(this.activeIdleItem.idlePrice) > 0 &&
        String(this.activeIdleItem.userId) !== String(this.myUserId)
      );
    },
    orderNotifications() {
      return this.allNotifications.filter(n => n.type === 'ORDER');
    },
    reviewNotifications() {
      return this.allNotifications.filter(n => n.type === 'REVIEW');
    },
    consultNotifications() {
      return this.allNotifications.filter(n => n.type === 'CONSULT' || n.type === 'SYSTEM');
    }
  },
  created() {
    this.myUserId = getCurrentUserId();
    if (this.$route.query.tab) {
      this.activeTab = String(this.$route.query.tab);
    }
    if (this.$route.query.prefill) {
      this.chatInput = String(this.$route.query.prefill);
    }
    this.loadPublicMessages();
    this.loadNotifications();
    this.initChatSessions();
    wsClient.connect();
    this.wsConnected = wsClient.isConnected();

    bus.$on('ws-status', this.onWsStatus);
    bus.$on('ws-chat-message', this.onIncomingChatMessage);
    bus.$on('ws-chat-updated', this.onChatMessageUpdated);
    bus.$on('ws-notification', this.onIncomingNotification);
    bus.$on('ws-error', this.onWsError);
  },
  beforeUnmount() {
    bus.$off('ws-status', this.onWsStatus);
    bus.$off('ws-chat-message', this.onIncomingChatMessage);
    bus.$off('ws-chat-updated', this.onChatMessageUpdated);
    bus.$off('ws-notification', this.onIncomingNotification);
    bus.$off('ws-error', this.onWsError);
  },
  methods: {
    formatTimeStr,
    formatShortTime(t) {
      if (!t || typeof t !== 'string') return '';
      return t.length >= 16 ? t.substring(5, 16) : t;
    },
    isMyMessage(msg) {
      return String(msg.senderId) === String(this.myUserId);
    },
    onWsStatus(status) {
      this.wsConnected = Boolean(status);
    },
    onWsError(msg) {
      if (msg) this.$message.error(msg);
    },
    onTabChange(tab) {
      if (tab === 'ORDER' || tab === 'REVIEW' || tab === 'CONSULT') {
        this.loadNotifications();
      }
    },
    loadNotifications() {
      this.$api.getNotifications({ limit: 80 }).then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.allNotifications = res.data;
        }
      }).catch(() => {});
    },
    onIncomingNotification(n) {
      if (!n) return;
      const exists = this.allNotifications.some(item => item.id && n.id && item.id === n.id);
      if (!exists) {
        this.allNotifications.unshift(n);
      }
    },
    openNotification(n) {
      if (n.isRead === 0) {
        n.isRead = 1;
        this.$api.markNotificationRead(n.id).then(() => bus.$emit('refresh-unread')).catch(() => {});
      }
      if (n.relatedUrl) {
        this.$router.push(n.relatedUrl);
      }
    },
    markAllRead(type) {
      this.$api.markAllNotificationsRead({ type }).then(() => {
        this.allNotifications.forEach(n => {
          if (n.type === type || (type === 'CONSULT' && n.type === 'SYSTEM')) {
            n.isRead = 1;
          }
        });
        if (type === 'CONSULT') {
          this.$api.markAllNotificationsRead({ type: 'SYSTEM' }).catch(() => {});
        }
        bus.$emit('refresh-unread');
        this.$message.success('已全部标为已读');
      });
    },
    initChatSessions() {
      const routePeerId = this.$route.query.peerId ? Number(this.$route.query.peerId) : null;
      const routeIdleId = this.$route.query.idleId ? Number(this.$route.query.idleId) : null;
      const routePeerName = this.$route.query.peerNickname || '';

      this.$api.getChatSessions().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.sessions = res.data;
        }
        if (routePeerId && String(routePeerId) !== String(this.myUserId)) {
          let existing = this.sessions.find(s => Number(s.peerId) === routePeerId);
          if (!existing) {
            existing = {
              peerId: routePeerId,
              peerNickname: routePeerName || `同学 #${routePeerId}`,
              peerAvatar: '',
              peerAuthStatus: 0,
              lastIdleId: routeIdleId,
              lastContent: '',
              lastTime: '',
              unreadCount: 0
            };
            this.sessions.unshift(existing);
          }
          this.activeIdleId = routeIdleId || existing.lastIdleId || null;
          this.selectSession(existing, this.activeIdleId);
        } else if (this.sessions.length > 0 && !this.activePeerId) {
          this.selectSession(this.sessions[0]);
        }
      });
    },
    selectSession(session, overrideIdleId = null) {
      this.activePeerId = Number(session.peerId);
      this.activePeerNickname = session.peerNickname || `用户 #${session.peerId}`;
      this.activeIdleId = overrideIdleId || session.lastIdleId || null;
      session.unreadCount = 0;

      if (this.activeIdleId) {
        this.loadLinkedIdle(this.activeIdleId);
      } else {
        this.activeIdleItem = null;
      }

      this.$api.getChatMessages({ peerId: this.activePeerId }).then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.chatMessages = res.data;
          this.scrollToBottom();
          bus.$emit('refresh-unread');
        }
      });
    },
    loadLinkedIdle(idleId) {
      this.$api.getIdleItem({ id: idleId }).then(res => {
        if (res.status_code === 1 && res.data) {
          const pics = safeParsePictureList(res.data.pictureList);
          this.activeIdleItem = {
            ...res.data,
            imgUrl: pics[0] || ''
          };
        }
      }).catch(() => {});
    },
    onIncomingChatMessage(msg) {
      const peerId = String(msg.senderId) === String(this.myUserId)
        ? Number(msg.receiverId)
        : Number(msg.senderId);

      if (Number(this.activePeerId) === peerId) {
        const exists = this.chatMessages.some(m => m.id && msg.id && m.id === msg.id);
        if (!exists) {
          this.chatMessages.push(msg);
          this.scrollToBottom();
        }
        if (String(msg.senderId) !== String(this.myUserId)) {
          this.$api.getChatMessages({ peerId }).then(() => bus.$emit('refresh-unread')).catch(() => {});
        }
      } else {
        bus.$emit('refresh-unread');
      }

      let preview = msg.content;
      if (msg.msgType === 4) {
        const b = this.parseBargain(msg);
        preview = `[议价卡片] 期望成交价 ¥${b.price || ''}`;
      } else if (msg.msgType === 3) {
        preview = `[自提约定] ${msg.content}`;
      }

      const idx = this.sessions.findIndex(s => Number(s.peerId) === peerId);
      const peerObj = String(msg.senderId) === String(this.myUserId) ? msg.receiver : msg.sender;
      if (idx !== -1) {
        const target = this.sessions[idx];
        target.lastContent = preview;
        target.lastTime = msg.createTime;
        if (Number(this.activePeerId) !== peerId && String(msg.senderId) !== String(this.myUserId)) {
          target.unreadCount = (target.unreadCount || 0) + 1;
        }
        this.sessions.splice(idx, 1);
        this.sessions.unshift(target);
      } else {
        this.sessions.unshift({
          peerId,
          peerNickname: (peerObj && peerObj.nickname) || `同学 #${peerId}`,
          peerAvatar: (peerObj && peerObj.avatar) || '',
          peerAuthStatus: (peerObj && peerObj.authStatus) || 0,
          lastIdleId: msg.idleId || null,
          lastContent: preview,
          lastTime: msg.createTime,
          unreadCount: Number(this.activePeerId) === peerId ? 0 : 1
        });
      }
    },
    onChatMessageUpdated(updatedMsg) {
      if (!updatedMsg || !updatedMsg.id) return;
      const idx = this.chatMessages.findIndex(m => m.id === updatedMsg.id);
      if (idx !== -1) {
        this.chatMessages.splice(idx, 1, updatedMsg);
      }
    },
    parseBargain(msg) {
      if (!msg || !msg.content) return {};
      try {
        return JSON.parse(msg.content);
      } catch (e) {
        return { price: '', note: msg.content, status: 'PENDING' };
      }
    },
    bargainStatusMeta(msg) {
      const s = this.parseBargain(msg).status || 'PENDING';
      if (s === 'ACCEPTED') return { text: '已同意议价', type: 'success' };
      if (s === 'REJECTED') return { text: '已婉拒', type: 'danger' };
      return { text: '待对方回复', type: 'warning' };
    },
    openBargainDialog() {
      const basePrice = this.activeIdleItem ? Number(this.activeIdleItem.idlePrice || 0) : 0;
      this.bargainForm = {
        price: basePrice > 5 ? Number((basePrice * 0.9).toFixed(2)) : (basePrice || 10),
        note: '同学可以按这个价格成交吗？今天就能校内自提'
      };
      this.bargainDialogVisible = true;
    },
    sendBargainCard() {
      if (!this.bargainForm.price || Number(this.bargainForm.price) <= 0) {
        this.$message.warning('请输入有效的议价金额');
        return;
      }
      const contentObj = {
        price: Number(this.bargainForm.price).toFixed(2),
        note: (this.bargainForm.note || '').trim(),
        status: 'PENDING',
        idleId: this.activeIdleId || null,
        idleName: this.activeIdleItem ? this.activeIdleItem.idleName : ''
      };
      this.bargainDialogVisible = false;
      this.sendRawMessage(JSON.stringify(contentObj), 4);
    },
    handleRespondBargain(msg, accepted) {
      this.$api.respondBargain({
        messageId: msg.id,
        accepted,
        replyNote: accepted ? '好的，同意按此议价成交，请点击下方按钮直接下单！' : '抱歉，这个价格偏低了，可以再商量下~'
      }).then(res => {
        if (res.status_code === 1 && res.data) {
          this.onChatMessageUpdated(res.data);
          this.$message.success(accepted ? '已同意对方议价' : '已婉拒对方议价');
        } else {
          this.$message.error(res.msg || '操作失败');
        }
      });
    },
    openMeetupCardDialog() {
      this.meetupCardForm = {
        placeCascader: [],
        place: (this.activeIdleItem && this.activeIdleItem.idlePlace) || '图书馆 一楼大厅',
        time: '今天下课后 17:30 - 19:00'
      };
      this.meetupCardDialogVisible = true;
    },
    onMeetupPlaceChange(val) {
      if (Array.isArray(val) && val.length > 0) {
        this.meetupCardForm.place = val.join(' ');
      }
    },
    sendMeetupCard() {
      if (!this.meetupCardForm.place.trim() || !this.meetupCardForm.time) {
        this.$message.warning('请填写校内自提地点和约定时间');
        return;
      }
      const text = `约定校内自提地点：${this.meetupCardForm.place.trim()} ｜ 时间：${this.meetupCardForm.time}（当面验货交接）`;
      this.meetupCardDialogVisible = false;
      this.sendRawMessage(text, 3);
    },
    openQuickOrderDialog(price, remark) {
      if (!this.activeIdleItem) return;
      this.quickOrderForm = {
        orderPrice: Number(price || this.activeIdleItem.idlePrice || 0),
        tradeType: 1,
        meetupTime: '今天下课后 17:30 - 19:00',
        orderRemark: remark || ''
      };
      this.quickOrderDialogVisible = true;
    },
    submitQuickOrder() {
      if (!this.activeIdleItem) return;
      this.quickOrderSubmitting = true;
      this.$api.addOrder({
        idleId: this.activeIdleItem.id,
        orderPrice: Number(this.quickOrderForm.orderPrice),
        tradeType: this.quickOrderForm.tradeType,
        meetupTime: this.quickOrderForm.meetupTime,
        orderRemark: this.quickOrderForm.orderRemark
      }).then(res => {
        this.quickOrderSubmitting = false;
        if (res.status_code === 1 && res.data) {
          this.quickOrderDialogVisible = false;
          this.$message.success('下单成功！已通知卖家接单锁定商品');
          this.$router.push({ path: '/order', query: { id: res.data.id } });
        } else {
          this.$message.error(res.msg || '下单失败');
        }
      }).catch(() => {
        this.quickOrderSubmitting = false;
      });
    },
    sendQuickPhrase(phrase) {
      this.sendRawMessage(phrase, 3);
    },
    handleSendChat(msgType = 1) {
      const content = (this.chatInput || '').trim();
      if (!content || !this.activePeerId) return;
      this.chatInput = '';
      this.sendRawMessage(content, msgType);
    },
    sendRawMessage(content, msgType = 1) {
      if (!content || !this.activePeerId) return;
      const payload = {
        receiverId: this.activePeerId,
        idleId: this.activeIdleId || null,
        content,
        msgType
      };
      if (wsClient.sendJson(payload)) {
        return;
      }
      this.sending = true;
      this.$api.sendChatMessage(payload).then(res => {
        this.sending = false;
        if (res.status_code === 1 && res.data) {
          this.onIncomingChatMessage(res.data);
        } else {
          this.$message.error(res.msg || '消息发送失败');
        }
      }).catch(() => {
        this.sending = false;
        this.$message.error('消息发送失败，请稍后重试');
      });
    },
    scrollToBottom() {
      this.$nextTick(() => {
        const el = this.$refs.msgScrollBox;
        if (el) {
          el.scrollTop = el.scrollHeight;
        }
      });
    },
    loadPublicMessages() {
      this.$api.getAllMyMessage().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.meslist = res.data.map(m => {
            const pics = m.idle ? safeParsePictureList(m.idle.pictureList) : [];
            if (m.idle) m.idle.imgUrl = pics[0] || '';
            m.content = (m.content || '').split('<br>').join(' ');
            return m;
          });
        }
      });
    },
    toDetails(id) {
      if (id) {
        this.$router.push({ path: '/details', query: { id } });
      }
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
.message-center-page {
    min-height: 82vh;
    padding: 18px 0 30px;
}

.msg-tabs {
    border-radius: 10px;
    overflow: hidden;
}

.tab-ic {
    margin-right: 4px;
    vertical-align: middle;
}

.im-layout {
    display: flex;
    height: 640px;
    border: 1px solid #ebeef5;
    border-radius: 8px;
    overflow: hidden;
    background: #fff;
}

.im-sidebar {
    width: 280px;
    border-right: 1px solid #ebeef5;
    display: flex;
    flex-direction: column;
    background: #fafbfc;
}

.im-sidebar-header {
    padding: 14px 16px;
    border-bottom: 1px solid #ebeef5;
    font-weight: 600;
    font-size: 14px;
    color: #303133;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.session-list {
    flex: 1;
    overflow-y: auto;
}

.empty-sessions {
    padding: 36px 18px;
    text-align: center;
    font-size: 13px;
    color: #909399;
    line-height: 1.6;
}

.session-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 14px;
    cursor: pointer;
    border-bottom: 1px solid #f0f2f5;
    transition: background-color 0.2s;
}

.session-item:hover {
    background: #f0f7ff;
}

.session-item.active {
    background: #e6f2ff;
}

.session-meta {
    flex: 1;
    min-width: 0;
}

.session-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 4px;
}

.peer-name {
    font-weight: 600;
    font-size: 14px;
    color: #303133;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.session-time {
    font-size: 11px;
    color: #909399;
    flex-shrink: 0;
}

.session-last {
    font-size: 12px;
    color: #606266;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.im-main {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-width: 0;
}

.im-empty-main {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    gap: 12px;
}

.im-chat-header {
    padding: 12px 18px;
    border-bottom: 1px solid #ebeef5;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.chat-peer-info {
    display: flex;
    align-items: center;
    gap: 8px;
}

.chat-peer-name {
    font-size: 16px;
    font-weight: 700;
    color: #303133;
}

.linked-idle-bar {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 8px 16px;
    background: #f5f9ff;
    border-bottom: 1px solid #e1effe;
    cursor: pointer;
    flex-wrap: wrap;
}

.linked-img {
    width: 48px;
    height: 48px;
    border-radius: 6px;
    flex-shrink: 0;
}

.linked-img-err {
    width: 100%;
    height: 100%;
    background: #eef1f6;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #909399;
}

.linked-info {
    flex: 1;
    min-width: 140px;
}

.linked-name {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.linked-price {
    font-size: 13px;
    color: #f56c6c;
    font-weight: 600;
    margin-top: 2px;
}

.linked-place {
    color: #909399;
    font-weight: normal;
    font-size: 12px;
}

.linked-actions {
    display: flex;
    gap: 6px;
    flex-wrap: wrap;
}

.im-messages {
    flex: 1;
    overflow-y: auto;
    padding: 16px 18px;
    background: #f7f8fa;
}

.no-chat-yet {
    text-align: center;
    color: #909399;
    font-size: 13px;
    margin-top: 40px;
}

.msg-row {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    margin-bottom: 16px;
}

.msg-row.mine {
    justify-content: flex-end;
}

.msg-avatar {
    flex-shrink: 0;
}

.msg-bubble-wrap {
    max-width: 72%;
    display: flex;
    flex-direction: column;
}

.msg-row.mine .msg-bubble-wrap {
    align-items: flex-end;
}

.msg-bubble {
    padding: 10px 14px;
    border-radius: 12px;
    font-size: 14px;
    line-height: 1.5;
    word-break: break-word;
    background: #ffffff;
    color: #303133;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.msg-row.mine .msg-bubble {
    background: #137963;
    color: #ffffff;
}

.msg-bubble.pickup-bubble {
    border: 1px solid #67c23a;
    background: #f0f9eb;
    color: #303133;
}

.msg-row.mine .msg-bubble.pickup-bubble {
    background: #2f9e44;
    border-color: #2f9e44;
    color: #fff;
}

.pickup-tag {
    font-size: 11px;
    font-weight: 600;
    margin-bottom: 4px;
    opacity: 0.9;
    display: flex;
    align-items: center;
    gap: 3px;
}

/* 议价卡片样式 */
.bargain-card {
    background: #fffdf7;
    border: 1px solid #f3d19e;
    border-radius: 12px;
    padding: 12px 14px;
    min-width: 240px;
    box-shadow: 0 2px 8px rgba(230, 162, 60, 0.12);
    color: #303133;
}

.bargain-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 10px;
    margin-bottom: 8px;
}

.bargain-title {
    font-size: 13px;
    font-weight: 700;
    color: #e6a23c;
    display: inline-flex;
    align-items: center;
    gap: 4px;
}

.bargain-item-name {
    font-size: 12px;
    color: #606266;
    margin-bottom: 4px;
}

.bargain-price-row {
    font-size: 13px;
    color: #303133;
    margin-bottom: 6px;
}

.bargain-price {
    font-size: 20px;
    font-weight: 700;
    color: #f56c6c;
}

.bargain-note {
    font-size: 12px;
    color: #606266;
    line-height: 1.5;
    margin-bottom: 6px;
}

.bargain-actions {
    margin-top: 8px;
    padding-top: 8px;
    border-top: 1px dashed #ebeef5;
    display: flex;
    gap: 8px;
    justify-content: flex-end;
}

.msg-time {
    font-size: 11px;
    color: #a8abb2;
    margin-top: 4px;
}

.quick-phrases-bar {
    padding: 8px 14px;
    border-top: 1px solid #ebeef5;
    background: #fafbfc;
    display: flex;
    align-items: center;
    gap: 6px;
    overflow-x: auto;
    white-space: nowrap;
}

.quick-title {
    font-size: 12px;
    color: #909399;
    flex-shrink: 0;
}

.phrase-chip {
    cursor: pointer;
    flex-shrink: 0;
}

.phrase-chip:hover {
    background: #137963;
    color: #fff;
}

.im-input-area {
    padding: 10px 14px;
    border-top: 1px solid #ebeef5;
    display: flex;
    gap: 10px;
    align-items: flex-end;
    background: #fff;
}

.send-btn-col {
    display: flex;
    flex-direction: column;
    gap: 6px;
    flex-shrink: 0;
}

.mini-tool-btns {
    display: flex;
    gap: 4px;
}

.notify-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 6px 8px 14px;
    border-bottom: 1px solid #f0f2f5;
    margin-bottom: 12px;
}

.notify-tip {
    font-size: 13px;
    color: #909399;
}

.notify-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
    min-height: 220px;
}

.notify-card {
    padding: 14px 16px;
    border: 1px solid #ebeef5;
    border-radius: 10px;
    background: #fff;
    cursor: pointer;
    transition: all 0.2s;
}

.notify-card:hover {
    border-color: #c6e2ff;
    background: #f8fbff;
}

.notify-card.unread {
    border-left: 4px solid #137963;
    background: #f5f9ff;
}

.notify-card-head {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 6px;
}

.unread-dot {
    width: 8px;
    height: 8px;
    border-radius: 50%;
    background: #f56c6c;
    flex-shrink: 0;
}

.notify-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
}

.notify-time {
    margin-left: auto;
    font-size: 12px;
    color: #909399;
}

.notify-content {
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
}

.public-msg-list {
    min-height: 220px;
}

.message-container-list {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 14px 12px;
    border-bottom: 1px solid #f0f2f5;
    cursor: pointer;
    transition: background-color 0.2s;
}

.message-container-list:hover {
    background-color: #f8fafc;
}

.message-container-list-left {
    display: flex;
    align-items: center;
    gap: 14px;
    flex: 1;
}

.message-nickname {
    font-weight: 600;
    color: #303133;
    margin-bottom: 4px;
}

.message-content {
    font-size: 14px;
    color: #606266;
    margin-bottom: 4px;
}

.message-time {
    font-size: 12px;
    color: #909399;
}
</style>
