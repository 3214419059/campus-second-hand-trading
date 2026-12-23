<template>
  <div class="main-border">
    <div class="page-header">
      <h2 class="page-title">校园实名认证审核</h2>
      <el-button type="primary" plain icon="Refresh" size="small" @click="fetchList">刷新列表</el-button>
    </div>

    <el-tabs v-model="activeStatus" type="card" @tab-change="handleTabChange" class="custom-tabs">
      <el-tab-pane label="待审核" name="1" />
      <el-tab-pane label="已通过" name="2" />
      <el-tab-pane label="已驳回" name="3" />
      <el-tab-pane label="全部申请" name="all" />
    </el-tabs>

    <div class="table-container">
      <el-table
        :data="list"
        stripe
        border
        v-loading="loading"
        :header-cell-style="{ background: '#f5f7fa', color: '#303133', fontWeight: 'bold' }"
        style="width: 100%">
        <el-table-column label="用户" width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="34" :src="row.avatar" />
              <div class="user-cell-text">
                <div class="u-nick">{{ row.nickname }}</div>
                <div class="u-phone">{{ row.accountNumber }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="100" />
        <el-table-column prop="studentNo" label="学号 / 工号" width="130" />
        <el-table-column prop="college" label="所属院系" width="130" show-overflow-tooltip />
        <el-table-column prop="campusEmail" label="校园邮箱" min-width="170" show-overflow-tooltip />
        <el-table-column label="校园卡照片" width="120" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.campusCardUrl"
              :src="row.campusCardUrl"
              :preview-src-list="[row.campusCardUrl]"
              preview-teleported
              fit="cover"
              style="width: 78px; height: 48px; border-radius: 4px; cursor: pointer;" />
            <span v-else class="muted-text">存量已认证</span>
          </template>
        </el-table-column>
        <el-table-column label="认证状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getAuthMeta(row.authStatus).type" size="small">
              {{ getAuthMeta(row.authStatus).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authRemark" label="审核备注" min-width="140" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.authRemark || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <template v-if="row.authStatus === 1 || row.authStatus === 3">
              <el-button type="success" size="small" round @click="quickApprove(row)">通过</el-button>
              <el-button type="danger" size="small" plain round @click="openRejectDialog(row)">驳回</el-button>
            </template>
            <el-tag v-else type="success" effect="plain" size="small">已通过</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-container">
      <el-pagination
        background
        v-model:current-page="page"
        :page-size="8"
        layout="total, prev, pager, next, jumper"
        :total="total"
        @current-change="fetchList" />
    </div>

    <!-- 驳回原因弹窗 -->
    <el-dialog title="驳回校园实名认证" v-model="rejectVisible" width="440px" center>
      <el-form label-position="top">
        <el-form-item label="驳回原因（将展示给学生修改重提）" required>
          <el-input
            v-model="rejectRemark"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="例如：校园卡照片模糊看不清学号，请重新上传清晰原图" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="submitting" @click="confirmReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getAuthStatusMeta } from '../../utils/campus';

export default {
  name: 'CampusVerifyManage',
  data() {
    return {
      activeStatus: '1',
      loading: false,
      submitting: false,
      list: [],
      page: 1,
      total: 0,
      rejectVisible: false,
      rejectRemark: '',
      currentRow: null
    };
  },
  created() {
    this.fetchList();
  },
  methods: {
    getAuthMeta(status) {
      return getAuthStatusMeta(status);
    },
    handleTabChange() {
      this.page = 1;
      this.fetchList();
    },
    fetchList() {
      this.loading = true;
      const params = { page: this.page, nums: 8 };
      if (this.activeStatus !== 'all') {
        params.authStatus = Number(this.activeStatus);
      }
      this.$api.getVerifyList(params).then(res => {
        this.loading = false;
        if (res.status_code === 1 && res.data) {
          this.list = res.data.list || [];
          this.total = res.data.count || 0;
        } else {
          this.$message.error(res.msg || '获取审核列表失败');
        }
      }).catch(() => {
        this.loading = false;
        this.$message.error('网络异常');
      });
    },
    quickApprove(row) {
      this.$confirm(`确认通过「${row.realName || row.nickname}（学号：${row.studentNo || '-'}）」的校园实名认证？`, '审核通过', {
        confirmButtonText: '确认通过',
        cancelButtonText: '取消',
        type: 'success'
      }).then(() => {
        this.$api.auditVerify({
          userId: row.id,
          authStatus: 2,
          authRemark: '核验无误，校园身份审核通过'
        }).then(res => {
          if (res.status_code === 1) {
            this.$message.success('已审核通过');
            this.fetchList();
          } else {
            this.$message.error(res.msg || '审核失败');
          }
        });
      }).catch(() => {});
    },
    openRejectDialog(row) {
      this.currentRow = row;
      this.rejectRemark = '';
      this.rejectVisible = true;
    },
    confirmReject() {
      if (!this.rejectRemark.trim()) {
        this.$message.warning('请填写驳回原因');
        return;
      }
      this.submitting = true;
      this.$api.auditVerify({
        userId: this.currentRow.id,
        authStatus: 3,
        authRemark: this.rejectRemark.trim()
      }).then(res => {
        this.submitting = false;
        if (res.status_code === 1) {
          this.rejectVisible = false;
          this.$message.success('已驳回该实名认证申请');
          this.fetchList();
        } else {
          this.$message.error(res.msg || '操作失败');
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-cell-text {
  min-width: 0;
}

.u-nick {
  font-weight: 600;
  font-size: 13px;
  color: #303133;
}

.u-phone {
  font-size: 11px;
  color: #909399;
}

.muted-text {
  font-size: 12px;
  color: #909399;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
