import request from '../utils/request';

const api = {

    // ==================== 用户与校园身份（UserController） ====================
    sendVerifyCode(data) {
        return request({
            url: '/user/send-code',
            method: 'post',
            data: data
        });
    },
    userLogin(data) {
        return request({
            url: '/user/login',
            method: 'post',
            data: data
        });
    },
    logout() {
        return request({
            url: '/user/logout',
            method: 'post'
        });
    },
    signIn(data) {
        return request({
            url: '/user/sign-in',
            method: 'post',
            data: data
        });
    },
    getUserInfo(query) {
        return request({
            url: '/user/info',
            method: 'get',
            params: query
        });
    },
    getUserProfile(query) {
        return request({
            url: '/user/profile',
            method: 'get',
            params: query
        });
    },
    submitCampusVerify(data) {
        return request({
            url: '/user/campus-verify',
            method: 'post',
            data: data
        });
    },
    updateUserPublicInfo(data) {
        return request({
            url: '/user/info',
            method: 'post',
            data: data
        });
    },
    updatePassword(data) {
        return request({
            url: '/user/password',
            method: 'post',
            data: data
        });
    },

    // ==================== 校内地址（AddressController） ====================
    addAddress(data) {
        return request({
            url: '/address/add',
            method: 'post',
            data: data
        });
    },
    getAddress(query) {
        return request({
            url: '/address/info',
            method: 'get',
            params: query
        });
    },
    updateAddress(data) {
        return request({
            url: '/address/update',
            method: 'post',
            data: data
        });
    },
    deleteAddress(data) {
        return request({
            url: '/address/delete',
            method: 'post',
            data: data
        });
    },

    // ==================== 闲置商品与 AI 图像分类（IdleItemController） ====================
    addIdleItem(data) {
        return request({
            url: '/idle/add',
            method: 'post',
            data: data
        });
    },
    batchAddIdleItems(data) {
        return request({
            url: '/idle/batch-add',
            method: 'post',
            data: data
        });
    },
    classifyImage(data) {
        return request({
            url: '/idle/classify-image',
            method: 'post',
            data: data,
            timeout: 30000
        });
    },
    getIdleItem(query) {
        return request({
            url: '/idle/info',
            method: 'get',
            params: query
        });
    },
    getAllIdleItem(query) {
        return request({
            url: '/idle/all',
            method: 'get',
            params: query
        });
    },
    findIdleTiem(query) {
        return request({
            url: '/idle/find',
            method: 'get',
            params: query
        });
    },
    findIdleTiemByLable(query) {
        return request({
            url: '/idle/lable',
            method: 'get',
            params: query
        });
    },
    updateIdleItem(data) {
        return request({
            url: '/idle/update',
            method: 'post',
            data: data
        });
    },

    // ==================== 浏览历史足迹（BrowseHistoryController） ====================
    getBrowseHistory(query) {
        return request({
            url: '/history/my',
            method: 'get',
            params: query
        });
    },
    deleteBrowseHistory(id) {
        return request({
            url: `/history/${id}`,
            method: 'delete'
        });
    },
    clearBrowseHistory() {
        return request({
            url: '/history/clear',
            method: 'delete'
        });
    },

    // ==================== 站内实时 IM 聊天（ChatController） ====================
    sendChatMessage(data) {
        return request({
            url: '/chat/send',
            method: 'post',
            data: data
        });
    },
    respondBargain(data) {
        return request({
            url: '/chat/bargain/respond',
            method: 'post',
            data: data
        });
    },
    getChatSessions() {
        return request({
            url: '/chat/sessions',
            method: 'get'
        });
    },
    getChatMessages(query) {
        return request({
            url: '/chat/messages',
            method: 'get',
            params: query
        });
    },
    getChatUnreadCount() {
        return request({
            url: '/chat/unread-count',
            method: 'get'
        });
    },

    // ==================== 全站消息推送提醒（NotificationController） ====================
    getNotifications(query) {
        return request({
            url: '/notification/list',
            method: 'get',
            params: query
        });
    },
    getUnreadSummary() {
        return request({
            url: '/notification/unread-summary',
            method: 'get'
        });
    },
    markNotificationRead(id) {
        return request({
            url: `/notification/read/${id}`,
            method: 'post'
        });
    },
    markAllNotificationsRead(query) {
        return request({
            url: '/notification/read-all',
            method: 'post',
            params: query
        });
    },

    // ==================== 校内求购发布与广场（WantedItemController） ====================
    createWantedItem(data) {
        return request({
            url: '/wanted/add',
            method: 'post',
            data: data
        });
    },
    listWantedItems(query) {
        return request({
            url: '/wanted/list',
            method: 'get',
            params: query
        });
    },
    getMyWantedItems() {
        return request({
            url: '/wanted/my',
            method: 'get'
        });
    },
    updateWantedItem(data) {
        return request({
            url: '/wanted/update',
            method: 'post',
            data: data
        });
    },
    deleteWantedItem(id) {
        return request({
            url: `/wanted/${id}`,
            method: 'delete'
        });
    },

    // ==================== 订单管理（OrderController） ====================
    addOrder(data) {
        return request({
            url: '/order/add',
            method: 'post',
            data: data
        });
    },
    getOrder(query) {
        return request({
            url: '/order/info',
            method: 'get',
            params: query
        });
    },
    acceptOrder(data) {
        return request({
            url: '/order/accept',
            method: 'post',
            data: data
        });
    },
    rejectOrder(data) {
        return request({
            url: '/order/reject',
            method: 'post',
            data: data
        });
    },
    cancelOrder(data) {
        return request({
            url: '/order/cancel',
            method: 'post',
            data: data
        });
    },
    payOrder(data) {
        return request({
            url: '/order/pay',
            method: 'post',
            data: data
        });
    },
    deliverOrder(data) {
        return request({
            url: '/order/deliver',
            method: 'post',
            data: data
        });
    },
    confirmOrder(data) {
        return request({
            url: '/order/confirm',
            method: 'post',
            data: data
        });
    },
    updateOrderMeetup(data) {
        return request({
            url: '/order/meetup',
            method: 'post',
            data: data
        });
    },
    updateOrder(data) {
        return request({
            url: '/order/update',
            method: 'post',
            data: data
        });
    },
    getMyOrder(query) {
        return request({
            url: '/order/my',
            method: 'get',
            params: query
        });
    },
    getMySoldIdle(query) {
        return request({
            url: '/order/my-sold',
            method: 'get',
            params: query
        });
    },

    // ==================== 订单双向评价（OrderReviewController） ====================
    submitOrderReview(data) {
        return request({
            url: '/review/add',
            method: 'post',
            data: data
        });
    },
    getOrderReviews(query) {
        return request({
            url: '/review/order',
            method: 'get',
            params: query
        });
    },
    getUserReviews(query) {
        return request({
            url: '/review/user',
            method: 'get',
            params: query
        });
    },

    // ==================== 用户违规举报（ReportController） ====================
    submitReport(data) {
        return request({
            url: '/report/add',
            method: 'post',
            data: data
        });
    },
    getMyReports() {
        return request({
            url: '/report/my',
            method: 'get'
        });
    },

    // ==================== 订单自提地址（OrderAddressController） ====================
    addOrderAddress(data) {
        return request({
            url: '/order-address/add',
            method: 'post',
            data: data
        });
    },
    updateOrderAddress(data) {
        return request({
            url: '/order-address/update',
            method: 'post',
            data: data
        });
    },
    getOrderAddress(query) {
        return request({
            url: '/order-address/info',
            method: 'get',
            params: query
        });
    },

    // ==================== 收藏/想要清单（FavoriteController） ====================
    addFavorite(data) {
        return request({
            url: '/favorite/add',
            method: 'post',
            data: data
        });
    },
    getMyFavorite(query) {
        return request({
            url: '/favorite/my',
            method: 'get',
            params: query
        });
    },
    deleteFavorite(query) {
        return request({
            url: '/favorite/delete',
            method: 'get',
            params: query
        });
    },
    checkFavorite(query) {
        return request({
            url: '/favorite/check',
            method: 'get',
            params: query
        });
    },

    // ==================== 商品公开留言（MessageController） ====================
    sendMessage(data) {
        return request({
            url: '/message/send',
            method: 'post',
            data: data
        });
    },
    getMessage(query) {
        return request({
            url: '/message/info',
            method: 'get',
            params: query
        });
    },
    getAllIdleMessage(query) {
        return request({
            url: '/message/idle',
            method: 'get',
            params: query
        });
    },
    getAllMyMessage(query) {
        return request({
            url: '/message/my',
            method: 'get',
            params: query
        });
    },
    deleteMessage(query) {
        return request({
            url: '/message/delete',
            method: 'get',
            params: query
        });
    },

    // ==================== 管理员后台（AdminController） ====================
    getGoods(query) {
        return request({
            url: '/admin/idleList',
            method: 'get',
            params: query
        });
    },
    updateGoods(query) {
        return request({
            url: '/admin/updateIdleStatus',
            method: 'get',
            params: query
        });
    },
    getOrderList(query) {
        return request({
            url: '/admin/orderList',
            method: 'get',
            params: query
        });
    },
    deleteOrder(query) {
        return request({
            url: '/admin/deleteOrder',
            method: 'get',
            params: query
        });
    },
    getUserData(query) {
        return request({
            url: '/admin/userList',
            method: 'get',
            params: query
        });
    },
    getUserManage(query) {
        return request({
            url: '/admin/list',
            method: 'get',
            params: query
        });
    },
    updateUserStatus(query) {
        return request({
            url: '/admin/updateUserStatus',
            method: 'get',
            params: query
        });
    },
    regAdministrator(data) {
        return request({
            url: '/admin/add',
            method: 'post',
            data: data
        });
    },
    adminLogin(data) {
        return request({
            url: '/admin/login',
            method: 'post',
            data: data
        });
    },
    getAdminInfo() {
        return request({
            url: '/admin/info',
            method: 'get'
        });
    },
    loginOut() {
        return request({
            url: '/admin/loginOut',
            method: 'post'
        });
    },
    queryIdle(query) {
        return request({
            url: '/admin/queryIdle',
            method: 'get',
            params: query
        });
    },
    queryOrder(query) {
        return request({
            url: '/admin/queryOrder',
            method: 'get',
            params: query
        });
    },
    queryUser(query) {
        return request({
            url: '/admin/queryUser',
            method: 'get',
            params: query
        });
    },
    getVerifyList(query) {
        return request({
            url: '/admin/verifyList',
            method: 'get',
            params: query
        });
    },
    auditVerify(data) {
        return request({
            url: '/admin/auditVerify',
            method: 'post',
            data: data
        });
    },
    getReportList(query) {
        return request({
            url: '/admin/reportList',
            method: 'get',
            params: query
        });
    },
    handleReport(data) {
        return request({
            url: '/admin/handleReport',
            method: 'post',
            data: data
        });
    },

    // ==================== 支付与数据统计 ====================
    updateAlipay(query) {
        return request({
            url: '/alipay/pay',
            method: 'get',
            params: query
        });
    },
    getTradingData(query) {
        return request({
            url: '/statistics/trading-data',
            method: 'get',
            params: query
        });
    },
    getMonthlyStatistics(query) {
        return request({
            url: '/statistics/monthly-statistics',
            method: 'get',
            params: query
        });
    },
    getCategoryStatistics(query) {
        return request({
            url: '/statistics/category-statistics',
            method: 'get',
            params: query
        });
    },
    getUserStatistics(query) {
        return request({
            url: '/statistics/user-statistics',
            method: 'get',
            params: query
        });
    },

    // ==================== 文件管理（OSS） ====================
    deleteFile(query) {
        return request({
            url: '/file',
            method: 'delete',
            params: query
        });
    },
};

export default api;
