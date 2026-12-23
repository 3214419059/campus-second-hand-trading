<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="order-page-container" v-loading="loading">
                <!-- 订单状态与六环节交易闭环进度条 -->
                <el-card class="order-header-card" shadow="hover">
                    <div class="order-header-top">
                        <div class="order-status-left">
                            <el-tag :type="statusMeta.type" effect="dark" size="large">
                                {{ statusMeta.text }}
                            </el-tag>
                            <el-tag v-if="orderInfo.tradeType === 1" type="success" effect="plain" size="small">
                                校内当面交易
                            </el-tag>
                            <el-tag v-else type="primary" effect="plain" size="small">
                                在线模拟支付
                            </el-tag>
                            <el-tag v-if="orderInfo.idleItem && orderInfo.idleItem.idleStatus === 4" type="warning" effect="light" size="small">
                                商品已锁定
                            </el-tag>
                            <el-tag v-else-if="orderInfo.idleItem && orderInfo.idleItem.idleStatus === 5" type="danger" effect="light" size="small">
                                商品已售出下架
                            </el-tag>
                        </div>
                        <div class="order-header-right">
                            <span class="order-id">订单编号：{{ orderInfo.orderNumber }}</span>
                            <el-button
                                v-if="isBuyer || isSeller"
                                type="danger"
                                link
                                icon="WarningFilled"
                                @click="openDisputeDialog">
                                交易纠纷举报
                            </el-button>
                        </div>
                    </div>

                    <!-- 正常交易流程进度条（六大环节闭环） -->
                    <div v-if="orderInfo.orderStatus !== 4 && orderInfo.orderStatus !== 5" class="trade-steps-wrap">
                        <el-steps :active="activeStepIndex" finish-status="success" align-center>
                            <el-step title="下单申请" :description="orderInfo.createTime ? formatShort(orderInfo.createTime) : '已提交'" />
                            <el-step title="卖家接单锁定" :description="orderInfo.acceptTime ? formatShort(orderInfo.acceptTime) : '待卖家接单'" />
                            <el-step title="校内当面交易" :description="orderInfo.deliverTime ? formatShort(orderInfo.deliverTime) : (orderInfo.meetupTime || '约定地点自提')" />
                            <el-step title="确认收货" :description="orderInfo.finishTime ? formatShort(orderInfo.finishTime) : '完成并标记售出'" />
                            <el-step title="双向评价" :description="reviewStepDesc" />
                        </el-steps>
                    </div>

                    <!-- 取消 / 拒绝提示横幅 -->
                    <el-alert
                        v-else
                        :type="orderInfo.orderStatus === 5 ? 'error' : 'info'"
                        :title="orderInfo.orderStatus === 5 ? '卖家已拒绝该订单' : '订单已取消'"
                        :description="orderInfo.cancelReason || '交易已关闭，商品已释放恢复可售状态'"
                        show-icon
                        :closable="false"
                        style="margin-top: 14px;" />
                </el-card>

                <!-- 商品与交易双方信息卡片 -->
                <el-card class="product-card" shadow="hover">
                    <div class="idle-info-container" @click="toDetails(orderInfo.idleItem.id)">
                        <el-image class="product-image" :src="orderInfo.idleItem.imgUrl" fit="cover">
                            <template #error>
                                <div class="image-slot"><el-icon><Picture /></el-icon></div>
                            </template>
                        </el-image>
                        <div class="product-info">
                            <div class="idle-info-title">
                                <el-icon><ShoppingBag /></el-icon>
                                {{ isBuyer ? '买到的' : '卖出的' }}：{{ orderInfo.idleItem.idleName }}
                                <el-tag v-if="orderInfo.idleItem.itemCondition" size="small" type="warning" effect="plain" style="margin-left: 8px;">
                                    {{ orderInfo.idleItem.itemCondition }}
                                </el-tag>
                            </div>
                            <div class="idle-meta-sub">
                                <span v-if="orderInfo.idleItem.idlePlace">
                                    <el-icon><Location /></el-icon> 商品所在：{{ orderInfo.idleItem.idlePlace }}
                                </span>
                                <span v-if="counterparty" class="counterparty-chip" @click.stop="toUserProfile(counterparty.id)">
                                    <el-avatar :size="22" :src="counterparty.avatar" />
                                    {{ isBuyer ? '卖家' : '买家' }}：{{ counterparty.nickname }}
                                    <el-tag v-if="counterparty.authStatus === 2" size="small" type="success" effect="plain">已认证</el-tag>
                                    <span class="credit-text">信用 {{ counterparty.creditScore ?? 100 }}分</span>
                                </span>
                            </div>
                            <div class="idle-info-price">￥{{ orderInfo.orderPrice }}</div>
                        </div>
                        <div class="product-right-actions">
                            <el-button type="primary" plain round icon="ChatDotRound" @click.stop="contactCounterparty">
                                站内 IM 沟通
                            </el-button>
                        </div>
                    </div>
                </el-card>

                <!-- 校内自提地址与约定时间卡片 -->
                <el-card class="address-card" shadow="hover">
                    <template #header>
                        <div class="address-card-header">
                            <span><el-icon><Location /></el-icon> 校内自提地点与约定时间</span>
                            <div class="card-head-btns">
                                <el-button
                                    v-if="(isBuyer || isSeller) && (orderInfo.orderStatus === 0 || orderInfo.orderStatus === 1)"
                                    link
                                    type="primary"
                                    icon="Clock"
                                    @click.stop="openMeetupDialog">
                                    修改自提时间/备注
                                </el-button>
                                <el-button
                                    v-if="isBuyer && (orderInfo.orderStatus === 0 || orderInfo.orderStatus === 1)"
                                    link
                                    type="primary"
                                    icon="Edit"
                                    @click.stop="selectAddressDialog">
                                    修改自提地址
                                </el-button>
                            </div>
                        </div>
                    </template>

                    <div class="address-container" :class="{ clickable: isBuyer && (orderInfo.orderStatus === 0 || orderInfo.orderStatus === 1) }" @click.stop="selectAddressDialog">
                        <div v-if="addressInfo.detailAddress" class="address-content">
                            <div class="address-person">
                                <span class="recipient-name">{{ addressInfo.consigneeName }}</span>
                                <span class="recipient-phone">{{ addressInfo.consigneePhone }}</span>
                            </div>
                            <div class="address-details">{{ addressInfo.detailAddress }}</div>
                        </div>
                        <div v-else class="empty-address">
                            <el-icon class="empty-icon"><MapLocation /></el-icon>
                            <p class="empty-text">{{ isBuyer ? '请选择校内自提/收货地址，便于当面交接' : '买家暂未选择校内自提地址，可点击上方站内 IM 沟通约定' }}</p>
                            <el-button v-if="isBuyer" @click.stop="selectAddressDialog" type="primary" size="small" icon="Plus">选择校内地址</el-button>
                        </div>
                    </div>

                    <el-divider style="margin: 14px 0;" />
                    <div class="meetup-meta-grid">
                        <div class="meetup-meta-item">
                            <span class="meta-label">约定自提时间：</span>
                            <span class="meta-val">{{ orderInfo.meetupTime || '待双方在 IM 聊天中确认' }}</span>
                        </div>
                        <div class="meetup-meta-item">
                            <span class="meta-label">下单/议价备注：</span>
                            <span class="meta-val">{{ orderInfo.orderRemark || '无备注' }}</span>
                        </div>
                    </div>
                </el-card>

                <!-- 订单详情与时间轴信息 -->
                <el-card class="order-info-card" shadow="hover">
                    <template #header>
                        <div class="order-info-header">
                            <span><el-icon><Document /></el-icon> 订单追踪信息</span>
                        </div>
                    </template>
                    <el-row :gutter="20">
                        <el-col :xs="24" :sm="12">
                            <div class="order-info-group">
                                <div class="group-title">交易与结算</div>
                                <div class="order-info-item">
                                    <span class="info-label">交易方式：</span>
                                    <span>{{ orderInfo.tradeType === 2 ? '在线模拟支付 + 校内自提' : '校内当面验货交易' }}</span>
                                </div>
                                <div class="order-info-item">
                                    <span class="info-label">支付状态：</span>
                                    <el-tag size="small" :type="orderInfo.paymentStatus === 1 ? 'success' : 'warning'">
                                        {{ orderInfo.paymentStatus === 1 ? '已结算/已支付' : '未支付（支持当面付款）' }}
                                    </el-tag>
                                </div>
                                <div class="order-info-item">
                                    <span class="info-label">支付方式：</span>
                                    <span>{{ orderInfo.paymentWay || '校内当面交易' }}</span>
                                </div>
                            </div>
                        </el-col>
                        <el-col :xs="24" :sm="12">
                            <div class="order-info-group">
                                <div class="group-title">关键时间节点</div>
                                <div class="order-info-item">
                                    <span class="info-label">下单时间：</span>
                                    <span>{{ formatTimeStr(orderInfo.createTime) || '-' }}</span>
                                </div>
                                <div class="order-info-item">
                                    <span class="info-label">接单锁定：</span>
                                    <span>{{ formatTimeStr(orderInfo.acceptTime) || '待卖家接单' }}</span>
                                </div>
                                <div class="order-info-item">
                                    <span class="info-label">确认交接：</span>
                                    <span>{{ formatTimeStr(orderInfo.deliverTime) || '-' }}</span>
                                </div>
                                <div class="order-info-item">
                                    <span class="info-label">完成收货：</span>
                                    <span>{{ formatTimeStr(orderInfo.finishTime) || '-' }}</span>
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </el-card>

                <!-- 订单角色操作栏 -->
                <el-card class="order-action-card" shadow="hover">
                    <template #header>
                        <div class="order-action-header">
                            <span><el-icon><Operation /></el-icon> 当前可执行操作（{{ isSeller ? '卖家视角' : (isBuyer ? '买家视角' : '查看视角') }}）</span>
                        </div>
                    </template>

                    <div class="order-actions-layout">
                        <div class="action-hint-text">{{ actionHintText }}</div>

                        <div class="order-actions">
                            <!-- 状态 0：待卖家接单 -->
                            <template v-if="orderInfo.orderStatus === 0">
                                <template v-if="isSeller">
                                    <el-button type="danger" plain round icon="Close" :loading="actionLoading" @click="openRejectDialog">
                                        拒绝订单
                                    </el-button>
                                    <el-button type="primary" round icon="Select" :loading="actionLoading" @click="handleAcceptOrder">
                                        立即接单并锁定商品
                                    </el-button>
                                </template>
                                <template v-if="isBuyer">
                                    <el-button type="danger" plain round icon="Close" :loading="actionLoading" @click="openCancelDialog">
                                        取消订单
                                    </el-button>
                                    <el-button
                                        v-if="orderInfo.paymentStatus === 0"
                                        type="warning"
                                        plain
                                        round
                                        icon="Wallet"
                                        :loading="actionLoading"
                                        @click="handlePayOrder">
                                        在线模拟支付
                                    </el-button>
                                </template>
                            </template>

                            <!-- 状态 1：已接单·已锁定·待校内当面交易 -->
                            <template v-else-if="orderInfo.orderStatus === 1">
                                <template v-if="isSeller">
                                    <el-button type="danger" plain round icon="Close" :loading="actionLoading" @click="openCancelDialog">
                                        取消交易（解锁商品）
                                    </el-button>
                                    <el-button type="primary" round icon="Van" :loading="actionLoading" @click="handleDeliverOrder">
                                        确认已当面交接
                                    </el-button>
                                </template>
                                <template v-if="isBuyer">
                                    <el-button type="danger" plain round icon="Close" :loading="actionLoading" @click="openCancelDialog">
                                        取消订单
                                    </el-button>
                                    <el-button
                                        v-if="orderInfo.paymentStatus === 0"
                                        type="warning"
                                        plain
                                        round
                                        icon="Wallet"
                                        :loading="actionLoading"
                                        @click="handlePayOrder">
                                        在线模拟支付
                                    </el-button>
                                    <el-button type="success" round icon="Check" :loading="actionLoading" @click="handleConfirmReceipt">
                                        当面验货无误 · 确认收货
                                    </el-button>
                                </template>
                            </template>

                            <!-- 状态 2：卖家已交接·待买家确认收货 -->
                            <template v-else-if="orderInfo.orderStatus === 2">
                                <el-button v-if="isBuyer" type="success" round icon="Check" :loading="actionLoading" @click="handleConfirmReceipt">
                                    确认收货（完成订单并标记售出）
                                </el-button>
                                <span v-else class="status-wait-text">
                                    <el-icon><Clock /></el-icon> 已确认当面交接，等待买家确认收货
                                </span>
                            </template>

                            <!-- 状态 3：已完成 -->
                            <div v-else-if="orderInfo.orderStatus === 3" class="order-completed">
                                <el-icon><CircleCheck /></el-icon> 订单已完成，商品已自动标记“已售出”并下架，欢迎完成下方双向评价
                            </div>

                            <!-- 状态 4 / 5：已取消 / 已拒绝 -->
                            <div v-else class="order-canceled">
                                <el-icon><CircleClose /></el-icon>
                                {{ orderInfo.orderStatus === 5 ? '卖家已拒绝此订单' : '订单已取消' }}
                            </div>
                        </div>
                    </div>
                </el-card>

                <!-- 订单双向评价与信用分联动区（仅已完成订单展示） -->
                <el-card v-if="orderInfo.orderStatus === 3" class="review-card" shadow="hover">
                    <template #header>
                        <div class="review-card-header">
                            <span><el-icon><StarFilled /></el-icon> 交易双向评价与信用分更新</span>
                            <el-tag size="small" type="info" effect="plain">
                                信用规则：5星 +2分 ｜ 4星 +1分 ｜ 3星 0分 ｜ 2星 -3分 ｜ 1星 -5分
                            </el-tag>
                        </div>
                    </template>

                    <div v-if="!hasReviewedByMe && (isBuyer || isSeller)" class="review-submit-box">
                        <div class="review-box-title">
                            评价本次交易的{{ isBuyer ? '卖家' : '买家' }}
                        </div>
                        <div class="rate-row">
                            <span>综合评分：</span>
                            <el-rate
                                v-model="reviewForm.rating"
                                :texts="['极差 (-5信用分)', '较差 (-3信用分)', '一般 (0信用分)', '满意 (+1信用分)', '非常满意 (+2信用分)']"
                                show-text />
                        </div>
                        <el-input
                            type="textarea"
                            :rows="3"
                            v-model="reviewForm.content"
                            maxlength="300"
                            show-word-limit
                            placeholder="分享本次校内自提体验、商品成色是否符合描述、守约情况等（留空将自动填充默认好评语）..."
                            style="margin: 12px 0;" />
                        <div class="review-submit-actions">
                            <el-button type="primary" round icon="Promotion" :loading="reviewSubmitting" @click="submitReview">
                                提交评价并同步信用分
                            </el-button>
                        </div>
                    </div>

                    <el-alert
                        v-else-if="hasReviewedByMe"
                        title="您已完成本次订单评价，对方信用分已同步更新并已推送新评价提醒！"
                        type="success"
                        :closable="false"
                        show-icon
                        style="margin-bottom: 16px;" />

                    <div class="reviews-display">
                        <div class="reviews-sub-title">双方评价记录 ({{ orderReviews.length }} / 2)</div>
                        <el-empty v-if="orderReviews.length === 0" description="双方暂未提交评价" :image-size="70" />
                        <div v-else class="review-items">
                            <div v-for="rev in orderReviews" :key="rev.id" class="review-row">
                                <el-avatar :size="44" :src="rev.reviewer && rev.reviewer.avatar">
                                    <el-icon><UserFilled /></el-icon>
                                </el-avatar>
                                <div class="review-row-body">
                                    <div class="review-row-head">
                                        <span class="rev-nickname">{{ (rev.reviewer && rev.reviewer.nickname) || '校园用户' }}</span>
                                        <el-tag size="small" :type="rev.reviewerRole === 'BUYER' ? 'primary' : 'success'" effect="plain">
                                            {{ rev.reviewerRole === 'BUYER' ? '买家评价' : '卖家评价' }}
                                        </el-tag>
                                        <el-rate :model-value="Number(rev.rating)" disabled size="small" />
                                        <el-tag size="small" :type="rev.creditDelta >= 0 ? 'success' : 'danger'">
                                            对方信用 {{ rev.creditDelta >= 0 ? `+${rev.creditDelta}` : rev.creditDelta }}
                                        </el-tag>
                                        <span class="rev-time">{{ formatTimeStr(rev.createTime) }}</span>
                                    </div>
                                    <div class="rev-content">{{ rev.content }}</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </el-card>

                <!-- 地址选择弹窗 -->
                <el-dialog title="选择校内自提地址" v-model="addressDialogVisible" width="760px">
                    <el-table stripe border highlight-current-row empty-text="无地址信息，请先在个人中心添加校内地址" :data="addressData" style="width: 100%">
                        <el-table-column prop="consigneeName" label="联系人" width="120" />
                        <el-table-column prop="consigneePhone" label="手机号" width="140" />
                        <el-table-column prop="detailAddressText" label="校内地址" />
                        <el-table-column label="操作" width="110" align="center">
                            <template #default="scope">
                                <el-button size="small" type="primary" icon="Check" @click="selectAddress(scope.$index, scope.row)">选择</el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                    <template #footer>
                        <el-button @click="addressDialogVisible = false">关闭</el-button>
                    </template>
                </el-dialog>

                <!-- 修改自提时间/备注弹窗 -->
                <el-dialog title="约定校内自提时间与备注" v-model="meetupDialogVisible" width="480px" center>
                    <el-form :model="meetupForm" label-width="95px">
                        <el-form-item label="快捷时间">
                            <el-select v-model="meetupForm.meetupTime" allow-create filterable placeholder="选择或自定义自提时间" style="width: 100%;">
                                <el-option v-for="t in meetupTimeOptions" :key="t" :label="t" :value="t" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="交接备注">
                            <el-input
                                v-model="meetupForm.orderRemark"
                                type="textarea"
                                :rows="3"
                                maxlength="200"
                                show-word-limit
                                placeholder="如：图书馆一楼东侧门口验货，请带好充电线等配件" />
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="meetupDialogVisible = false">取消</el-button>
                        <el-button type="primary" :loading="actionLoading" @click="submitMeetupInfo">保存约定</el-button>
                    </template>
                </el-dialog>

                <!-- 拒绝/取消原因弹窗 -->
                <el-dialog :title="reasonDialogMode === 'reject' ? '拒绝订单' : '取消订单'" v-model="reasonDialogVisible" width="460px" center>
                    <el-alert
                        v-if="reasonDialogMode === 'cancel' && orderInfo.orderStatus === 1"
                        title="取消已接单订单后，商品将自动解锁并恢复至校园集市在售状态。"
                        type="warning"
                        :closable="false"
                        show-icon
                        style="margin-bottom: 14px;" />
                    <el-form label-width="85px">
                        <el-form-item label="原因说明" required>
                            <el-input
                                v-model="reasonText"
                                type="textarea"
                                :rows="3"
                                maxlength="200"
                                show-word-limit
                                :placeholder="reasonDialogMode === 'reject' ? '请说明拒绝原因（如商品暂不出、价格未达成一致、时间冲突等）' : '请说明取消原因，系统将通知交易对方'" />
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="reasonDialogVisible = false">返回</el-button>
                        <el-button type="danger" :loading="actionLoading" @click="confirmReasonAction">
                            {{ reasonDialogMode === 'reject' ? '确认拒绝' : '确认取消' }}
                        </el-button>
                    </template>
                </el-dialog>

                <!-- 交易纠纷举报弹窗 -->
                <el-dialog title="发起交易纠纷举报" v-model="disputeDialogVisible" width="520px" center>
                    <el-alert
                        title="遇到爽约、货不对板或诈骗嫌疑时可提交举证，管理员核实后将进行裁决并扣除违规方信用分。"
                        type="warning"
                        :closable="false"
                        show-icon
                        style="margin-bottom: 14px;" />
                    <el-form :model="disputeForm" label-width="90px">
                        <el-form-item label="纠纷类型" required>
                            <el-select v-model="disputeForm.reasonType" placeholder="请选择纠纷类型" style="width: 100%;">
                                <el-option v-for="r in disputeReasons" :key="r" :label="r" :value="r" />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="情况说明" required>
                            <el-input
                                v-model="disputeForm.reasonDetail"
                                type="textarea"
                                :rows="4"
                                maxlength="400"
                                show-word-limit
                                placeholder="请详细描述纠纷经过、沟通情况与诉求..." />
                        </el-form-item>
                        <el-form-item label="举证截图">
                            <el-upload
                                :action="uploadUrl"
                                :headers="uploadHeaders"
                                :limit="3"
                                :on-success="handleDisputeImgSuccess"
                                :on-remove="handleDisputeImgRemove"
                                accept="image/*"
                                list-type="picture-card">
                                <el-icon><Plus /></el-icon>
                            </el-upload>
                        </el-form-item>
                    </el-form>
                    <template #footer>
                        <el-button @click="disputeDialogVisible = false">取消</el-button>
                        <el-button type="danger" :loading="disputeSubmitting" @click="submitDisputeReport">提交纠纷举报</el-button>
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
import { getCurrentUserId, getUploadHeaders } from '../../utils/auth';
import {
  API_BASE_URL,
  DISPUTE_REASONS,
  MEETUP_TIME_OPTIONS,
  getOrderStatusMeta,
  safeParsePictureList,
  formatTimeStr
} from '../../utils/campus';

export default {
  name: 'order',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      loading: false,
      actionLoading: false,
      uploadUrl: `${API_BASE_URL}/file`,
      uploadHeaders: getUploadHeaders(),
      addressDialogVisible: false,
      addressData: [],
      meetupDialogVisible: false,
      meetupTimeOptions: MEETUP_TIME_OPTIONS,
      meetupForm: {
        meetupTime: '',
        orderRemark: ''
      },
      reasonDialogVisible: false,
      reasonDialogMode: 'cancel',
      reasonText: '',
      disputeDialogVisible: false,
      disputeSubmitting: false,
      disputeReasons: DISPUTE_REASONS,
      disputeForm: {
        reasonType: '',
        reasonDetail: '',
        evidenceList: []
      },
      orderInfo: {
        createTime: '',
        acceptTime: '',
        deliverTime: '',
        finishTime: '',
        id: 0,
        idleId: 0,
        tradeType: 1,
        meetupTime: '',
        orderRemark: '',
        cancelReason: '',
        user: null,
        idleItem: {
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
          user: null,
          imgUrl: ''
        },
        orderNumber: '',
        orderPrice: 0,
        orderStatus: 0,
        paymentStatus: 0,
        paymentTime: '',
        paymentWay: '',
        userId: 0
      },
      addressInfo: {
        id: '',
        update: false,
        consigneeName: '',
        consigneePhone: '',
        detailAddress: ''
      },
      userId: '',
      orderReviews: [],
      reviewSubmitting: false,
      reviewForm: {
        rating: 5,
        content: ''
      }
    };
  },
  computed: {
    isBuyer() {
      return String(this.userId) === String(this.orderInfo.userId);
    },
    isSeller() {
      return this.orderInfo.idleItem && String(this.userId) === String(this.orderInfo.idleItem.userId);
    },
    statusMeta() {
      return getOrderStatusMeta(this.orderInfo.orderStatus);
    },
    counterparty() {
      if (this.isBuyer) return this.orderInfo.idleItem && this.orderInfo.idleItem.user;
      if (this.isSeller) return this.orderInfo.user;
      return null;
    },
    hasReviewedByMe() {
      return this.orderReviews.some(r => String(r.reviewerId) === String(this.userId));
    },
    activeStepIndex() {
      const s = this.orderInfo.orderStatus;
      if (s === 0) return 1;
      if (s === 1) return 2;
      if (s === 2) return 3;
      if (s === 3) return this.orderReviews.length >= 2 ? 5 : 4;
      return 0;
    },
    reviewStepDesc() {
      if (this.orderInfo.orderStatus !== 3) return '信用分动态更新';
      return `已评价 ${this.orderReviews.length}/2`;
    },
    actionHintText() {
      const s = this.orderInfo.orderStatus;
      if (s === 0) {
        return this.isSeller
          ? '买家已发起下单申请，点击「立即接单」后商品将自动锁定，防止被其他同学重复拍下。'
          : '订单已发送给卖家，等待卖家接单锁定商品；您也可先完善校内自提地址与时间。';
      }
      if (s === 1) {
        return this.isSeller
          ? '商品已锁定给该买家，请按约定地点完成校内当面验货交接后点击「确认已当面交接」。'
          : '卖家已接单并锁定商品！校内当面验货无误后可直接点击「确认收货」。';
      }
      if (s === 2) {
        return this.isBuyer
          ? '卖家已确认当面交接，请核对商品无误后点击「确认收货」，完成后将自动标记售出并开放互评。'
          : '您已确认交接，等待买家点击确认收货即可完结订单。';
      }
      if (s === 3) {
        return '交易圆满完成！欢迎双方互评以累积校园信用分。';
      }
      return '当前订单已关闭。';
    }
  },
  watch: {
    '$route.query.id'() {
      this.loadOrderData();
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.userId = getCurrentUserId();
      this.loadOrderData();
    });
  },
  methods: {
    formatTimeStr,
    formatShort(t) {
      if (!t || typeof t !== 'string') return '';
      return t.length >= 16 ? t.substring(5, 16) : t;
    },
    applyOrderData(data) {
      if (!data) return;
      if (data.idleItem) {
        const imgList = safeParsePictureList(data.idleItem.pictureList);
        data.idleItem.imgUrl = imgList.length > 0 ? imgList[0] : '';
      } else {
        data.idleItem = { idleName: '', imgUrl: '' };
      }
      this.orderInfo = data;
      if (this.orderInfo.orderStatus === 3) {
        this.loadOrderReviews();
      }
    },
    loadOrderData() {
      const orderId = this.$route.query.id;
      if (!orderId) return;
      this.loading = true;
      this.$api.getOrder({ id: orderId }).then(res => {
        this.loading = false;
        if (res.status_code === 1 && res.data) {
          this.applyOrderData(res.data);
          this.$api.getOrderAddress({ orderId: this.orderInfo.id }).then(addrRes => {
            if (addrRes.data) {
              this.addressInfo = addrRes.data;
              this.addressInfo.update = true;
            } else if (this.isBuyer) {
              this.getAddressData();
            }
          });
        } else {
          this.$message.error(res.msg || '订单加载失败');
        }
      }).catch(() => {
        this.loading = false;
      });
    },
    toDetails(id) {
      if (id) {
        this.$router.push({ path: '/details', query: { id } });
      }
    },
    toUserProfile(uid) {
      if (uid) {
        this.$router.push({ path: '/user-profile', query: { userId: uid } });
      }
    },
    contactCounterparty() {
      const peerId = this.isBuyer ? this.orderInfo.idleItem.userId : this.orderInfo.userId;
      if (!peerId) return;
      this.$router.push({
        path: '/message',
        query: {
          peerId,
          idleId: this.orderInfo.idleId,
          peerNickname: (this.counterparty && this.counterparty.nickname) || ''
        }
      });
    },
    handleAcceptOrder() {
      this.$confirm('接单后将立即为您锁定该商品（集市不可被他人拍下），并通知买家按约当面自提，确认接单吗？', '卖家接单确认', {
        confirmButtonText: '确认接单锁定',
        cancelButtonText: '取消',
        type: 'primary'
      }).then(() => {
        this.actionLoading = true;
        this.$api.acceptOrder({ id: this.orderInfo.id }).then(res => {
          this.actionLoading = false;
          if (res.status_code === 1) {
            this.applyOrderData(res.data);
            this.$message.success('接单成功，商品已锁定！请与买家按约校内自提');
          } else {
            this.$message.error(res.msg || '接单失败');
          }
        }).catch(() => {
          this.actionLoading = false;
        });
      }).catch(() => {});
    },
    openRejectDialog() {
      this.reasonDialogMode = 'reject';
      this.reasonText = '';
      this.reasonDialogVisible = true;
    },
    openCancelDialog() {
      this.reasonDialogMode = 'cancel';
      this.reasonText = '';
      this.reasonDialogVisible = true;
    },
    confirmReasonAction() {
      if (!this.reasonText.trim()) {
        this.$message.warning('请填写原因说明');
        return;
      }
      this.actionLoading = true;
      const req = this.reasonDialogMode === 'reject'
        ? this.$api.rejectOrder({ id: this.orderInfo.id, reason: this.reasonText.trim() })
        : this.$api.cancelOrder({ id: this.orderInfo.id, reason: this.reasonText.trim() });
      req.then(res => {
        this.actionLoading = false;
        if (res.status_code === 1) {
          this.reasonDialogVisible = false;
          this.applyOrderData(res.data);
          this.$message.success(this.reasonDialogMode === 'reject' ? '已拒绝该订单' : '订单已取消');
        } else {
          this.$message.error(res.msg || '操作失败');
        }
      }).catch(() => {
        this.actionLoading = false;
      });
    },
    handlePayOrder() {
      this.$confirm(`模拟在线支付 ¥${this.orderInfo.orderPrice}，是否确认支付？`, '模拟在线支付', {
        confirmButtonText: '确认支付',
        cancelButtonText: '暂不支付（当面交易）',
        type: 'warning'
      }).then(() => {
        this.actionLoading = true;
        this.$api.payOrder({ id: this.orderInfo.id, paymentWay: '支付宝' }).then(res => {
          this.actionLoading = false;
          if (res.status_code === 1) {
            this.applyOrderData(res.data);
            this.$message.success('在线模拟支付成功！');
          } else {
            this.$message.error(res.msg || '支付失败');
          }
        }).catch(() => {
          this.actionLoading = false;
        });
      }).catch(() => {});
    },
    handleDeliverOrder() {
      this.$confirm('确认已与买家完成校内当面交接商品吗？确认后将提醒买家点击确认收货。', '确认当面交接', {
        confirmButtonText: '确认已交接',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        this.actionLoading = true;
        this.$api.deliverOrder({ id: this.orderInfo.id }).then(res => {
          this.actionLoading = false;
          if (res.status_code === 1) {
            this.applyOrderData(res.data);
            this.$message.success('已确认当面交接，等待买家确认收货');
          } else {
            this.$message.error(res.msg || '操作失败');
          }
        }).catch(() => {
          this.actionLoading = false;
        });
      }).catch(() => {});
    },
    handleConfirmReceipt() {
      this.$confirm('确认已收到商品且当面验货无误？确认后订单将完成，商品自动标记为“已售出”并下架。', '确认收货', {
        confirmButtonText: '确认收货',
        cancelButtonText: '再检查一下',
        type: 'success'
      }).then(() => {
        this.actionLoading = true;
        this.$api.confirmOrder({ id: this.orderInfo.id }).then(res => {
          this.actionLoading = false;
          if (res.status_code === 1) {
            this.applyOrderData(res.data);
            this.$message.success('确认收货成功！商品已自动标记售出，快去评价对方吧');
          } else {
            this.$message.error(res.msg || '确认收货失败');
          }
        }).catch(() => {
          this.actionLoading = false;
        });
      }).catch(() => {});
    },
    openMeetupDialog() {
      this.meetupForm = {
        meetupTime: this.orderInfo.meetupTime || '',
        orderRemark: this.orderInfo.orderRemark || ''
      };
      this.meetupDialogVisible = true;
    },
    submitMeetupInfo() {
      this.actionLoading = true;
      this.$api.updateOrderMeetup({
        id: this.orderInfo.id,
        meetupTime: this.meetupForm.meetupTime,
        orderRemark: this.meetupForm.orderRemark
      }).then(res => {
        this.actionLoading = false;
        if (res.status_code === 1) {
          this.meetupDialogVisible = false;
          this.applyOrderData(res.data);
          this.$message.success('校内自提约定已更新');
        } else {
          this.$message.error(res.msg || '更新失败');
        }
      }).catch(() => {
        this.actionLoading = false;
      });
    },
    openDisputeDialog() {
      this.disputeForm = {
        reasonType: '',
        reasonDetail: '',
        evidenceList: []
      };
      this.disputeDialogVisible = true;
    },
    handleDisputeImgSuccess(res) {
      if (res && res.status_code === 1 && res.data) {
        this.disputeForm.evidenceList.push(res.data);
      }
    },
    handleDisputeImgRemove(file) {
      const url = file && file.response && file.response.data;
      if (!url) return;
      const idx = this.disputeForm.evidenceList.indexOf(url);
      if (idx !== -1) this.disputeForm.evidenceList.splice(idx, 1);
    },
    submitDisputeReport() {
      if (!this.disputeForm.reasonType || !this.disputeForm.reasonDetail.trim()) {
        this.$message.warning('请选择纠纷类型并填写详细情况说明');
        return;
      }
      this.disputeSubmitting = true;
      this.$api.submitReport({
        orderId: this.orderInfo.id,
        idleId: this.orderInfo.idleId,
        reportScene: 'ORDER_DISPUTE',
        reasonType: this.disputeForm.reasonType,
        reasonDetail: this.disputeForm.reasonDetail.trim(),
        evidenceUrls: JSON.stringify(this.disputeForm.evidenceList)
      }).then(res => {
        this.disputeSubmitting = false;
        if (res.status_code === 1) {
          this.disputeDialogVisible = false;
          this.$message.success('交易纠纷举报已提交，可在个人中心「举报反馈」查看处理进展');
        } else {
          this.$message.error(res.msg || '提交失败');
        }
      }).catch(() => {
        this.disputeSubmitting = false;
      });
    },
    loadOrderReviews() {
      if (!this.orderInfo.id) return;
      this.$api.getOrderReviews({ orderId: this.orderInfo.id }).then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.orderReviews = res.data;
        }
      }).catch(() => {});
    },
    submitReview() {
      if (!this.reviewForm.rating) {
        this.$message.warning('请先选择星级评分');
        return;
      }
      this.reviewSubmitting = true;
      this.$api.submitOrderReview({
        orderId: this.orderInfo.id,
        rating: this.reviewForm.rating,
        content: this.reviewForm.content
      }).then(res => {
        this.reviewSubmitting = false;
        if (res.status_code === 1) {
          this.$message.success('评价提交成功，信用分已同步更新！');
          this.reviewForm.content = '';
          this.loadOrderReviews();
        } else {
          this.$message.error(res.msg || '评价提交失败');
        }
      }).catch(() => {
        this.reviewSubmitting = false;
      });
    },
    selectAddressDialog() {
      if (this.isBuyer && (this.orderInfo.orderStatus === 0 || this.orderInfo.orderStatus === 1)) {
        this.addressDialogVisible = true;
        if (this.addressData.length === 0) {
          this.getAddressData();
        }
      }
    },
    getAddressData() {
      this.$api.getAddress().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          const data = res.data.map(a => ({
            ...a,
            detailAddressText: `${a.provinceName || ''}${a.cityName || ''}${a.regionName || ''}${a.detailAddress || ''}`
          }));
          this.addressData = data;
          if (!this.addressInfo.update) {
            const defIdx = data.findIndex(d => d.defaultFlag);
            if (defIdx !== -1) {
              this.selectAddress(defIdx, data[defIdx]);
            }
          }
        }
      });
    },
    selectAddress(i, item) {
      this.addressDialogVisible = false;
      this.addressInfo.consigneeName = item.consigneeName;
      this.addressInfo.consigneePhone = item.consigneePhone;
      this.addressInfo.detailAddress = item.detailAddressText;
      if (this.addressInfo.update) {
        this.$api.updateOrderAddress({
          id: this.addressInfo.id,
          consigneeName: item.consigneeName,
          consigneePhone: item.consigneePhone,
          detailAddress: item.detailAddressText
        });
      } else {
        this.$api.addOrderAddress({
          orderId: this.orderInfo.id,
          consigneeName: item.consigneeName,
          consigneePhone: item.consigneePhone,
          detailAddress: item.detailAddressText
        }).then(res => {
          if (res.status_code === 1) {
            this.addressInfo.update = true;
            this.addressInfo.id = res.data.id;
          } else {
            this.$message.error(res.msg);
          }
        });
      }
    }
  }
};
</script>

<style scoped>
.order-page-container {
    min-height: 85vh;
    padding: 20px 0 36px;
}

.order-header-card, .product-card, .address-card, .order-info-card, .order-action-card, .review-card {
    margin-bottom: 18px;
    border-radius: 10px;
}

.order-header-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
}

.order-status-left, .order-header-right {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-wrap: wrap;
}

.order-id {
    color: #606266;
    font-size: 13px;
}

.trade-steps-wrap {
    margin-top: 22px;
    padding-top: 16px;
    border-top: 1px solid #f0f2f5;
}

.address-card-header, .order-info-header, .order-action-header, .review-card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    font-weight: 600;
}

.card-head-btns {
    display: flex;
    gap: 12px;
}

.idle-info-container {
    display: flex;
    align-items: center;
    padding: 6px;
    cursor: pointer;
    gap: 16px;
    flex-wrap: wrap;
}

.product-image {
    width: 96px;
    height: 96px;
    border-radius: 8px;
    flex-shrink: 0;
}

.image-slot {
    width: 100%;
    height: 100%;
    background: #f5f7fa;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #909399;
}

.product-info {
    flex: 1;
    min-width: 220px;
}

.idle-info-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 8px;
    color: #303133;
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 6px;
}

.idle-meta-sub {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 16px;
    font-size: 13px;
    color: #606266;
    margin-bottom: 8px;
}

.counterparty-chip {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 3px 10px;
    border-radius: 16px;
    background: #f5f9ff;
    color: #303133;
}

.counterparty-chip:hover {
    background: #e6f2ff;
}

.credit-text {
    color: #137963;
    font-weight: 600;
    font-size: 12px;
}

.idle-info-price {
    font-size: 22px;
    color: #f56c6c;
    font-weight: 700;
}

.clickable {
    cursor: pointer;
}

.address-person {
    margin-bottom: 6px;
}

.recipient-name {
    font-weight: 600;
    font-size: 16px;
    margin-right: 14px;
}

.recipient-phone, .address-details {
    color: #606266;
}

.empty-address {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16px 0;
    color: #909399;
}

.empty-icon {
    font-size: 36px;
    margin-bottom: 8px;
}

.meetup-meta-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
    font-size: 13px;
}

.meta-label {
    color: #909399;
}

.meta-val {
    color: #303133;
    font-weight: 500;
}

.group-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
    padding-bottom: 5px;
    border-bottom: 1px solid #ebeef5;
}

.order-info-item {
    margin: 10px 0;
    display: flex;
    align-items: center;
    font-size: 14px;
}

.info-label {
    color: #909399;
    width: 82px;
    flex-shrink: 0;
}

.order-actions-layout {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: 14px;
}

.action-hint-text {
    font-size: 13px;
    color: #606266;
    max-width: 560px;
    line-height: 1.5;
}

.order-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    align-items: center;
    flex-wrap: wrap;
}

.status-wait-text {
    color: #137963;
    font-size: 14px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
}

.order-completed {
    color: #67c23a;
    font-size: 14px;
    display: flex;
    align-items: center;
    gap: 6px;
    font-weight: 500;
}

.order-canceled {
    color: #909399;
    font-size: 14px;
    display: flex;
    align-items: center;
    gap: 6px;
}

.review-submit-box {
    padding: 16px;
    background: #f8fbff;
    border: 1px solid #d9ecff;
    border-radius: 8px;
    margin-bottom: 20px;
}

.review-box-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
}

.rate-row {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: #606266;
}

.review-submit-actions {
    display: flex;
    justify-content: flex-end;
}

.reviews-sub-title {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
}

.review-items {
    display: flex;
    flex-direction: column;
    gap: 12px;
}

.review-row {
    display: flex;
    gap: 12px;
    padding: 14px;
    background: #fafafa;
    border: 1px solid #f0f2f5;
    border-radius: 8px;
}

.review-row-body {
    flex: 1;
}

.review-row-head {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
    margin-bottom: 6px;
}

.rev-nickname {
    font-weight: 600;
    color: #303133;
}

.rev-time {
    margin-left: auto;
    font-size: 12px;
    color: #909399;
}

.rev-content {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
}
</style>
