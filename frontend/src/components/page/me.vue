<template>
    <div>
        <app-head :nickname-value="userInfo.nickname" :avatarValue="userInfo.avatar"></app-head>
        <app-body>
            <div v-show="!eidtAddress" class="profile-container">
                <!-- 个人信息与校园实名信用卡片 -->
                <el-card class="user-profile-card" shadow="hover">
                    <div class="user-info-container">
                        <div class="user-info-details">
                            <el-upload
                                :action="uploadUrl"
                                :headers="uploadHeaders"
                                :on-success="fileHandleSuccess"
                                :on-error="fileHandleError"
                                v-model:file-list="imgFileList"
                                :show-file-list="false"
                                accept="image/*"
                                class="avatar-uploader">
                                <el-avatar :size="110" :src="userInfo.avatar" class="user-avatar">
                                    <el-icon class="avatar-uploader-icon"><Plus /></el-icon>
                                </el-avatar>
                            </el-upload>

                            <div class="user-info-details-text">
                                <div class="name-badge-row">
                                    <span class="user-info-details-text-nickname">{{ userInfo.nickname }}</span>
                                    <el-tag :type="authMeta.type" effect="dark" round size="small">
                                        {{ authMeta.text }}
                                    </el-tag>
                                    <el-tag :type="creditMeta.type" effect="plain" round size="small">
                                        信用分 {{ userInfo.creditScore ?? 100 }} · {{ creditMeta.label }}
                                    </el-tag>
                                </div>

                                <div class="campus-meta-row">
                                    <span v-if="userInfo.studentNo"><el-icon><Postcard /></el-icon> 学号：{{ userInfo.studentNo }}</span>
                                    <span v-if="userInfo.college"><el-icon><OfficeBuilding /></el-icon> {{ userInfo.college }}</span>
                                    <span v-if="userInfo.campusEmail"><el-icon><Message /></el-icon> {{ userInfo.campusEmail }}</span>
                                    <span><el-icon><Clock /></el-icon> {{ userInfo.signInTime }} 加入</span>
                                </div>

                                <el-alert
                                    v-if="userInfo.authStatus === 3 && userInfo.authRemark"
                                    :title="`校园实名认证被驳回：${userInfo.authRemark}`"
                                    type="error"
                                    :closable="false"
                                    show-icon
                                    style="margin-bottom: 12px;" />
                                <el-alert
                                    v-else-if="userInfo.authStatus === 0"
                                    title="完成校园实名认证后即可发布闲置商品与下单交易"
                                    type="warning"
                                    :closable="false"
                                    show-icon
                                    style="margin-bottom: 12px;" />

                                <div class="user-info-details-text-edit">
                                    <el-button type="primary" icon="Edit" round @click="userInfoDialogVisible = true">编辑资料</el-button>
                                    <el-button
                                        :type="userInfo.authStatus === 2 ? 'success' : 'danger'"
                                        :plain="userInfo.authStatus === 2"
                                        icon="Checked"
                                        round
                                        @click="openVerifyDialog">
                                        {{ userInfo.authStatus === 2 ? '已实名认证' : (userInfo.authStatus === 1 ? '查看认证进度' : '校园实名认证') }}
                                    </el-button>
                                    <el-button type="info" plain icon="Medal" round @click="toPublicProfile">公开主页</el-button>
                                    <el-button type="warning" icon="Location" round @click="eidtAddress = true">校内自提地址</el-button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- 编辑个人信息弹窗 -->
                    <el-dialog
                        @close="finishEdit"
                        title="编辑个人信息"
                        v-model="userInfoDialogVisible"
                        width="420px"
                        center>
                        <div class="edit-form">
                            <div class="edit-form-item">
                                <div class="edit-tip">昵称</div>
                                <el-input
                                    v-model="userInfo.nickname"
                                    :disabled="notUserNicknameEdit"
                                    placeholder="请输入昵称"
                                    prefix-icon="User"
                                    @change="saveUserNickname">
                                    <template #append>
                                        <el-button type="warning" icon="Edit" @click="notUserNicknameEdit = false">编辑</el-button>
                                    </template>
                                </el-input>
                            </div>

                            <div class="edit-form-item" v-if="userPasswordEdit">
                                <div class="edit-tip">原密码</div>
                                <el-input v-model="userPassword1" placeholder="请输入原密码" prefix-icon="Lock" show-password></el-input>
                                <div class="edit-tip">新密码</div>
                                <el-input v-model="userPassword2" placeholder="请输入新密码（6-32位）" prefix-icon="Lock" show-password></el-input>
                                <div class="edit-tip">确认新密码</div>
                                <el-input v-model="userPassword3" placeholder="请再次输入新密码" prefix-icon="Lock" show-password></el-input>
                                <div class="edit-actions">
                                    <el-button type="primary" icon="Check" @click="savePassword">确认修改</el-button>
                                    <el-button icon="Close" @click="userPasswordEdit = false">取消</el-button>
                                </div>
                            </div>
                            <div class="edit-form-item" v-else>
                                <div class="edit-tip">密码</div>
                                <el-input model-value="******" :disabled="true" prefix-icon="Lock" show-password>
                                    <template #append>
                                        <el-button type="warning" icon="Edit" @click="userPasswordEdit = true">修改密码</el-button>
                                    </template>
                                </el-input>
                            </div>
                        </div>
                        <template #footer>
                            <span class="dialog-footer">
                                <el-button type="primary" @click="userInfoDialogVisible = false">完成</el-button>
                            </span>
                        </template>
                    </el-dialog>

                    <!-- 校园实名认证弹窗 -->
                    <el-dialog
                        title="校园身份实名认证"
                        v-model="verifyDialogVisible"
                        width="520px"
                        center>
                        <el-alert
                            v-if="userInfo.authStatus === 2"
                            title="您的校园身份已通过管理员审核认证！"
                            type="success"
                            :closable="false"
                            show-icon
                            style="margin-bottom: 16px;" />
                        <el-alert
                            v-else-if="userInfo.authStatus === 1"
                            title="您的实名认证申请正在审核中，请耐心等待管理员处理。"
                            type="warning"
                            :closable="false"
                            show-icon
                            style="margin-bottom: 16px;" />

                        <el-form :model="verifyForm" label-width="100px">
                            <el-form-item label="真实姓名" required>
                                <el-input
                                    v-model="verifyForm.realName"
                                    placeholder="请输入校园卡上的真实姓名"
                                    :disabled="userInfo.authStatus === 2" />
                            </el-form-item>
                            <el-form-item label="学号 / 工号" required>
                                <el-input
                                    v-model="verifyForm.studentNo"
                                    placeholder="请输入学号或工号"
                                    :disabled="userInfo.authStatus === 2" />
                            </el-form-item>
                            <el-form-item label="所属院系" required>
                                <el-input
                                    v-model="verifyForm.college"
                                    placeholder="如：计算机学院 / 软件学院"
                                    :disabled="userInfo.authStatus === 2" />
                            </el-form-item>
                            <el-form-item label="校园卡照片" required>
                                <div class="card-upload-box">
                                    <el-upload
                                        v-if="userInfo.authStatus !== 2"
                                        :action="uploadUrl"
                                        :headers="uploadHeaders"
                                        :show-file-list="false"
                                        :on-success="handleCampusCardSuccess"
                                        :on-error="fileHandleError"
                                        accept="image/*">
                                        <el-button type="primary" plain icon="Upload">
                                            {{ verifyForm.campusCardUrl ? '重新上传校园卡' : '上传校园卡 / 学生证照片' }}
                                        </el-button>
                                    </el-upload>
                                    <div v-if="verifyForm.campusCardUrl" class="card-preview">
                                        <el-image
                                            :src="verifyForm.campusCardUrl"
                                            :preview-src-list="[verifyForm.campusCardUrl]"
                                            fit="cover"
                                            style="width: 240px; height: 145px; border-radius: 8px; border: 1px solid #ebeef5;" />
                                    </div>
                                    <div v-else class="upload-hint">支持 JPG/PNG/WEBP，上传至阿里云 OSS，仅用于后台审核</div>
                                </div>
                            </el-form-item>
                        </el-form>
                        <template #footer>
                            <el-button @click="verifyDialogVisible = false">关闭</el-button>
                            <el-button
                                v-if="userInfo.authStatus !== 2"
                                type="primary"
                                :loading="verifySubmitting"
                                @click="submitVerify">
                                提交审核
                            </el-button>
                        </template>
                    </el-dialog>
                </el-card>

                <!-- 个人业务数据 Tabs -->
                <el-card class="user-content-card" shadow="hover">
                    <div class="idle-container">
                        <el-tabs v-model="activeName" @tab-change="handleTabChange" type="border-card" class="custom-tabs">
                            <el-tab-pane name="1">
                                <template #label><el-icon class="tab-icon"><Upload /></el-icon> 在售管理 ({{ dataList[0].length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="8">
                                <template #label><el-icon class="tab-icon"><CircleCheck /></el-icon> 已售出 ({{ soldGoodsList.length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="6">
                                <template #label><el-icon class="tab-icon"><EditPen /></el-icon> 草稿箱 ({{ draftList.length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="2">
                                <template #label><el-icon class="tab-icon"><Download /></el-icon> 已下架 ({{ dataList[1].length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="4">
                                <template #label>
                                    <el-icon class="tab-icon"><SoldOut /></el-icon>
                                    出售订单 ({{ dataList[3].length }})
                                    <el-badge v-if="pendingAcceptCount > 0" :value="pendingAcceptCount" :max="99" style="margin-left: 4px;" />
                                </template>
                            </el-tab-pane>
                            <el-tab-pane name="5">
                                <template #label><el-icon class="tab-icon"><ShoppingBag /></el-icon> 购买订单 ({{ dataList[4].length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="10">
                                <template #label><el-icon class="tab-icon"><Promotion /></el-icon> 我的求购 ({{ myWantedList.length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="3">
                                <template #label><el-icon class="tab-icon"><Star /></el-icon> 我的收藏 ({{ dataList[2].length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="7">
                                <template #label><el-icon class="tab-icon"><Clock /></el-icon> 浏览历史 ({{ historyList.length }})</template>
                            </el-tab-pane>
                            <el-tab-pane name="9">
                                <template #label><el-icon class="tab-icon"><WarningFilled /></el-icon> 举报与纠纷 ({{ myReportList.length }})</template>
                            </el-tab-pane>
                        </el-tabs>

                        <!-- Tab 8: 已售出商品（确认收货后自动标记） -->
                        <div v-if="activeName === '8'" class="idle-container-list">
                            <div v-for="(item, index) in soldGoodsList" :key="item.id || index" class="idle-container-list-item">
                                <div class="idle-container-list-item-detile" @click="$router.push({ path: '/details', query: { id: item.id } })">
                                    <el-image style="width: 100px; height: 100px; border-radius: 6px;" :src="item.imgUrl" fit="cover">
                                        <template #error>
                                            <div class="image-slot"><el-icon><Picture /></el-icon> 无图</div>
                                        </template>
                                    </el-image>
                                    <div class="idle-container-list-item-text">
                                        <div class="idle-container-list-title">
                                            <el-tag size="small" type="danger" effect="dark" style="margin-right: 6px;">已售出</el-tag>
                                            <el-tag v-if="item.itemCondition" size="small" type="warning" effect="plain" style="margin-right: 6px;">{{ item.itemCondition }}</el-tag>
                                            {{ item.idleName }}
                                        </div>
                                        <div class="idle-container-list-idle-details">{{ item.idleDetails }}</div>
                                        <div class="idle-container-list-idle-time">发布于 {{ item.timeStr }} · 已完成交易并自动下架</div>
                                        <div class="idle-item-foot">
                                            <div class="idle-prive">￥{{ item.idlePrice }}</div>
                                            <el-button type="primary" size="small" plain @click.stop="activeName = '4'">查看对应出售订单</el-button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="soldGoodsList.length === 0" class="empty-state">
                                <el-icon class="empty-icon"><CircleCheck /></el-icon>
                                <p class="empty-text">暂无已售出闲置，买家确认收货后商品将自动标记归档于此</p>
                            </div>
                        </div>

                        <!-- Tab 10: 我的求购 -->
                        <div v-else-if="activeName === '10'" class="idle-container-list">
                            <div class="history-toolbar">
                                <span class="history-count">我发布了 {{ myWantedList.length }} 条校园求购</span>
                                <el-button type="primary" size="small" round icon="Plus" @click="$router.push('/wanted')">去求购广场发布新求购</el-button>
                            </div>
                            <div v-for="(w, index) in myWantedList" :key="w.id || index" class="idle-container-list-item">
                                <div class="idle-container-list-item-detile" style="cursor: default;">
                                    <div class="idle-container-list-item-text" style="margin-left: 0;">
                                        <div class="idle-container-list-title">
                                            <el-tag size="small" :type="w.status === 1 ? 'success' : 'info'" effect="dark" style="margin-right: 6px;">
                                                {{ w.status === 1 ? '求购中' : '已求到' }}
                                            </el-tag>
                                            <el-tag size="small" type="warning" effect="plain" style="margin-right: 6px;">{{ w.itemCondition }}</el-tag>
                                            {{ w.title }}
                                        </div>
                                        <div class="idle-container-list-idle-details">{{ w.description }}</div>
                                        <div class="idle-container-list-idle-time">期望自提：{{ w.tradePlace }} · 发布于 {{ formatTimeStr(w.createTime) }}</div>
                                        <div class="idle-item-foot">
                                            <div class="idle-prive">预算上限 ￥{{ w.maxPrice }}</div>
                                            <div class="item-op-btns">
                                                <el-button v-if="w.status === 1" type="success" size="small" plain @click="toggleWantedStatus(w, 2)">标记已求到</el-button>
                                                <el-button v-else type="primary" size="small" plain @click="toggleWantedStatus(w, 1)">重新开启求购</el-button>
                                                <el-button type="danger" size="small" plain @click="removeWantedItem(w, index)">删除</el-button>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="myWantedList.length === 0" class="empty-state">
                                <el-icon class="empty-icon"><Promotion /></el-icon>
                                <p class="empty-text">暂无求购记录，找不到心仪闲置时可以发布求购让校友主动联系你</p>
                            </div>
                        </div>

                        <!-- Tab 9: 举报与交易纠纷记录 -->
                        <div v-else-if="activeName === '9'" class="idle-container-list">
                            <div v-for="rep in myReportList" :key="rep.id" class="idle-container-list-item">
                                <div class="idle-container-list-item-detile" style="cursor: default;">
                                    <div class="idle-container-list-item-text" style="margin-left: 0;">
                                        <div class="idle-container-list-title">
                                            <el-tag size="small" :type="rep.reportScene === 'ORDER_DISPUTE' ? 'danger' : 'warning'" effect="dark" style="margin-right: 6px;">
                                                {{ rep.reportScene === 'ORDER_DISPUTE' ? '交易纠纷' : '违规商品反馈' }}
                                            </el-tag>
                                            <el-tag size="small" :type="rep.status === 0 ? 'warning' : (rep.status === 1 ? 'success' : 'info')" style="margin-right: 6px;">
                                                {{ rep.status === 0 ? '待管理员审核' : (rep.status === 1 ? '已核实处理' : '已驳回') }}
                                            </el-tag>
                                            {{ rep.reasonType }} · {{ (rep.idleItem && rep.idleItem.idleName) || `商品 #${rep.idleId}` }}
                                        </div>
                                        <div class="idle-container-list-idle-details">反馈说明：{{ rep.reasonDetail }}</div>
                                        <div class="idle-container-list-idle-time">
                                            提交时间：{{ formatTimeStr(rep.createTime) }}
                                            <span v-if="rep.order"> ｜ 关联订单：{{ rep.order.orderNumber }}</span>
                                            <span v-if="rep.handleRemark" style="color: #137963; font-weight: 500;"> ｜ 管理员反馈：{{ rep.handleRemark }}</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="myReportList.length === 0" class="empty-state">
                                <el-icon class="empty-icon"><WarningFilled /></el-icon>
                                <p class="empty-text">暂无违规反馈或交易纠纷记录</p>
                            </div>
                        </div>

                        <!-- Tab 6: 草稿箱 -->
                        <div v-else-if="activeName === '6'" class="idle-container-list">
                            <div v-for="(item, index) in draftList" :key="item.id || index" class="idle-container-list-item">
                                <div class="idle-container-list-item-detile" @click="editIdleItem(item.id)">
                                    <el-image style="width: 100px; height: 100px; border-radius: 6px;" :src="item.imgUrl" fit="cover">
                                        <template #error>
                                            <div class="image-slot"><el-icon><Picture /></el-icon> 无图</div>
                                        </template>
                                    </el-image>
                                    <div class="idle-container-list-item-text">
                                        <div class="idle-container-list-title">
                                            <el-tag size="small" type="info" style="margin-right: 6px;">草稿</el-tag>
                                            <el-tag v-if="item.itemCondition" size="small" type="warning" effect="plain" style="margin-right: 6px;">{{ item.itemCondition }}</el-tag>
                                            {{ item.idleName }}
                                        </div>
                                        <div class="idle-container-list-idle-details">{{ item.idleDetails }}</div>
                                        <div class="idle-container-list-idle-time">保存于 {{ item.timeStr }} · {{ item.idlePlace }}</div>
                                        <div class="idle-item-foot">
                                            <div class="idle-prive">￥{{ item.idlePrice }}</div>
                                            <div class="item-op-btns">
                                                <el-button type="primary" size="small" plain @click.stop="editIdleItem(item.id)">编辑草稿</el-button>
                                                <el-button type="success" size="small" @click.stop="publishDraft(item, index)">立即发布</el-button>
                                                <el-button type="danger" size="small" plain @click.stop="deleteDraft(item, index)">删除</el-button>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="draftList.length === 0" class="empty-state">
                                <el-icon class="empty-icon"><EditPen /></el-icon>
                                <p class="empty-text">草稿箱为空，发布闲置时可暂存草稿</p>
                            </div>
                        </div>

                        <!-- Tab 7: 浏览历史 -->
                        <div v-else-if="activeName === '7'" class="idle-container-list">
                            <div v-if="historyList.length > 0" class="history-toolbar">
                                <span class="history-count">最近浏览过 {{ historyList.length }} 件校园闲置</span>
                                <el-button type="danger" link icon="Delete" @click="clearAllHistory">清空全部足迹</el-button>
                            </div>
                            <div v-for="(item, index) in historyList" :key="item.id || index" class="idle-container-list-item">
                                <div class="idle-container-list-item-detile" @click="toDetails('7', item)">
                                    <el-image style="width: 100px; height: 100px; border-radius: 6px;" :src="item.imgUrl" fit="cover">
                                        <template #error>
                                            <div class="image-slot"><el-icon><Picture /></el-icon> 无图</div>
                                        </template>
                                    </el-image>
                                    <div class="idle-container-list-item-text">
                                        <div class="idle-container-list-title">
                                            <el-tag v-if="item.itemCondition" size="small" type="warning" effect="plain" style="margin-right: 6px;">{{ item.itemCondition }}</el-tag>
                                            {{ item.idleName }}
                                        </div>
                                        <div class="idle-container-list-idle-details">{{ item.idleDetails }}</div>
                                        <div class="idle-container-list-idle-time">最近浏览：{{ item.timeStr }}</div>
                                        <div class="idle-item-foot">
                                            <div class="idle-prive">￥{{ item.idlePrice }}</div>
                                            <el-button type="danger" size="small" plain @click.stop="removeHistory(item, index)">删除记录</el-button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div v-if="historyList.length === 0" class="empty-state">
                                <el-icon class="empty-icon"><Clock /></el-icon>
                                <p class="empty-text">暂无浏览足迹，快去集市逛逛吧</p>
                            </div>
                        </div>

                        <!-- Tab 1~5: 在售、已下架、收藏、出售订单、购买订单 -->
                        <div v-else class="idle-container-list">
                            <!-- 订单状态筛选条（仅 Tab 4 / Tab 5 展示） -->
                            <div v-if="activeName === '4' || activeName === '5'" class="order-filter-bar">
                                <el-radio-group v-model="orderFilterStatus" size="small">
                                    <el-radio-button value="all">全部订单</el-radio-button>
                                    <el-radio-button value="0">待接单</el-radio-button>
                                    <el-radio-button value="1">已接单待面交</el-radio-button>
                                    <el-radio-button value="2">待收货</el-radio-button>
                                    <el-radio-button value="3">已完成</el-radio-button>
                                    <el-radio-button value="closed">已取消/拒绝</el-radio-button>
                                </el-radio-group>
                            </div>

                            <div v-for="(item, index) in displayedTabList" :key="item.id || index" class="idle-container-list-item">
                                <div class="idle-container-list-item-detile" @click="toDetails(activeName, item)">
                                    <el-image style="width: 100px; height: 100px; border-radius: 6px;" :src="item.imgUrl" fit="cover">
                                        <template #error>
                                            <div class="image-slot"><el-icon><Picture /></el-icon> 无图</div>
                                        </template>
                                    </el-image>
                                    <div class="idle-container-list-item-text">
                                        <div class="idle-container-list-title">
                                            <el-tag v-if="activeName === '1' && item.idleStatus === 4" size="small" type="warning" effect="dark" style="margin-right: 6px;">
                                                交易锁定中
                                            </el-tag>
                                            <el-tag v-if="item.itemCondition" size="small" type="warning" effect="plain" style="margin-right: 6px;">{{ item.itemCondition }}</el-tag>
                                            {{ item.idleName }}
                                        </div>
                                        <div class="idle-container-list-idle-details">{{ item.idleDetails }}</div>
                                        <div class="idle-container-list-idle-time">
                                            {{ item.timeStr }}
                                            <span v-if="(activeName === '4' || activeName === '5') && item.meetupTime"> · 约定：{{ item.meetupTime }}</span>
                                            <span v-if="(activeName === '4' || activeName === '5') && item.counterpartyName"> · {{ activeName === '4' ? '买家' : '卖家' }}：{{ item.counterpartyName }}</span>
                                        </div>

                                        <div class="idle-item-foot">
                                            <div class="idle-prive">
                                                ￥{{ item.idlePrice }}
                                                <el-tag
                                                    v-if="activeName === '4' || activeName === '5'"
                                                    size="small"
                                                    :type="getOrderStatusMeta(item.orderStatus).type"
                                                    style="margin-left: 8px;">
                                                    {{ getOrderStatusMeta(item.orderStatus).text }}
                                                </el-tag>
                                            </div>
                                            <div class="item-op-btns">
                                                <!-- 在售/下架管理操作 -->
                                                <el-button
                                                    v-if="(activeName === '1' && item.idleStatus !== 4) || activeName === '2'"
                                                    type="primary"
                                                    size="small"
                                                    plain
                                                    @click.stop="editIdleItem(item.id)">
                                                    编辑
                                                </el-button>
                                                <el-button
                                                    v-if="activeName === '1' && item.idleStatus === 4"
                                                    type="warning"
                                                    size="small"
                                                    plain
                                                    @click.stop="activeName = '4'">
                                                    查看锁定订单
                                                </el-button>
                                                <el-button
                                                    v-if="activeName === '2'"
                                                    type="success"
                                                    size="small"
                                                    plain
                                                    @click.stop="relistIdleItem(item, index)">
                                                    重新上架
                                                </el-button>
                                                <el-button
                                                    v-if="activeName !== '4' && activeName !== '5' && !(activeName === '1' && item.idleStatus === 4)"
                                                    type="danger"
                                                    size="small"
                                                    plain
                                                    @click.stop="handle(activeName, item, index)">
                                                    {{ handleName[Number(activeName) - 1] }}
                                                </el-button>

                                                <!-- 卖家出售订单快捷操作（接单 / 拒绝 / 交接 / 评价） -->
                                                <template v-if="activeName === '4'">
                                                    <el-button
                                                        v-if="item.orderStatus === 0"
                                                        type="primary"
                                                        size="small"
                                                        @click.stop="quickAcceptOrder(item)">
                                                        接单锁定
                                                    </el-button>
                                                    <el-button
                                                        v-if="item.orderStatus === 0"
                                                        type="danger"
                                                        size="small"
                                                        plain
                                                        @click.stop="quickRejectOrder(item)">
                                                        拒绝
                                                    </el-button>
                                                    <el-button
                                                        v-if="item.orderStatus === 1"
                                                        type="primary"
                                                        size="small"
                                                        plain
                                                        @click.stop="quickDeliverOrder(item)">
                                                        确认交接
                                                    </el-button>
                                                    <el-button
                                                        v-if="item.orderStatus === 3"
                                                        type="success"
                                                        size="small"
                                                        plain
                                                        @click.stop="toDetails(activeName, item)">
                                                        查看/评价
                                                    </el-button>
                                                </template>

                                                <!-- 买家购买订单快捷操作（确认收货 / 取消 / 评价） -->
                                                <template v-if="activeName === '5'">
                                                    <el-button
                                                        v-if="item.orderStatus === 1 || item.orderStatus === 2"
                                                        type="success"
                                                        size="small"
                                                        @click.stop="quickConfirmReceipt(item)">
                                                        确认收货
                                                    </el-button>
                                                    <el-button
                                                        v-if="item.orderStatus === 0 || item.orderStatus === 1"
                                                        type="danger"
                                                        size="small"
                                                        plain
                                                        @click.stop="quickCancelOrder(item)">
                                                        取消订单
                                                    </el-button>
                                                    <el-button
                                                        v-if="item.orderStatus === 3"
                                                        type="primary"
                                                        size="small"
                                                        plain
                                                        @click.stop="toDetails(activeName, item)">
                                                        查看/评价
                                                    </el-button>
                                                </template>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div v-if="displayedTabList.length === 0" class="empty-state">
                                <el-icon class="empty-icon"><component :is="getEmptyIcon(activeName)" /></el-icon>
                                <p class="empty-text">{{ getEmptyText(activeName) }}</p>
                            </div>
                        </div>
                    </div>
                </el-card>
            </div>

            <!-- 校内自提地址管理 -->
            <div v-show="eidtAddress" class="address-container">
                <el-card class="address-card" shadow="hover">
                    <template #header>
                        <div class="address-header">
                            <el-page-header @back="eidtAddress = false" content="校内自提/收货地址管理"></el-page-header>
                        </div>
                    </template>

                    <el-card class="new-address-card" shadow="hover">
                        <template #header>
                            <div class="new-address-header">
                                <span><el-icon><Plus /></el-icon> 新增校内自提地址</span>
                                <span class="address-limit-hint">最多添加 5 个地址</span>
                            </div>
                        </template>

                        <el-form label-position="top" :model="addressInfo" class="address-form">
                            <el-row :gutter="20">
                                <el-col :xs="24" :sm="12">
                                    <el-form-item label="联系人姓名">
                                        <el-input
                                            placeholder="请输入收货人姓名"
                                            v-model="addressInfo.consigneeName"
                                            maxlength="10"
                                            prefix-icon="User"
                                            show-word-limit>
                                        </el-input>
                                    </el-form-item>
                                </el-col>
                                <el-col :xs="24" :sm="12">
                                    <el-form-item label="手机号码">
                                        <el-input
                                            placeholder="请输入 11 位联系手机号"
                                            v-model="addressInfo.consigneePhone"
                                            prefix-icon="Iphone"
                                            @input="addressInfo.consigneePhone = addressInfo.consigneePhone.replace(/[^\d]/g, '').slice(0, 11)"
                                            minlength="11"
                                            maxlength="11"
                                            show-word-limit>
                                        </el-input>
                                    </el-form-item>
                                </el-col>
                            </el-row>

                            <el-form-item label="校内宿舍 / 自提区域">
                                <el-cascader
                                    placeholder="请选择宿舍楼栋或校内公共自提点"
                                    :options="options"
                                    v-model="selectedOptions"
                                    @change="handleAddressChange"
                                    :separator="' '"
                                    style="width: 100%">
                                </el-cascader>
                            </el-form-item>

                            <el-form-item label="详细寝室号或自提备注">
                                <el-input
                                    type="textarea"
                                    :rows="2"
                                    placeholder="例：11号楼305室，或图书馆一楼东侧大厅"
                                    v-model="addressInfo.detailAddress"
                                    maxlength="50"
                                    show-word-limit>
                                </el-input>
                            </el-form-item>

                            <el-form-item>
                                <el-checkbox v-model="addressInfo.defaultFlag">设置为默认自提地址</el-checkbox>
                            </el-form-item>

                            <el-form-item class="address-actions">
                                <el-button type="primary" icon="Check" @click="saveAddress">保存地址</el-button>
                                <el-button icon="Refresh" @click="resetAddressForm">重置</el-button>
                            </el-form-item>
                        </el-form>
                    </el-card>

                    <div class="address-list-section">
                        <div class="address-list-header">
                            <el-icon><Location /></el-icon> 已保存的校内地址
                            <span class="address-count">共 {{ addressData.length }} 个</span>
                        </div>

                        <div v-if="addressData.length === 0" class="empty-address">
                            <el-icon><MapLocation /></el-icon>
                            <p>您还没有添加任何校内地址</p>
                        </div>

                        <el-row :gutter="20" v-else>
                            <el-col :xs="24" :sm="12" v-for="(address, index) in addressData" :key="address.id || index">
                                <el-card class="address-item" :class="{ 'default-address': address.defaultFlag }" shadow="hover">
                                    <div class="address-item-header">
                                        <span class="address-name">{{ address.consigneeName }}</span>
                                        <span class="address-phone">{{ address.consigneePhone }}</span>
                                        <el-tag v-if="address.defaultFlag" size="small" type="success">默认</el-tag>
                                    </div>
                                    <div class="address-item-content">
                                        <el-icon><LocationInformation /></el-icon>
                                        <span class="address-detail">{{ address.detailAddressText }}</span>
                                    </div>
                                    <div class="address-item-actions">
                                        <el-button size="small" type="primary" plain icon="Edit" @click="handleEdit(index, address)">编辑</el-button>
                                        <el-button v-if="!address.defaultFlag" size="small" type="success" plain icon="Star" @click="handleSetDefault(index, address)">设为默认</el-button>
                                        <el-button size="small" type="danger" plain icon="Delete" @click="handleDelete(index, address)">删除</el-button>
                                    </div>
                                </el-card>
                            </el-col>
                        </el-row>
                    </div>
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
import options from '../common/country-data.js';
import { clearUserToken, getUploadHeaders } from '../../utils/auth';
import {
  API_BASE_URL,
  getAuthStatusMeta,
  getCreditLevel,
  getOrderStatusMeta,
  safeParsePictureList,
  formatTimeStr
} from '../../utils/campus';

export default {
  name: 'me',
  components: {
    AppHead,
    AppBody,
    AppFoot
  },
  data() {
    return {
      uploadUrl: `${API_BASE_URL}/file`,
      uploadHeaders: getUploadHeaders(),
      imgFileList: [],
      addressInfo: {
        consigneeName: '',
        consigneePhone: '',
        provinceName: '',
        cityName: '',
        regionName: '',
        detailAddress: '',
        defaultFlag: false
      },
      activeName: '1',
      handleName: ['下架', '删除', '取消收藏', '', ''],
      dataList: [[], [], [], [], []],
      soldGoodsList: [],
      draftList: [],
      historyList: [],
      myWantedList: [],
      myReportList: [],
      orderFilterStatus: 'all',
      orderStatus: ['待卖家接单', '已接单·待面交', '已交接·待收货', '已完成', '已取消', '已拒绝'],
      userInfoDialogVisible: false,
      verifyDialogVisible: false,
      verifySubmitting: false,
      verifyForm: {
        realName: '',
        studentNo: '',
        college: '',
        campusCardUrl: ''
      },
      notUserNicknameEdit: true,
      userPasswordEdit: false,
      userPassword1: '',
      userPassword2: '',
      userPassword3: '',
      eidtAddress: false,
      selectedOptions: [],
      options: options,
      userInfo: {
        id: null,
        accountNumber: '',
        avatar: '',
        nickname: '',
        signInTime: '',
        studentNo: '',
        campusEmail: '',
        realName: '',
        college: '',
        campusCardUrl: '',
        authStatus: 0,
        authRemark: '',
        creditScore: 100
      },
      addressData: []
    };
  },
  computed: {
    authMeta() {
      return getAuthStatusMeta(this.userInfo.authStatus);
    },
    creditMeta() {
      return getCreditLevel(this.userInfo.creditScore);
    },
    pendingAcceptCount() {
      return (this.dataList[3] || []).filter(o => o.orderStatus === 0).length;
    },
    displayedTabList() {
      const idx = Number(this.activeName) - 1;
      const list = this.dataList[idx] || [];
      if (this.activeName !== '4' && this.activeName !== '5') {
        return list;
      }
      if (this.orderFilterStatus === 'all') return list;
      if (this.orderFilterStatus === 'closed') {
        return list.filter(o => o.orderStatus === 4 || o.orderStatus === 5);
      }
      return list.filter(o => String(o.orderStatus) === String(this.orderFilterStatus));
    }
  },
  created() {
    this.loadLatestUserInfo();
    if (this.$route.query.tab) {
      this.activeName = String(this.$route.query.tab);
    }
    this.getAddressData();
    this.getIdleItemData();
    this.getMyOrder();
    this.getMySoldIdle();
    this.getMyFavorite();
    this.getBrowseHistoryData();
    this.getMyWantedData();
    this.getMyReportsData();
  },
  methods: {
    formatTimeStr,
    getOrderStatusMeta,
    loadLatestUserInfo() {
      this.$api.getUserInfo().then(res => {
        if (res.status_code === 1 && res.data) {
          if (res.data.signInTime) {
            res.data.signInTime = res.data.signInTime.substring(0, 10);
          }
          this.$globalData.userInfo = res.data;
          this.userInfo = res.data;
          if (this.$route.query.verify === '1') {
            this.openVerifyDialog();
          }
        }
      }).catch(() => {});
    },
    openVerifyDialog() {
      this.verifyForm = {
        realName: this.userInfo.realName || '',
        studentNo: this.userInfo.studentNo || '',
        college: this.userInfo.college || '',
        campusCardUrl: this.userInfo.campusCardUrl || ''
      };
      this.verifyDialogVisible = true;
    },
    handleCampusCardSuccess(response) {
      if (response && response.status_code === 1 && response.data) {
        this.verifyForm.campusCardUrl = response.data;
        this.$message.success('校园卡照片上传成功');
      } else {
        this.$message.error((response && response.msg) || '校园卡上传失败');
      }
    },
    submitVerify() {
      if (!this.verifyForm.realName || !this.verifyForm.studentNo || !this.verifyForm.college || !this.verifyForm.campusCardUrl) {
        this.$message.warning('请完整填写真实姓名、学号、院系并上传校园卡照片');
        return;
      }
      this.verifySubmitting = true;
      this.$api.submitCampusVerify({
        realName: this.verifyForm.realName.trim(),
        studentNo: this.verifyForm.studentNo.trim(),
        college: this.verifyForm.college.trim(),
        campusCardUrl: this.verifyForm.campusCardUrl
      }).then(res => {
        this.verifySubmitting = false;
        if (res.status_code === 1) {
          if (res.data) {
            if (res.data.signInTime) res.data.signInTime = res.data.signInTime.substring(0, 10);
            this.userInfo = res.data;
            this.$globalData.userInfo = res.data;
          } else {
            this.loadLatestUserInfo();
          }
          this.verifyDialogVisible = false;
          this.$message.success('校园实名认证已提交，请等待管理员审核');
        } else {
          this.$message.error(res.msg || '提交失败');
        }
      }).catch(() => {
        this.verifySubmitting = false;
        this.$message.error('网络异常，请稍后重试');
      });
    },
    toPublicProfile() {
      if (this.userInfo.id) {
        this.$router.push({ path: '/user-profile', query: { userId: this.userInfo.id } });
      }
    },
    getEmptyIcon(tabName) {
      const icons = {
        '1': 'Upload',
        '2': 'Download',
        '3': 'Star',
        '4': 'SoldOut',
        '5': 'ShoppingBag'
      };
      return icons[tabName] || 'Document';
    },
    getEmptyText(tabName) {
      const texts = {
        '1': '您还没有正在出售的闲置商品',
        '2': '没有已下架的商品',
        '3': '您还没有收藏心仪的校园闲置',
        '4': '您还没有出售记录',
        '5': '您还没有购买记录'
      };
      return texts[tabName] || '暂无数据';
    },
    getMyFavorite() {
      this.$api.getMyFavorite().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.dataList[2] = res.data.filter(r => r.idleItem).map(r => {
            const pics = safeParsePictureList(r.idleItem.pictureList);
            return {
              favoriteId: r.id,
              id: r.idleItem.id,
              imgUrl: pics.length > 0 ? pics[0] : '',
              idleName: r.idleItem.idleName,
              idleDetails: r.idleItem.idleDetails,
              itemCondition: r.idleItem.itemCondition,
              timeStr: formatTimeStr(r.createTime),
              idlePrice: r.idleItem.idlePrice
            };
          });
        }
      });
    },
    getMySoldIdle() {
      this.$api.getMySoldIdle().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.dataList[3] = res.data.filter(r => r.idleItem).map(r => {
            const pics = safeParsePictureList(r.idleItem.pictureList);
            return {
              id: r.id,
              imgUrl: pics.length > 0 ? pics[0] : '',
              idleName: r.idleItem.idleName,
              idleDetails: r.idleItem.idleDetails,
              itemCondition: r.idleItem.itemCondition,
              timeStr: formatTimeStr(r.createTime),
              meetupTime: r.meetupTime,
              counterpartyName: (r.user && r.user.nickname) || '',
              idlePrice: r.orderPrice,
              orderStatus: r.orderStatus
            };
          });
        }
      });
    },
    getMyOrder() {
      this.$api.getMyOrder().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.dataList[4] = res.data.filter(r => r.idleItem).map(r => {
            const pics = safeParsePictureList(r.idleItem.pictureList);
            return {
              id: r.id,
              imgUrl: pics.length > 0 ? pics[0] : '',
              idleName: r.idleItem.idleName,
              idleDetails: r.idleItem.idleDetails,
              itemCondition: r.idleItem.itemCondition,
              timeStr: formatTimeStr(r.createTime),
              meetupTime: r.meetupTime,
              counterpartyName: (r.idleItem.user && r.idleItem.user.nickname) || '',
              idlePrice: r.orderPrice,
              orderStatus: r.orderStatus
            };
          });
        }
      });
    },
    getIdleItemData() {
      this.$api.getAllIdleItem().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          const online = [];
          const offline = [];
          const drafts = [];
          const sold = [];
          for (const item of res.data) {
            item.timeStr = formatTimeStr(item.releaseTime);
            const pics = safeParsePictureList(item.pictureList);
            item.imgUrl = pics.length > 0 ? pics[0] : '';
            if (item.idleStatus === 1 || item.idleStatus === 4) {
              online.push(item);
            } else if (item.idleStatus === 2) {
              offline.push(item);
            } else if (item.idleStatus === 3) {
              drafts.push(item);
            } else if (item.idleStatus === 5) {
              sold.push(item);
            }
          }
          this.dataList[0] = online;
          this.dataList[1] = offline;
          this.draftList = drafts;
          this.soldGoodsList = sold;
        }
      });
    },
    getMyWantedData() {
      this.$api.getMyWantedItems().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.myWantedList = res.data;
        }
      }).catch(() => {});
    },
    toggleWantedStatus(w, nextStatus) {
      this.$api.updateWantedItem({ id: w.id, status: nextStatus }).then(res => {
        if (res.status_code === 1) {
          w.status = nextStatus;
          this.$message.success(nextStatus === 2 ? '已标记为“已求到”' : '已重新开启求购');
        } else {
          this.$message.error(res.msg || '更新失败');
        }
      });
    },
    removeWantedItem(w, idx) {
      this.$confirm('确定删除该条求购信息吗？', '提示', { type: 'warning' }).then(() => {
        this.$api.deleteWantedItem(w.id).then(res => {
          if (res.status_code === 1) {
            this.myWantedList.splice(idx, 1);
            this.$message.success('求购信息已删除');
          }
        });
      }).catch(() => {});
    },
    getMyReportsData() {
      this.$api.getMyReports().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.myReportList = res.data;
        }
      }).catch(() => {});
    },
    quickAcceptOrder(item) {
      this.$confirm(`确认接受《${item.idleName}》订单并锁定该商品吗？`, '卖家接单', {
        confirmButtonText: '确认接单锁定',
        cancelButtonText: '取消',
        type: 'primary'
      }).then(() => {
        this.$api.acceptOrder({ id: item.id }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已接单并锁定商品！');
            this.getMySoldIdle();
            this.getIdleItemData();
          } else {
            this.$message.error(res.msg || '接单失败');
          }
        });
      }).catch(() => {});
    },
    quickRejectOrder(item) {
      this.$prompt('请填写拒绝该订单的原因', '拒绝订单', {
        confirmButtonText: '确认拒绝',
        cancelButtonText: '取消',
        inputPlaceholder: '如：价格未谈拢、暂不出或时间冲突'
      }).then(({ value }) => {
        this.$api.rejectOrder({ id: item.id, reason: (value || '').trim() || '卖家暂不方便交易' }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已拒绝订单');
            this.getMySoldIdle();
          } else {
            this.$message.error(res.msg || '操作失败');
          }
        });
      }).catch(() => {});
    },
    quickDeliverOrder(item) {
      this.$confirm(`确认已完成《${item.idleName}》的校内当面交接吗？`, '确认当面交接', {
        confirmButtonText: '确认已交接',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        this.$api.deliverOrder({ id: item.id }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已确认交接，等待买家确认收货');
            this.getMySoldIdle();
          } else {
            this.$message.error(res.msg || '操作失败');
          }
        });
      }).catch(() => {});
    },
    quickConfirmReceipt(item) {
      this.$confirm(`确认已收到《${item.idleName}》且验货无误？确认后商品将自动标记为“已售出”并下架。`, '确认收货', {
        confirmButtonText: '确认收货',
        cancelButtonText: '取消',
        type: 'success'
      }).then(() => {
        this.$api.confirmOrder({ id: item.id }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('确认收货成功！欢迎前往订单页评价卖家');
            this.getMyOrder();
          } else {
            this.$message.error(res.msg || '确认收货失败');
          }
        });
      }).catch(() => {});
    },
    quickCancelOrder(item) {
      this.$prompt('请填写取消订单原因（若商品已锁定将自动解锁上架）', '取消订单', {
        confirmButtonText: '确认取消',
        cancelButtonText: '返回',
        inputPlaceholder: '如：临时不需要、改约其他商品等'
      }).then(({ value }) => {
        this.$api.cancelOrder({ id: item.id, reason: (value || '').trim() || '买家主动取消' }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('订单已取消');
            this.getMyOrder();
          } else {
            this.$message.error(res.msg || '取消失败');
          }
        });
      }).catch(() => {});
    },
    getBrowseHistoryData() {
      this.$api.getBrowseHistory({ limit: 30 }).then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.historyList = res.data.filter(h => h.idleItem).map(h => {
            const pics = safeParsePictureList(h.idleItem.pictureList);
            return {
              historyId: h.id,
              id: h.idleItem.id,
              imgUrl: pics.length > 0 ? pics[0] : '',
              idleName: h.idleItem.idleName,
              idleDetails: h.idleItem.idleDetails,
              itemCondition: h.idleItem.itemCondition,
              idlePrice: h.idleItem.idlePrice,
              timeStr: formatTimeStr(h.viewTime)
            };
          });
        }
      }).catch(() => {});
    },
    removeHistory(item, index) {
      this.$api.deleteBrowseHistory(item.historyId).then(res => {
        if (res.status_code === 1) {
          this.historyList.splice(index, 1);
          this.$message.success('已删除该条浏览记录');
        }
      });
    },
    clearAllHistory() {
      this.$confirm('确定清空全部浏览历史吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$api.clearBrowseHistory().then(res => {
          if (res.status_code === 1) {
            this.historyList = [];
            this.$message.success('浏览历史已清空');
          }
        });
      }).catch(() => {});
    },
    editIdleItem(idleId) {
      this.$router.push({ path: '/release', query: { editId: idleId } });
    },
    publishDraft(item, index) {
      this.$confirm('确定将该草稿立即发布到校园集市吗？', '发布确认', {
        confirmButtonText: '立即发布',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        this.$api.updateIdleItem({
          id: item.id,
          idleStatus: 1
        }).then(res => {
          if (res.status_code === 1) {
            this.draftList.splice(index, 1);
            item.idleStatus = 1;
            this.dataList[0].unshift(item);
            this.$message.success('草稿已发布上架！');
          } else {
            this.$message.error(res.msg || '发布失败');
          }
        });
      }).catch(() => {});
    },
    deleteDraft(item, index) {
      this.$confirm('确定删除该草稿吗？', '提示', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$api.updateIdleItem({ id: item.id, idleStatus: 0 }).then(res => {
          if (res.status_code === 1) {
            this.draftList.splice(index, 1);
            this.$message.success('草稿已删除');
          } else {
            this.$message.error(res.msg || '删除失败');
          }
        });
      }).catch(() => {});
    },
    relistIdleItem(item, index) {
      this.$api.updateIdleItem({ id: item.id, idleStatus: 1 }).then(res => {
        if (res.status_code === 1) {
          this.dataList[1].splice(index, 1);
          item.idleStatus = 1;
          this.dataList[0].unshift(item);
          this.$message.success('商品已重新上架！');
        } else {
          this.$message.error(res.msg || '上架失败');
        }
      });
    },
    getAddressData() {
      this.$api.getAddress().then(res => {
        if (res.status_code === 1 && Array.isArray(res.data)) {
          this.addressData = res.data.map(a => ({
            ...a,
            detailAddressText: `${a.provinceName || ''}${a.cityName || ''}${a.regionName || ''}${a.detailAddress || ''}`,
            defaultAddress: a.defaultFlag ? '默认地址' : '设为默认'
          }));
        }
      });
    },
    handleTabChange(name) {
      this.orderFilterStatus = 'all';
      if (name === '7') {
        this.getBrowseHistoryData();
      } else if (name === '9') {
        this.getMyReportsData();
      } else if (name === '10') {
        this.getMyWantedData();
      } else if (name === '4') {
        this.getMySoldIdle();
      } else if (name === '5') {
        this.getMyOrder();
      }
    },
    saveUserNickname() {
      this.notUserNicknameEdit = true;
      this.$api.updateUserPublicInfo({
        nickname: this.userInfo.nickname
      }).then(res => {
        if (res.status_code === 1) {
          this.$globalData.userInfo.nickname = this.userInfo.nickname;
          this.$message.success('昵称更新成功');
        } else {
          this.$message.error(res.msg || '昵称更新失败');
        }
      });
    },
    savePassword() {
      if (!this.userPassword1 || !this.userPassword2) {
        this.$message.error('密码不能为空');
      } else if (this.userPassword2 === this.userPassword3) {
        this.$api.updatePassword({
          oldPassword: this.userPassword1,
          newPassword: this.userPassword2
        }).then(res => {
          if (res.status_code === 1) {
            this.userPasswordEdit = false;
            this.userInfoDialogVisible = false;
            clearUserToken();
            this.$globalData.userInfo = { nickname: '' };
            this.$message.success('密码修改成功，请使用新密码重新登录');
            this.userPassword1 = '';
            this.userPassword2 = '';
            this.userPassword3 = '';
            this.$router.replace({ path: '/login' });
          } else {
            this.$message.error(res.msg || '旧密码错误，修改失败');
          }
        });
      } else {
        this.$message.error('两次输入的密码不一致');
      }
    },
    finishEdit() {
      this.notUserNicknameEdit = true;
      this.userInfoDialogVisible = false;
      this.userPasswordEdit = false;
    },
    handleAddressChange(value) {
      this.addressInfo.provinceName = value[0] || '';
      this.addressInfo.cityName = value[1] || '';
      this.addressInfo.regionName = value[2] || '';
    },
    handleEdit(index, row) {
      this.addressInfo = JSON.parse(JSON.stringify(row));
      this.selectedOptions = [row.provinceName, row.cityName, row.regionName];
    },
    handleDelete(index, row) {
      this.$confirm('是否确定删除该校内地址?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$api.deleteAddress({ id: row.id }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('删除成功');
            this.addressData.splice(index, 1);
            if (row.defaultFlag && this.addressData.length > 0) {
              this.addressData[0].defaultFlag = true;
              this.update({ id: this.addressData[0].id, defaultFlag: true });
            }
          } else {
            this.$message.error('删除失败');
          }
        });
      }).catch(() => {});
    },
    handleSetDefault(index, row) {
      row.defaultFlag = true;
      this.update(row);
    },
    toDetails(activeName, item) {
      if (activeName === '4' || activeName === '5') {
        this.$router.push({ path: '/order', query: { id: item.id } });
      } else {
        this.$router.push({ path: '/details', query: { id: item.id } });
      }
    },
    handle(activeName, item, index) {
      this.$confirm('是否确认执行此操作？', '提示', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if (activeName === '1') {
          this.$api.updateIdleItem({ id: item.id, idleStatus: 2 }).then(res => {
            if (res.status_code === 1) {
              this.dataList[0].splice(index, 1);
              item.idleStatus = 2;
              this.dataList[1].unshift(item);
              this.$message.success('已下架');
            } else {
              this.$message.error(res.msg);
            }
          });
        } else if (activeName === '2') {
          this.$api.updateIdleItem({ id: item.id, idleStatus: 0 }).then(res => {
            if (res.status_code === 1) {
              this.dataList[1].splice(index, 1);
              this.$message.success('已删除');
            } else {
              this.$message.error(res.msg);
            }
          });
        } else if (activeName === '3') {
          this.$api.deleteFavorite({ id: item.favoriteId }).then(res => {
            if (res.status_code === 1) {
              this.$message.success('已取消收藏');
              this.dataList[2].splice(index, 1);
            } else {
              this.$message.error(res.msg);
            }
          });
        }
      }).catch(() => {});
    },
    fileHandleSuccess(response) {
      this.imgFileList = [];
      if (!response || response.status_code !== 1 || !response.data) {
        this.$message.error((response && response.msg) || '头像上传失败');
        return;
      }
      const imgUrl = response.data;
      this.$api.updateUserPublicInfo({ avatar: imgUrl }).then(res => {
        if (res.status_code === 1) {
          this.userInfo.avatar = imgUrl;
          this.$globalData.userInfo.avatar = imgUrl;
          this.$message.success('头像更新成功');
        } else {
          this.$message.error(res.msg || '头像保存失败');
        }
      });
    },
    fileHandleError() {
      this.imgFileList = [];
      this.$message.error('图片上传失败，请检查登录状态或 OSS 配置');
    },
    update(data) {
      this.$api.updateAddress(data).then(res => {
        if (res.status_code === 1) {
          this.getAddressData();
          this.$message.success('修改成功');
        } else {
          this.$message.error('修改失败');
        }
      });
    },
    saveAddress() {
      const phone = (this.addressInfo.consigneePhone || '').trim();
      if (!/^\d{11}$/.test(phone)) {
        this.$message.error('请输入 11 位数字手机号码');
        return;
      }
      this.addressInfo.consigneePhone = phone;
      if (this.addressInfo.id) {
        this.update(this.addressInfo);
        this.resetAddressForm();
      } else {
        if (this.addressData.length >= 5) {
          this.$message.error('已达到最大地址数量（5个）');
          return;
        }
        this.$api.addAddress(this.addressInfo).then(res => {
          if (res.status_code === 1) {
            this.getAddressData();
            this.$message.success('新增校内地址成功');
            this.resetAddressForm();
          } else {
            this.$message.error(res.msg || '新增失败');
          }
        });
      }
    },
    resetAddressForm() {
      this.addressInfo = {
        consigneeName: '',
        consigneePhone: '',
        provinceName: '',
        cityName: '',
        regionName: '',
        detailAddress: '',
        defaultFlag: false
      };
      this.selectedOptions = [];
    }
  }
};
</script>

<style scoped>
.profile-container {
    padding: 20px;
}

.user-profile-card, .user-content-card {
    margin-bottom: 20px;
    border-radius: 10px;
    overflow: hidden;
}

.user-info-container {
    width: 100%;
    padding: 12px 0;
}

.user-info-details {
    display: flex;
    align-items: center;
    width: 100%;
    gap: 28px;
}

.avatar-uploader {
    position: relative;
    cursor: pointer;
    flex-shrink: 0;
}

.user-avatar {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.12);
    border: 2px solid #fff;
}

.user-info-details-text {
    flex: 1;
}

.name-badge-row {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 10px;
    margin-bottom: 10px;
}

.user-info-details-text-nickname {
    font-size: 24px;
    font-weight: 700;
    color: #303133;
}

.campus-meta-row {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    font-size: 13px;
    color: #606266;
    margin-bottom: 14px;
}

.campus-meta-row span {
    display: inline-flex;
    align-items: center;
    gap: 4px;
}

.user-info-details-text-edit {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
}

.card-upload-box {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.upload-hint {
    font-size: 12px;
    color: #909399;
}

.edit-form {
    padding: 6px;
}

.edit-form-item {
    margin-bottom: 18px;
}

.edit-tip {
    font-size: 14px;
    margin: 8px 2px;
    color: #606266;
}

.edit-actions {
    margin-top: 14px;
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}

.custom-tabs {
    margin-bottom: 16px;
    border-radius: 6px;
}

.tab-icon {
    margin-right: 4px;
    vertical-align: middle;
}

.history-toolbar {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 8px 12px 14px;
    border-bottom: 1px solid #f0f2f5;
}

.order-filter-bar {
    padding: 6px 12px 14px;
    border-bottom: 1px solid #f0f2f5;
}

.history-count {
    font-size: 13px;
    color: #909399;
}

.empty-state {
    padding: 56px 0;
    text-align: center;
    color: #909399;
}

.empty-icon {
    font-size: 56px;
    color: #c0c4cc;
    margin-bottom: 10px;
}

.idle-container-list {
    min-height: 45vh;
}

.idle-container-list-item {
    border-bottom: 1px solid #f0f0f0;
    cursor: pointer;
    transition: background-color 0.25s;
}

.idle-container-list-item:hover {
    background-color: #f8fafc;
}

.idle-container-list-item-detile {
    min-height: 118px;
    display: flex;
    align-items: center;
    padding: 12px;
}

.image-slot {
    width: 100%;
    height: 100%;
    background: #f5f7fa;
    color: #909399;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    font-size: 12px;
}

.idle-container-list-item-text {
    margin-left: 16px;
    flex: 1;
    min-width: 0;
}

.idle-container-list-title {
    font-weight: 600;
    font-size: 16px;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
    color: #303133;
}

.idle-container-list-idle-details {
    font-size: 13px;
    color: #606266;
    padding-top: 6px;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
}

.idle-container-list-idle-time {
    font-size: 12px;
    padding-top: 6px;
    color: #909399;
}

.idle-item-foot {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 8px;
}

.idle-prive {
    font-size: 17px;
    color: #f56c6c;
    font-weight: 600;
    display: flex;
    align-items: center;
}

.item-op-btns {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
}

.address-container {
    padding: 10px 20px;
}

.address-card {
    margin-bottom: 20px;
    border-radius: 10px;
}

.new-address-card {
    margin-bottom: 24px;
}

.new-address-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.address-limit-hint {
    font-size: 12px;
    color: #909399;
}

.address-actions {
    display: flex;
    justify-content: flex-end;
}

.address-list-header {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #303133;
    padding-bottom: 10px;
    border-bottom: 1px solid #f0f0f0;
}

.address-count {
    font-size: 13px;
    color: #909399;
    margin-left: 8px;
    font-weight: normal;
}

.empty-address {
    text-align: center;
    padding: 40px 0;
    color: #909399;
}

.address-item {
    margin-bottom: 16px;
}

.default-address {
    border: 1px solid #67c23a;
}

.address-item-header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 10px;
}

.address-name {
    font-weight: 600;
    color: #303133;
}

.address-phone {
    color: #606266;
}

.address-item-content {
    display: flex;
    align-items: flex-start;
    gap: 6px;
    color: #606266;
    font-size: 14px;
}

.address-item-actions {
    margin-top: 12px;
    display: flex;
    justify-content: flex-end;
    gap: 6px;
}

@media (max-width: 768px) {
    .user-info-details {
        flex-direction: column;
        text-align: center;
    }
    .name-badge-row, .campus-meta-row, .user-info-details-text-edit {
        justify-content: center;
    }
}
</style>
