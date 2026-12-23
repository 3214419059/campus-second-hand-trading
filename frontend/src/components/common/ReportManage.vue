<template>
  <div class="main-border">
    <div class="page-header">
      <h2 class="page-title">违规举报审核管理</h2>
      <el-button type="primary" plain icon="Refresh" size="small" @click="fetchList">刷新列表</el-button>
    </div>

    <el-tabs v-model="activeStatus" type="card" @tab-change="handleTabChange">
      <el-tab-pane label="待处理举报" name="0" />
      <el-tab-pane label="已成立并下架" name="1" />
      <el-tab-pane label="已驳回举报" name="2" />
      <el-tab-pane label="全部举报" name="all" />
    </el-tabs>

    <el-table
      :data="list"
      stripe
      border
      v-loading="loading"
      :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }"
      style="width: 100%">
      <el-table-column prop="createTime" label="举报时间" width="165" />
      <el-table-column label="反馈场景" width="115" align="center">
        <template #default="{ row }">
          <el-tag :type="row.reportScene === 'ORDER_DISPUTE' ? 'danger' : 'warning'" effect="dark" size="small">
            {{ row.reportScene === 'ORDER_DISPUTE' ? '交易纠纷' : '违规商品' }}
          </el-tag>
          <div v-if="row.order" style="font-size: 11px; color: #909399; margin-top: 3px;">
            单号 {{ row.order.orderNumber }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="被举报商品" min-width="190">
        <template #default="{ row }">
          <div class="idle-cell" v-if="row.idleItem">
            <el-image
              v-if="firstImg(row.idleItem.pictureList)"
              :src="firstImg(row.idleItem.pictureList)"
              fit="cover"
              style="width: 48px; height: 48px; border-radius: 4px; flex-shrink: 0;" />
            <div>
              <div class="idle-name">{{ row.idleItem.idleName }}</div>
              <el-tag size="small" :type="row.idleItem.idleStatus === 1 ? 'success' : (row.idleItem.idleStatus === 5 ? 'danger' : 'info')">
                {{ row.idleItem.idleStatus === 1 ? '在售中' : (row.idleItem.idleStatus === 4 ? '交易锁定' : (row.idleItem.idleStatus === 5 ? '已售出' : '已下架')) }}
              </el-tag>
            </div>
          </div>
          <span v-else>商品 #{{ row.idleId }}</span>
        </template>
      </el-table-column>
      <el-table-column label="被举报卖家" width="130">
        <template #default="{ row }">
          <div v-if="row.targetUser">
            <div>{{ row.targetUser.nickname }}</div>
            <el-tag size="small" type="warning" effect="plain">信用 {{ row.targetUser.creditScore ?? 100 }}分</el-tag>
          </div>
          <span v-else>用户 #{{ row.targetUserId }}</span>
        </template>
      </el-table-column>
      <el-table-column label="举报人" width="105">
        <template #default="{ row }">
          {{ (row.reporter && row.reporter.nickname) || `用户 #${row.reporterId}` }}
        </template>
      </el-table-column>
      <el-table-column prop="reasonType" label="举报类型" width="135">
        <template #default="{ row }">
          <el-tag type="danger" effect="plain" size="small">{{ row.reasonType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reasonDetail" label="详细说明" min-width="180" show-overflow-tooltip />
      <el-table-column label="举证截图" width="100" align="center">
        <template #default="{ row }">
          <el-image
            v-if="parseEvidence(row.evidenceUrls).length > 0"
            :src="parseEvidence(row.evidenceUrls)[0]"
            :preview-src-list="parseEvidence(row.evidenceUrls)"
            preview-teleported
            fit="cover"
            style="width: 54px; height: 42px; border-radius: 4px; cursor: pointer;" />
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column label="处理状态" width="120" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">
            {{ statusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handleRemark" label="处理说明" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.handleRemark || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 0"
            type="primary"
            size="small"
            round
            @click="openHandleDialog(row)">
            立即处理
          </el-button>
          <span v-else class="muted">已完结</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        background
        v-model:current-page="page"
        :page-size="8"
        layout="total, prev, pager, next, jumper"
        :total="total"
        @current-change="fetchList" />
    </div>

    <!-- 举报处理弹窗 -->
    <el-dialog title="处理用户违规举报" v-model="handleVisible" width="500px" center>
      <el-form :model="handleForm" label-width="100px" v-if="currentReport">
        <el-form-item label="被举报商品">
          <b>{{ (currentReport.idleItem && currentReport.idleItem.idleName) || `#${currentReport.idleId}` }}</b>
        </el-form-item>
        <el-form-item label="举报详情">
          <div class="report-detail-box">
            <el-tag type="danger" size="small">{{ currentReport.reasonType }}</el-tag>
            <p style="margin: 6px 0 0;">{{ currentReport.reasonDetail }}</p>
          </div>
        </el-form-item>
        <el-form-item label="裁决结果" required>
          <el-radio-group v-model="handleForm.status">
            <el-radio :value="1">举报成立（违规下架商品 + 扣卖家信用分）</el-radio>
            <el-radio :value="2">驳回举报（证据不足 / 未违规）</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="扣除信用分" v-if="handleForm.status === 1">
          <el-input-number v-model="handleForm.deductCredit" :min="1" :max="50" />
          <span style="margin-left: 8px; font-size: 12px; color: #909399;">默认扣除 10 分</span>
        </el-form-item>
        <el-form-item label="处理说明" required>
          <el-input
            v-model="handleForm.handleRemark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="请输入处理结论说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { safeParsePictureList } from '../../utils/campus';

export default {
  name: 'ReportManage',
  data() {
    return {
      activeStatus: '0',
      loading: false,
      submitting: false,
      list: [],
      page: 1,
      total: 0,
      handleVisible: false,
      currentReport: null,
      handleForm: {
        status: 1,
        deductCredit: 10,
        handleRemark: ''
      }
    };
  },
  created() {
    this.fetchList();
  },
  methods: {
    firstImg(picStr) {
      const arr = safeParsePictureList(picStr);
      return arr[0] || '';
    },
    parseEvidence(str) {
      return safeParsePictureList(str);
    },
    statusLabel(s) {
      if (s === 0) return '待处理';
      if (s === 1) return '成立已下架';
      return '已驳回';
    },
    statusType(s) {
      if (s === 0) return 'warning';
      if (s === 1) return 'danger';
      return 'info';
    },
    handleTabChange() {
      this.page = 1;
      this.fetchList();
    },
    fetchList() {
      this.loading = true;
      const params = { page: this.page, nums: 8 };
      if (this.activeStatus !== 'all') {
        params.status = Number(this.activeStatus);
      }
      this.$api.getReportList(params).then(res => {
        this.loading = false;
        if (res.status_code === 1 && res.data) {
          this.list = res.data.list || [];
          this.total = res.data.count || 0;
        } else {
          this.$message.error(res.msg || '获取举报列表失败');
        }
      }).catch(() => {
        this.loading = false;
        this.$message.error('网络异常');
      });
    },
    openHandleDialog(row) {
      this.currentReport = row;
      this.handleForm = {
        status: 1,
        deductCredit: 10,
        handleRemark: '经核实违规属实，已下架商品并扣除卖家信用分'
      };
      this.handleVisible = true;
    },
    submitHandle() {
      if (!this.handleForm.handleRemark.trim()) {
        this.$message.warning('请填写处理说明');
        return;
      }
      this.submitting = true;
      this.$api.handleReport({
        id: this.currentReport.id,
        status: this.handleForm.status,
        deductCredit: this.handleForm.status === 1 ? this.handleForm.deductCredit : 0,
        handleRemark: this.handleForm.handleRemark.trim()
      }).then(res => {
        this.submitting = false;
        if (res.status_code === 1) {
          this.handleVisible = false;
          this.$message.success('举报处理完成');
          this.fetchList();
        } else {
          this.$message.error(res.msg || '处理失败');
        }
      }).catch(() => {
        this.submitting = false;
      });
    }
  }
};
</script>

<style scoped>
.main-border {
  background-color: #fff;
  margin: 20px;
  padding: 24px;
  box-shadow: 0 4px 18px rgba(0, 0, 0, 0.08);
  border-radius: 10px;
  min-height: calc(100% - 40px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  padding-bottom: 14px;
  border-bottom: 1px solid #ebeef5;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.idle-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.idle-name {
  font-weight: 600;
  font-size: 13px;
  color: #303133;
  margin-bottom: 4px;
}

.muted {
  color: #909399;
  font-size: 12px;
}

.report-detail-box {
  background: #fdf6ec;
  padding: 10px 12px;
  border-radius: 6px;
  width: 100%;
  font-size: 13px;
  color: #606266;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
