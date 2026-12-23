<template>
    <div class="main-border">
        <div class="page-header">
            <h2 class="page-title">订单管理</h2>
            <div class="search-container">
                <el-input 
                    placeholder="搜索订单编号..." 
                    v-model="searchValue" 
                    @keyup.enter="searchIdle"
                    prefix-icon="Search"
                    clearable
                    class="search-input">
                    <template #append>
                        <el-button icon="Search" @click="searchIdle">搜索</el-button>
                    </template>
                </el-input>
            </div>
        </div>

        <div class="table-container">
            <el-table
                :data="Order"
                stripe
                style="width: 100%"
                :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }"
                border
                v-loading="tableLoading">
                <el-table-column
                    prop="orderNumber"
                    label="订单号"
                    show-overflow-tooltip
                    width="180">
                </el-table-column>
                <el-table-column
                    prop="idleItem.idleName"
                    label="闲置名称"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column
                    prop="user.nickname"
                    label="买家"
                    min-width="100"
                    width="120">
                </el-table-column>
                <el-table-column
                    prop="orderPrice"
                    label="金额"
                    min-width="100"
                    width="100">
                    <template #default="scope">
                        <span class="price-tag">¥{{ scope.row.orderPrice }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                    prop="createTime"
                    label="创建时间"
                    show-overflow-tooltip
                    min-width="150"
                    width="180">
                </el-table-column>
                <el-table-column
                    label="订单状态"
                    width="100">
                    <template #default="scope">
                        <el-tag :type="getOrderStatusType(scope.row.orderStatus)">
                            {{ orderStatus[scope.row.orderStatus] }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column
                    label="支付状态"
                    width="100">
                    <template #default="scope">
                        <el-tag :type="scope.row.paymentStatus ? 'success' : 'warning'">
                            {{ paymentStatus[scope.row.paymentStatus] }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column
                    prop="paymentWay"
                    label="支付方式"
                    width="100">
                    <template #default="scope">
                        <span class="payment-way">{{ scope.row.paymentWay }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                    prop="paymentTime"
                    label="支付时间"
                    width="180"
                    show-overflow-tooltip>
                </el-table-column>
                <el-table-column label="操作" width="200" align="center">
                    <template #default="scope">
                        <el-button
                            size="small"
                            type="primary"
                            icon="View"
                            @click="viewOrderDetail(scope.row)"
                            round>
                            查看详情
                        </el-button>
                        <el-button
                            size="small"
                            type="danger"
                            icon="Delete"
                            @click="confirmDeleteOrder(scope.$index, scope.row)"
                            round>
                            删除
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
        </div>

        <div class="pagination-container">
            <el-pagination
                @current-change="handleCurrentChange"
                v-model:current-page="nowPage"
                :page-size="8"
                background
                layout="total, prev, pager, next, jumper"
                :total="total">
            </el-pagination>
        </div>

        <!-- 订单详情对话框 -->
        <el-dialog
            title="订单详细信息"
            v-model="detailDialogVisible"
            width="70%"
            top="5vh"
            class="order-detail-dialog">
            <div v-if="selectedOrder" class="order-detail-content">
                <!-- 订单状态卡片 -->
                <el-card class="status-card" shadow="hover">
                    <div class="order-status-header">
                        <div class="status-info">
                            <el-tag :type="getOrderStatusType(selectedOrder.orderStatus)" size="large" effect="dark">
                                {{ orderStatus[selectedOrder.orderStatus] }}
                            </el-tag>
                            <div class="order-number">订单编号：{{ selectedOrder.orderNumber }}</div>
                        </div>
                        <div class="order-amount">
                            <div class="amount-label">订单金额</div>
                            <div class="amount-value">¥{{ selectedOrder.orderPrice }}</div>
                        </div>
                    </div>
                </el-card>

                <!-- 商品信息 -->
                <el-card class="product-card" shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <el-icon><ShoppingBag /></el-icon> 商品信息
                        </div>
                    </template>
                    <div class="product-info-container">
                        <el-image
                            v-if="getProductImage()"
                            :src="getProductImage()"
                            fit="cover"
                            class="product-image"
                            :preview-src-list="[getProductImage()]">
                            <template #error>
                                <div class="image-slot">
                                    <el-icon><Picture /></el-icon>
                                </div>
                            </template>
                        </el-image>
                        <div class="product-details">
                            <div class="product-name">{{ selectedOrder.idleItem ? selectedOrder.idleItem.idleName : '未知商品' }}</div>
                            <div class="product-price">¥{{ selectedOrder.orderPrice }}</div>
                            <div class="product-other" v-if="selectedOrder.idleItem">
                                <span v-if="selectedOrder.idleItem.idlePlace">
                                    <el-icon><Location /></el-icon> {{ selectedOrder.idleItem.idlePlace }}
                                </span>
                                <span v-if="selectedOrder.idleItem.idleLabel">
                                    <el-icon><PriceTag /></el-icon> {{ getCategoryName(selectedOrder.idleItem.idleLabel) }}
                                </span>
                            </div>
                        </div>
                    </div>
                </el-card>

                <!-- 收货地址 -->
                <el-card class="address-card" shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <el-icon><Location /></el-icon> 收货地址
                        </div>
                    </template>
                    <div v-if="orderAddress" class="address-content">
                        <div class="address-person">
                            <span class="recipient-name">{{ orderAddress.consigneeName }}</span>
                            <span class="recipient-phone">{{ orderAddress.consigneePhone }}</span>
                        </div>
                        <div class="address-details">{{ orderAddress.detailAddress }}</div>
                    </div>
                    <div v-else class="no-address">
                        <el-icon><MapLocation /></el-icon>
                        <p>暂无收货地址信息</p>
                    </div>
                </el-card>

                <!-- 订单信息 -->
                <el-card class="info-card" shadow="hover">
                    <template #header>
                        <div class="card-header">
                            <el-icon><Document /></el-icon> 订单信息
                        </div>
                    </template>
                    <el-descriptions :column="2" border>
                        <el-descriptions-item label="买家信息">
                            {{ selectedOrder.user ? selectedOrder.user.nickname : '未知' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="卖家信息">
                            {{ selectedOrder.idleItem && selectedOrder.idleItem.user ? selectedOrder.idleItem.user.nickname : '未知' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="支付状态">
                            <el-tag size="small" :type="selectedOrder.paymentStatus === 0 ? 'warning' : 'success'">
                                {{ paymentStatus[selectedOrder.paymentStatus] }}
                            </el-tag>
                        </el-descriptions-item>
                        <el-descriptions-item label="支付方式">
                            {{ selectedOrder.paymentWay || '暂无' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="创建时间">
                            {{ formatDateTime(selectedOrder.createTime) }}
                        </el-descriptions-item>
                        <el-descriptions-item label="交易方式">
                            {{ selectedOrder.tradeType === 2 ? '在线模拟支付' : '校内当面交易' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="约定自提时间">
                            {{ selectedOrder.meetupTime || '暂无' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="支付时间">
                            {{ selectedOrder.paymentTime ? formatDateTime(selectedOrder.paymentTime) : '未支付' }}
                        </el-descriptions-item>
                        <el-descriptions-item label="接单/完成时间">
                            {{ selectedOrder.finishTime ? formatDateTime(selectedOrder.finishTime) : (selectedOrder.acceptTime ? ('接单 ' + formatDateTime(selectedOrder.acceptTime)) : '暂无') }}
                        </el-descriptions-item>
                        <el-descriptions-item v-if="selectedOrder.cancelReason" label="取消/拒绝原因" :span="2">
                            {{ selectedOrder.cancelReason }}
                        </el-descriptions-item>
                    </el-descriptions>
                </el-card>
            </div>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="detailDialogVisible = false" round>关闭</el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
    export default {
        name: "orderList",
        created() {
            this.getOrder();
        },
        methods:{
            getOrderStatusType(status) {
                const statusMap = {
                    0: 'warning',   // 待卖家接单
                    1: 'primary',   // 已接单待面交
                    2: 'info',      // 已交接待收货
                    3: 'success',   // 已完成
                    4: 'info',      // 已取消
                    5: 'danger'     // 卖家已拒绝
                };
                return statusMap[status] || 'info';
            },
            confirmDeleteOrder(index, row) {
                this.$confirm('确定要删除该订单吗？此操作将不可恢复', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    this.deleteOrder(index);
                }).catch(() => {
                    this.$message({
                        type: 'info',
                        message: '已取消删除'
                    });          
                });
            },
            getOrder(){
                this.tableLoading = true;
                this.$api.getOrderList({
                    page: this.nowPage,
                    nums:8
                }).then(res => {
                    this.tableLoading = false;
                    if(res.status_code==1){
                        this.Order = res.data.list;
                        this.total = res.data.count;
                    }else {
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            deleteOrder(index){
                this.tableLoading = true;
                this.$api.deleteOrder({
                    id:this.Order[index].id
                }).then(res=>{
                    this.tableLoading = false;
                    if(res.status_code==1){
                        this.$message.success('订单已成功删除');
                        this.getOrder();
                    }else {
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            handleCurrentChange(val) {
                this.nowPage = val;
                this.getOrder();
            },
            searchIdle(){
                this.tableLoading = true;
                this.$api.queryOrder({
                    page: this.nowPage,
                    nums: 8,
                    searchValue: this.searchValue
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1) {
                        this.Order = res.data.list;
                        this.total = res.data.count;
                    } else{
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            viewOrderDetail(row) {
                this.tableLoading = true;
                this.$api.getOrder({
                    id: row.id
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1 && res.data) {
                        this.selectedOrder = res.data;
                        
                        // 获取订单地址信息
                        this.$api.getOrderAddress({
                            orderId: this.selectedOrder.id
                        }).then(addrRes => {
                            if (addrRes.status_code == 1) {
                                this.orderAddress = addrRes.data;
                            } else {
                                this.orderAddress = null;
                            }
                        }).catch(e => {
                            console.error('获取订单地址失败:', e);
                            this.orderAddress = null;
                        });
                        
                        this.detailDialogVisible = true;
                    } else {
                        this.$message.error('获取订单详情失败');
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.error('获取订单详情错误:', e);
                    this.$message.error('获取订单详情失败');
                });
            },
            getProductImage() {
                if (this.selectedOrder && this.selectedOrder.idleItem && this.selectedOrder.idleItem.pictureList) {
                    try {
                        let imgList = typeof this.selectedOrder.idleItem.pictureList === 'string' 
                            ? JSON.parse(this.selectedOrder.idleItem.pictureList) 
                            : this.selectedOrder.idleItem.pictureList;
                        return Array.isArray(imgList) && imgList.length > 0 ? imgList[0] : '';
                    } catch (e) {
                        return '';
                    }
                }
                return '';
            },
            getCategoryName(label) {
                const categoryMap = {
                    1: '数码科技',
                    2: '教材书籍',
                    3: '生活用品',
                    4: '运动健身',
                    5: '毕业闲置',
                    6: '校园公告'
                };
                return categoryMap[label] || '其他';
            },
            formatDateTime(dateTime) {
                if (!dateTime) return '未知';
                try {
                    if (typeof dateTime === 'string') {
                        return dateTime.length > 10 
                            ? dateTime.substring(0, 10) + ' ' + dateTime.substring(11, 19)
                            : dateTime;
                    }
                    return dateTime;
                } catch (e) {
                    return dateTime;
                }
            }
        },
        data(){
            return {
                mode:1,
                nowPage: 1,
                total: 0,
                paymentStatus:['未支付','已支付'],
                orderStatus:['待卖家接单','已接单待面交','已交接待收货','已完成','已取消','卖家已拒绝'],
                Order: [],
                searchValue: '',
                tableLoading: false,
                detailDialogVisible: false,
                selectedOrder: null,
                orderAddress: null
            }
        },
    }
</script>

<style scoped>
    .main-border {
        background-color: #fff;
        margin: 20px;
        padding: 25px;
        box-shadow: 0 4px 18px rgba(0, 0, 0, 0.08);
        border-radius: 10px;
        height: calc(100% - 40px);
        display: flex;
        flex-direction: column;
    }

    .page-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 25px;
        border-bottom: 1px solid #ebeef5;
        padding-bottom: 15px;
    }

    .page-title {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
        margin: 0;
    }

    .search-container {
        width: 350px;
    }

    .search-input {
        width: 100%;
    }

    .search-input :deep(.el-input__wrapper) {
        border-radius: 20px 0 0 20px;
    }

    .search-input :deep(.el-input-group__append) {
        border-radius: 0 20px 20px 0;
        background-color: #137963;
        border-color: #137963;
        color: white;
    }

    .search-input :deep(.el-input-group__append .el-button) {
        color: white;
        border: none;
    }

    .table-container {
        margin-bottom: 20px;
        flex: 1;
    }

    .el-table {
        border-radius: 6px;
        overflow: hidden;
    }

    .price-tag {
        color: #ff6b6b;
        font-weight: bold;
    }

    .payment-way {
        color: #606266;
        font-weight: 500;
    }

    .pagination-container {
        margin-top: 20px;
        display: flex;
        justify-content: center;
    }

    .el-button--danger {
        background-color: #ff6b6b;
        border-color: #ff6b6b;
    }

    .el-button--danger:hover, .el-button--danger:focus {
        background-color: #ff8c8c;
        border-color: #ff8c8c;
    }

    /* 加载状态样式 */
    .el-loading-mask {
        background-color: rgba(255, 255, 255, 0.8);
    }

    /* 订单详情对话框样式 */
    .order-detail-dialog :deep(.el-dialog__body) {
        padding: 20px;
        max-height: 70vh;
        overflow-y: auto;
    }

    .order-detail-content {
        padding: 10px;
    }

    .status-card {
        margin-bottom: 20px;
        border: 2px solid #137963;
    }

    .order-status-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 0;
    }

    .status-info {
        display: flex;
        flex-direction: column;
        gap: 10px;
    }

    .order-number {
        font-size: 14px;
        color: #606266;
    }

    .order-amount {
        text-align: right;
    }

    .amount-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 5px;
    }

    .amount-value {
        font-size: 28px;
        color: #ff6b6b;
        font-weight: bold;
    }

    .card-header {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
    }

    .card-header i {
        margin-right: 8px;
        color: #137963;
        font-size: 18px;
    }

    .product-info-container {
        display: flex;
        gap: 20px;
        padding: 10px 0;
    }

    .product-image {
        width: 120px;
        height: 120px;
        border-radius: 8px;
        flex-shrink: 0;
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .product-details {
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: space-around;
    }

    .product-name {
        font-size: 18px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 10px;
    }

    .product-price {
        font-size: 24px;
        color: #ff6b6b;
        font-weight: bold;
        margin-bottom: 10px;
    }

    .product-other {
        display: flex;
        gap: 15px;
        color: #909399;
        font-size: 14px;
    }

    .product-other span {
        display: flex;
        align-items: center;
        gap: 5px;
    }

    .product-other i {
        font-size: 16px;
    }

    .address-content {
        padding: 15px;
        background-color: #f5f7fa;
        border-radius: 6px;
        border-left: 4px solid #137963;
    }

    .address-person {
        margin-bottom: 10px;
    }

    .recipient-name {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-right: 15px;
    }

    .recipient-phone {
        font-size: 15px;
        color: #606266;
    }

    .address-details {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
    }

    .no-address {
        text-align: center;
        padding: 30px 20px;
        color: #909399;
    }

    .no-address i {
        font-size: 48px;
        color: #c0c4cc;
        margin-bottom: 10px;
    }

    .no-address p {
        margin: 10px 0 0 0;
        font-size: 14px;
    }

    .info-card {
        margin-top: 20px;
    }

    .dialog-footer {
        display: flex;
        justify-content: center;
        padding-top: 15px;
    }

    /* 响应式调整 */
    @media screen and (max-width: 768px) {
        .page-header {
            flex-direction: column;
            align-items: flex-start;
        }

        .search-container {
            width: 100%;
            margin-top: 15px;
        }

        .main-border {
            padding: 15px;
            margin: 10px;
        }

        .order-detail-dialog :deep(.el-dialog) {
            width: 95% !important;
        }

        .order-status-header {
            flex-direction: column;
            gap: 15px;
        }

        .order-amount {
            text-align: left;
        }

        .product-info-container {
            flex-direction: column;
        }

        .product-image {
            width: 100%;
            height: 200px;
        }
    }
</style>
