<template>
	<div class="main-border">
		<div class="page-header">
			<h2 class="page-title">闲置商品管理</h2>
			<div class="search-container">
				<el-input 
					placeholder="搜索闲置名称..." 
					v-model="findValue" 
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

		<el-tabs v-model="activeTab" @tab-change="handleTabClick" type="card" class="custom-tabs">
			<el-tab-pane label="上线的闲置" name="1">
				<div class="table-container">
					<el-table
						:data="onlineGoods"
						stripe
						style="width: 100%"
						:header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }"
						border
						v-loading="tableLoading">
						<el-table-column prop="releaseTime" label="发布日期" width="180"></el-table-column>
						<el-table-column prop="idleName" label="闲置名称" show-overflow-tooltip></el-table-column>
						<el-table-column prop="user.nickname" label="发布用户" min-width="100" width="120"></el-table-column>
						<el-table-column prop="idlePrice" label="价格" min-width="100" width="100">
							<template #default="scope">
								<span class="price-tag">¥{{ scope.row.idlePrice }}</span>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="200" align="center">
							<template #default="scope">
								<el-button
									size="small"
									type="primary"
									icon="View"
									@click="viewGoodsDetail(scope.row)"
									round>
									查看详情
								</el-button>
								<el-button
									size="small"
									type="danger"
									icon="Delete"
									@click="confirmOfflineGoods(scope.$index, scope.row)"
									round>
									违规下架
								</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>
			</el-tab-pane>
			
			<el-tab-pane label="下架的闲置" name="2">
				<div class="table-container">
					<el-table
						:data="OfflineGoods"
						stripe
						style="width: 100%"
						:header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }"
						border
						v-loading="tableLoading">
						<el-table-column prop="releaseTime" label="发布日期" width="180"></el-table-column>
						<el-table-column prop="idleName" label="闲置名称" show-overflow-tooltip></el-table-column>
						<el-table-column prop="user.nickname" label="发布用户" min-width="100" width="120"></el-table-column>
						<el-table-column prop="idlePrice" label="价格" min-width="100" width="100">
							<template #default="scope">
								<span class="price-tag">¥{{ scope.row.idlePrice }}</span>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="200" align="center">
							<template #default="scope">
								<el-button
									size="small"
									type="primary"
									icon="View"
									@click="viewGoodsDetail(scope.row)"
									round>
									查看详情
								</el-button>
								<el-button
									size="small"
									type="danger"
									icon="Delete"
									@click="confirmDeleteGoods(scope.$index, scope.row)"
									round>
									永久删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>
			</el-tab-pane>

			<el-tab-pane label="交易锁定中" name="4">
				<div class="table-container">
					<el-table :data="lockedGoods" stripe style="width: 100%" :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }" border v-loading="tableLoading">
						<el-table-column prop="releaseTime" label="发布日期" width="180"></el-table-column>
						<el-table-column prop="idleName" label="闲置名称" show-overflow-tooltip></el-table-column>
						<el-table-column prop="user.nickname" label="发布用户" width="120"></el-table-column>
						<el-table-column prop="idlePrice" label="价格" width="100">
							<template #default="scope"><span class="price-tag">¥{{ scope.row.idlePrice }}</span></template>
						</el-table-column>
						<el-table-column label="状态" width="110">
							<template #default><el-tag type="warning" size="small">交易锁定</el-tag></template>
						</el-table-column>
						<el-table-column label="操作" width="130" align="center">
							<template #default="scope">
								<el-button size="small" type="primary" icon="View" @click="viewGoodsDetail(scope.row)" round>查看详情</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>
			</el-tab-pane>

			<el-tab-pane label="已售出闲置" name="5">
				<div class="table-container">
					<el-table :data="soldGoods" stripe style="width: 100%" :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }" border v-loading="tableLoading">
						<el-table-column prop="releaseTime" label="发布日期" width="180"></el-table-column>
						<el-table-column prop="idleName" label="闲置名称" show-overflow-tooltip></el-table-column>
						<el-table-column prop="user.nickname" label="发布用户" width="120"></el-table-column>
						<el-table-column prop="idlePrice" label="价格" width="100">
							<template #default="scope"><span class="price-tag">¥{{ scope.row.idlePrice }}</span></template>
						</el-table-column>
						<el-table-column label="状态" width="110">
							<template #default><el-tag type="danger" size="small">已售出</el-tag></template>
						</el-table-column>
						<el-table-column label="操作" width="130" align="center">
							<template #default="scope">
								<el-button size="small" type="primary" icon="View" @click="viewGoodsDetail(scope.row)" round>查看详情</el-button>
							</template>
						</el-table-column>
					</el-table>
				</div>
			</el-tab-pane>
		</el-tabs>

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

		<!-- 商品详情对话框 -->
		<el-dialog
			title="商品详细信息"
			v-model="detailDialogVisible"
			width="70%"
			top="5vh"
			class="goods-detail-dialog">
			<div v-if="selectedGoods" class="goods-detail-content">
				<!-- 基本信息 -->
				<el-descriptions :column="2" border class="goods-descriptions">
					<el-descriptions-item label="商品名称">
						<span class="goods-name">{{ selectedGoods.idleName }}</span>
					</el-descriptions-item>
					<el-descriptions-item label="商品价格">
						<span class="goods-price">¥{{ selectedGoods.idlePrice }}</span>
					</el-descriptions-item>
					<el-descriptions-item label="商品分类">
						<el-tag :type="getTagType(selectedGoods.idleLabel)" size="small">
							{{ getCategoryName(selectedGoods.idleLabel) }}
						</el-tag>
					</el-descriptions-item>
					<el-descriptions-item label="发布地点">
						{{ selectedGoods.idlePlace || '未填写' }}
					</el-descriptions-item>
					<el-descriptions-item label="发布用户">
						{{ selectedGoods.user.nickname }}
					</el-descriptions-item>
					<el-descriptions-item label="发布时间">
						{{ selectedGoods.releaseTime }}
					</el-descriptions-item>
					<el-descriptions-item label="商品状态">
						<el-tag :type="getIdleStatusTag(selectedGoods.idleStatus).type" size="small">
							{{ getIdleStatusTag(selectedGoods.idleStatus).text }}
						</el-tag>
					</el-descriptions-item>
					<el-descriptions-item label="浏览次数">
						{{ selectedGoods.viewCount || 0 }}
					</el-descriptions-item>
				</el-descriptions>

				<!-- 商品描述 -->
				<div class="goods-description-section">
					<h4><el-icon><Document /></el-icon> 商品描述</h4>
					<div class="description-content" v-html="selectedGoods.idleDetails"></div>
				</div>

				<!-- 商品图片 -->
				<div v-if="selectedGoods.pictureList && selectedGoods.pictureList.length > 0" class="goods-images-section">
					<h4><el-icon><Picture /></el-icon> 商品图片（{{ selectedGoods.pictureList.length }}张）</h4>
					<div class="images-grid">
						<el-image
							v-for="(img, index) in selectedGoods.pictureList"
							:key="index"
							:src="img"
							:preview-src-list="selectedGoods.pictureList"
							fit="cover"
							class="goods-image-item"
							lazy>
							<template #error>
								<div class="image-error">
									<el-icon><Picture /></el-icon>
									<span>加载失败</span>
								</div>
							</template>
						</el-image>
					</div>
				</div>
				<div v-else class="no-images-section">
					<el-icon><Picture /></el-icon>
					<p>暂无商品图片</p>
				</div>

				<!-- 用户信息 -->
				<div v-if="selectedGoods.user" class="user-info-section">
					<h4><el-icon><User /></el-icon> 发布者信息</h4>
					<el-descriptions :column="2" border>
						<el-descriptions-item label="用户昵称">
							{{ selectedGoods.user.nickname }}
						</el-descriptions-item>
						<el-descriptions-item label="加入时间">
							{{ selectedGoods.user.signInTime ? selectedGoods.user.signInTime.substring(0, 10) : '未知' }}
						</el-descriptions-item>
					</el-descriptions>
				</div>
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
        name: "IdleGoods",
        data() {
            return {
                activeTab: "1",
                mode: 1,
                nowPage: 1,
                total: 0,
                onlineGoods: [],
                OfflineGoods: [],
                lockedGoods: [],
                soldGoods: [],
                findValue: '',
                status: 1,
                tableLoading: false,
                detailDialogVisible: false,
                selectedGoods: null
            }
        },
        created() {
            this.getOnlineGoods();
        },
        methods: {
            handleTabClick(tabName) {
                this.mode = parseInt(tabName);
                this.status = parseInt(tabName);
                this.nowPage = 1;
                this.loadGoodsByStatus(this.status);
            },
            loadGoodsByStatus(status) {
                this.tableLoading = true;
                this.$api.getGoods({
                    status,
                    page: this.nowPage,
                    nums: 8
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1 && res.data) {
                        const list = res.data.list || [];
                        this.total = res.data.count || 0;
                        if (status === 1) this.onlineGoods = list;
                        else if (status === 2) this.OfflineGoods = list;
                        else if (status === 4) this.lockedGoods = list;
                        else if (status === 5) this.soldGoods = list;
                    } else {
                        this.$message.error(res.msg);
                    }
                }).catch(() => {
                    this.tableLoading = false;
                });
            },
            getIdleStatusTag(s) {
                const map = {
                    1: { text: '在售中', type: 'success' },
                    2: { text: '已下架', type: 'info' },
                    3: { text: '草稿箱', type: 'warning' },
                    4: { text: '交易锁定', type: 'warning' },
                    5: { text: '已售出', type: 'danger' }
                };
                return map[s] || { text: '已删除', type: 'info' };
            },
            searchIdle(){
                this.tableLoading = true;
                this.$api.queryIdle({
                    findValue: this.findValue,
                    page: this.nowPage,
                    nums: 8,
                    status: this.status
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1 && res.data && Array.isArray(res.data.list)) {
                        const list = res.data.list;
                        this.total = res.data.count || 0;
                        if (this.status === 1) this.onlineGoods = list;
                        else if (this.status === 2) this.OfflineGoods = list;
                        else if (this.status === 4) this.lockedGoods = list;
                        else if (this.status === 5) this.soldGoods = list;
                    } else{
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            handleCurrentChange(val) {
                this.nowPage = val;
                this.loadGoodsByStatus(this.status);
            },
            handleSelect(val) {
                if (this.mode !== val) {
                    this.mode = val;
                    if (val == 1) {
                        this.nowPage = 1;
                        this.getOnlineGoods();
                    }
                    if (val == 2) {
                        this.nowPage = 1;
                        this.getOfflineGoods();
                    }
                }
            },
            confirmOfflineGoods(index, row) {
                this.$confirm('确定要将该闲置商品下架吗？', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    this.makeOfflineGoods(index);
                }).catch(() => {
                    this.$message({
                        type: 'info',
                        message: '已取消下架'
                    });          
                });
            },
            confirmDeleteGoods(index, row) {
                this.$confirm('此操作将永久删除该商品, 是否继续?', '提示', {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                    type: 'warning'
                }).then(() => {
                    this.deleteGoods(index);
                }).catch(() => {
                    this.$message({
                        type: 'info',
                        message: '已取消删除'
                    });          
                });
            },
            makeOfflineGoods(i) {
                this.tableLoading = true;
                this.$api.updateGoods({
                    id: this.onlineGoods[i].id,
                    status: 2
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1) {
                        this.$message.success('商品已成功下架');
                        this.getOnlineGoods();
                    } else {
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            deleteGoods(i) {
                this.tableLoading = true;
                this.$api.updateGoods({
                    id: this.OfflineGoods[i].id,
                    status: 0
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1) {
                        this.$message.success('商品已永久删除');
                        this.getOfflineGoods();
                    } else {
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            getOnlineGoods() {
                this.tableLoading = true;
                this.$api.getGoods({
                    status: 1,
                    page: this.nowPage,
                    nums: 8
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1) {
                        this.onlineGoods = res.data.list;
                        this.total = res.data.count;
                    } else {
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            getOfflineGoods() {
                this.tableLoading = true;
                this.$api.getGoods({
                    status: 2,
                    page: this.nowPage,
                    nums: 8
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1) {
                        this.OfflineGoods = res.data.list;
                        this.total = res.data.count;
                    } else {
                        this.$message.error(res.msg)
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.log(e)
                })
            },
            viewGoodsDetail(row) {
                this.tableLoading = true;
                this.$api.getIdleItem({
                    id: row.id
                }).then(res => {
                    this.tableLoading = false;
                    if (res.status_code == 1 && res.data) {
                        this.selectedGoods = res.data;
                        
                        // 处理图片列表：将JSON字符串转换为数组
                        if (this.selectedGoods.pictureList) {
                            if (typeof this.selectedGoods.pictureList === 'string') {
                                try {
                                    // 解析JSON字符串为数组
                                    const parsed = JSON.parse(this.selectedGoods.pictureList);
                                    this.selectedGoods.pictureList = Array.isArray(parsed) ? parsed : [parsed];
                                } catch (e) {
                                    console.error('图片数据解析失败:', e);
                                    // 如果解析失败，尝试其他方式
                                    if (this.selectedGoods.pictureList.includes(',')) {
                                        this.selectedGoods.pictureList = this.selectedGoods.pictureList.split(',').map(url => url.trim());
                                    } else if (this.selectedGoods.pictureList.trim() !== '') {
                                        this.selectedGoods.pictureList = [this.selectedGoods.pictureList.trim()];
                                    } else {
                                        this.selectedGoods.pictureList = [];
                                    }
                                }
                            } else if (Array.isArray(this.selectedGoods.pictureList)) {
                                // 已经是数组，无需处理
                                this.selectedGoods.pictureList = this.selectedGoods.pictureList;
                            } else {
                                this.selectedGoods.pictureList = [];
                            }
                        } else {
                            this.selectedGoods.pictureList = [];
                        }
                        
                        console.log('商品详情:', this.selectedGoods);
                        console.log('图片列表:', this.selectedGoods.pictureList);
                        
                        this.detailDialogVisible = true;
                    } else {
                        this.$message.error('获取商品详情失败');
                    }
                }).catch(e => {
                    this.tableLoading = false;
                    console.error('获取商品详情错误:', e);
                    this.$message.error('获取商品详情失败');
                });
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
            getTagType(label) {
                const typeMap = {
                    1: 'primary',
                    2: 'success',
                    3: 'warning',
                    4: 'danger',
                    5: 'info',
                    6: 'info'
                };
                return typeMap[label] || 'info';
            }
        }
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

	.custom-tabs :deep(.el-tabs__header) {
		margin-bottom: 20px;
	}

	.custom-tabs :deep(.el-tabs__item) {
		font-size: 15px;
		padding: 0 25px;
		height: 40px;
		line-height: 40px;
	}

	.custom-tabs :deep(.el-tabs__item.is-active) {
		color: #137963;
		font-weight: bold;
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

	/* 商品详情对话框样式 */
	.goods-detail-dialog :deep(.el-dialog__body) {
		padding: 20px;
		max-height: 70vh;
		overflow-y: auto;
	}

	.goods-detail-content {
		padding: 10px;
	}

	.goods-descriptions {
		margin-bottom: 25px;
	}

	.goods-name {
		font-weight: bold;
		font-size: 16px;
		color: #303133;
	}

	.goods-price {
		color: #ff6b6b;
		font-weight: bold;
		font-size: 18px;
	}

	.goods-description-section,
	.goods-images-section,
	.user-info-section {
		margin-top: 25px;
		padding: 20px;
		background-color: #f9f9f9;
		border-radius: 8px;
		border: 1px solid #eaeaea;
	}

	.goods-description-section h4,
	.goods-images-section h4,
	.user-info-section h4 {
		margin: 0 0 15px 0;
		font-size: 16px;
		color: #303133;
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.goods-description-section h4 i,
	.goods-images-section h4 i,
	.user-info-section h4 i {
		font-size: 18px;
		color: #137963;
	}

	.description-content {
		line-height: 1.8;
		color: #606266;
		font-size: 14px;
		padding: 10px;
		background-color: #fff;
		border-radius: 6px;
		min-height: 80px;
	}

	.images-grid {
		display: grid;
		grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
		gap: 15px;
	}

	.goods-image-item {
		width: 100%;
		height: 150px;
		border-radius: 8px;
		cursor: pointer;
		transition: all 0.3s ease;
		box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
	}

	.goods-image-item:hover {
		transform: translateY(-3px);
		box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
	}

	.image-error {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		height: 100%;
		background-color: #f5f7fa;
		color: #909399;
		font-size: 12px;
	}

	.image-error i {
		font-size: 24px;
		margin-bottom: 5px;
	}

	.no-images-section {
		text-align: center;
		padding: 40px 20px;
		background-color: #f9f9f9;
		border-radius: 8px;
		color: #909399;
	}

	.no-images-section i {
		font-size: 48px;
		color: #c0c4cc;
		margin-bottom: 10px;
	}

	.no-images-section p {
		margin: 0;
		font-size: 14px;
	}

	.dialog-footer {
		display: flex;
		justify-content: center;
		padding-top: 15px;
	}

	/* 加载状态样式 */
	.el-loading-mask {
		background-color: rgba(255, 255, 255, 0.8);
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

		.goods-detail-dialog :deep(.el-dialog) {
			width: 95% !important;
		}

		.images-grid {
			grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
			gap: 10px;
		}

		.goods-image-item {
			height: 100px;
		}
	}
</style>
