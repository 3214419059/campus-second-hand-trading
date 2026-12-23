<template>
    <div>
        <app-head></app-head>
        <app-body>
            <div class="release-page-container">
                <el-card class="release-card" shadow="hover">
                    <template #header>
                        <div class="release-header">
                            <h2 class="release-title">
                                <el-icon><Upload /></el-icon>
                                {{ isEditMode ? '编辑闲置商品' : '发布校园闲置 / 公告' }}
                            </h2>
                            <p class="release-subtitle">
                                支持 AI 图像识别智能推荐分类、草稿箱暂存与毕业生一键批量发布
                            </p>
                            <div class="mode-switch" v-if="!isEditMode">
                                <el-radio-group v-model="publishMode" size="large">
                                    <el-radio-button value="single">单件发布</el-radio-button>
                                    <el-radio-button value="batch">毕业生批量发布</el-radio-button>
                                </el-radio-group>
                            </div>
                        </div>
                    </template>

                    <!-- 未实名提醒 -->
                    <el-alert
                        v-if="$globalData.userInfo.authStatus !== 2"
                        type="warning"
                        show-icon
                        :closable="false"
                        style="margin-bottom: 18px;">
                        <template #title>
                            <span>您尚未完成校园实名认证，当前仅可<b>保存草稿</b>；完成认证后即可立即上架交易。</span>
                            <el-button link type="primary" @click="$router.push({ path: '/me', query: { verify: '1' } })">
                                前往校园实名认证 →
                            </el-button>
                        </template>
                    </el-alert>

                    <!-- 低信用分发布拦截提醒 -->
                    <el-alert
                        v-if="($globalData.userInfo.creditScore ?? 100) < 60"
                        type="error"
                        show-icon
                        :closable="false"
                        style="margin-bottom: 18px;">
                        <template #title>
                            <span>您当前的校园信用分为 <b>{{ $globalData.userInfo.creditScore }}</b> 分（低于发布门槛 60 分），暂不可发布或上架商品，仅可<b>保存草稿</b>。</span>
                        </template>
                    </el-alert>

                    <!-- ==================== 模式一：单件发布 / 编辑 ==================== -->
                    <el-form v-if="publishMode === 'single'" label-position="top" :model="idleItemInfo" class="release-form">
                        <!-- 1. 先上传照片以触发 AI 自动分类 -->
                        <el-card class="form-section" shadow="never">
                            <template #header>
                                <div class="section-header">
                                    <el-icon><Picture /></el-icon> 上传照片（上传首图自动触发 AI 智能分类）
                                </div>
                            </template>

                            <el-upload
                                :action="uploadUrl"
                                :headers="uploadHeaders"
                                :file-list="uploadFileList"
                                :on-preview="fileHandlePreview"
                                :on-remove="fileHandleRemove"
                                :on-success="fileHandleSuccess"
                                :on-error="fileHandleError"
                                :limit="10"
                                :on-exceed="handleExceed"
                                accept="image/*"
                                drag
                                multiple
                                class="upload-area">
                                <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                                <div class="el-upload__text">拖拽商品实拍图到此处，或<em>点击上传</em></div>
                                <template #tip>
                                    <div class="el-upload__tip">支持 JPG/PNG/GIF/WEBP，单张不超过 10MB，直传阿里云 OSS</div>
                                </template>
                            </el-upload>

                            <div v-if="imgList.length > 0" class="image-preview-section">
                                <div class="preview-header-row">
                                    <span class="preview-title">已上传 {{ imgList.length }} 张图片</span>
                                    <el-button
                                        size="small"
                                        type="primary"
                                        plain
                                        icon="MagicStick"
                                        :loading="classifying"
                                        @click="runAiClassify(imgList[0])">
                                        {{ classifying ? 'AI 识别中...' : '重新 AI 识别分类' }}
                                    </el-button>
                                </div>
                                <div class="image-preview-list">
                                    <div v-for="(img, index) in imgList" :key="img + index" class="preview-item">
                                        <el-image
                                            :src="img"
                                            fit="cover"
                                            class="preview-image"
                                            :preview-src-list="imgList">
                                        </el-image>
                                        <el-button
                                            circle
                                            size="small"
                                            type="danger"
                                            icon="Delete"
                                            class="remove-img-btn"
                                            @click="removeImgByIndex(index)" />
                                    </div>
                                </div>
                            </div>

                            <!-- AI 分类推荐结果条 -->
                            <div v-if="aiResult" class="ai-result-banner">
                                <div class="ai-result-top">
                                    <span class="ai-summary">
                                        推荐分类：<b>{{ aiResult.categoryName }}</b>
                                        ｜ 建议成色：<b>{{ aiResult.suggestedCondition }}</b>
                                        ｜ 置信度 {{ Math.round((aiResult.confidence || 0.8) * 100) }}%
                                    </span>
                                    <div class="ai-action-links">
                                        <el-button
                                            v-if="aiResult.suggestedTitle"
                                            size="small"
                                            type="primary"
                                            link
                                            @click="applyAiTitle">
                                            使用建议标题「{{ aiResult.suggestedTitle }}」
                                        </el-button>
                                        <el-button
                                            v-if="aiResult.suggestedDescription"
                                            size="small"
                                            type="primary"
                                            link
                                            @click="applyAiDescription">
                                            填入 AI 详细描述
                                        </el-button>
                                    </div>
                                </div>
                                <div class="ai-reason">{{ aiResult.reason }}（以下分类与成色已自动预选，您可随时手动修改）</div>
                            </div>
                        </el-card>

                        <!-- 2. 基本信息 -->
                        <el-card class="form-section" shadow="never">
                            <template #header>
                                <div class="section-header">
                                    <el-icon><Document /></el-icon> 基本信息
                                </div>
                            </template>

                            <el-form-item label="商品 / 公告标题" required>
                                <el-input
                                    placeholder="如：九五新高等数学同济第七版教材 / iPad Air 5 64G"
                                    v-model="idleItemInfo.idleName"
                                    maxlength="40"
                                    prefix-icon="Edit"
                                    show-word-limit>
                                </el-input>
                            </el-form-item>

                            <el-form-item required>
                                <template #label>
                                    <div class="field-label-with-action">
                                        <span>详细描述</span>
                                        <el-button
                                            v-if="imgList.length > 0"
                                            size="small"
                                            type="primary"
                                            link
                                            icon="MagicStick"
                                            :loading="classifying"
                                            @click="handleAiWriteDescription">
                                            {{ aiResult && aiResult.suggestedDescription ? 'AI 帮写/重置描述' : 'AI 帮写描述' }}
                                        </el-button>
                                    </div>
                                </template>
                                <el-input
                                    type="textarea"
                                    :rows="4"
                                    placeholder="请描述使用时长、成色细节、是否附赠配件以及方便校内自提的时间（上传图片后也可由 AI 自动帮写）..."
                                    v-model="idleItemInfo.idleDetails"
                                    maxlength="1000"
                                    show-word-limit>
                                </el-input>
                            </el-form-item>
                        </el-card>

                        <!-- 3. 分类、成色、价格与校内自提点 -->
                        <el-card class="form-section" shadow="never">
                            <template #header>
                                <div class="section-header">
                                    <el-icon><Grid /></el-icon> 分类、成色与校内自提
                                </div>
                            </template>

                            <el-row :gutter="20">
                                <el-col :xs="24" :sm="8">
                                    <el-form-item label="校园分类" required>
                                        <el-select v-model="idleItemInfo.idleLabel" placeholder="请选择分类" style="width: 100%">
                                            <el-option
                                                v-for="item in categories"
                                                :key="item.value"
                                                :label="item.label"
                                                :value="item.value">
                                                <el-icon style="margin-right: 6px;"><component :is="item.icon" /></el-icon>
                                                <span>{{ item.label }}</span>
                                            </el-option>
                                        </el-select>
                                    </el-form-item>
                                </el-col>

                                <el-col :xs="24" :sm="8">
                                    <el-form-item label="商品成色" required>
                                        <el-select v-model="idleItemInfo.itemCondition" placeholder="请选择成色" style="width: 100%">
                                            <el-option v-for="c in conditions" :key="c" :label="c" :value="c" />
                                        </el-select>
                                    </el-form-item>
                                </el-col>

                                <el-col :xs="24" :sm="8">
                                    <el-form-item label="出售价格（元）" v-if="idleItemInfo.idleLabel !== 6" required>
                                        <el-input-number
                                            v-model="idleItemInfo.idlePrice"
                                            :precision="2"
                                            :step="5"
                                            :min="0"
                                            :max="999999"
                                            style="width: 100%" />
                                    </el-form-item>
                                    <div v-else class="notice-hint">
                                        <el-icon><InfoFilled /></el-icon> 校园公告类型无需设置价格
                                    </div>
                                </el-col>
                            </el-row>

                            <el-row :gutter="20">
                                <el-col :xs="24" :sm="12">
                                    <el-form-item label="选择校内自提点（级联快选）">
                                        <el-cascader
                                            :options="options"
                                            v-model="selectedOptions"
                                            @change="handleLocationChange"
                                            :separator="' '"
                                            placeholder="请选择宿舍楼栋或公共自提点"
                                            style="width: 100%;" />
                                    </el-form-item>
                                </el-col>
                                <el-col :xs="24" :sm="12">
                                    <el-form-item label="自提位置文本（可微调）" required>
                                        <el-input
                                            v-model="idleItemInfo.idlePlace"
                                            placeholder="例：男生宿舍 11号楼 一楼大厅 / 图书馆主入口"
                                            maxlength="32"
                                            prefix-icon="Location" />
                                    </el-form-item>
                                </el-col>
                            </el-row>
                        </el-card>

                        <!-- 提交操作 -->
                        <div class="submit-section">
                            <el-button
                                type="primary"
                                round
                                size="large"
                                icon="Check"
                                :loading="submitting"
                                @click="submitSingle(1)">
                                {{ isEditMode ? '保存并上架' : (idleItemInfo.idleLabel === 6 ? '发布校园公告' : '立即发布闲置') }}
                            </el-button>
                            <el-button
                                type="warning"
                                plain
                                round
                                size="large"
                                icon="DocumentAdd"
                                :loading="submitting"
                                @click="submitSingle(3)">
                                存为草稿
                            </el-button>
                            <el-button v-if="!isEditMode" round size="large" icon="RefreshLeft" @click="resetForm">
                                重置表单
                            </el-button>
                        </div>
                    </el-form>

                    <!-- ==================== 模式二：毕业生批量发布 ==================== -->
                    <div v-else class="batch-section">
                        <el-alert
                            title="毕业生清仓专线：可一次添加多件闲置统一设置校内自提点"
                            type="info"
                            show-icon
                            :closable="false"
                            style="margin-bottom: 16px;" />

                        <div class="batch-common-bar">
                            <span class="bar-label">统一校内自提点：</span>
                            <el-cascader
                                :options="options"
                                v-model="batchPlaceCascader"
                                @change="handleBatchPlaceChange"
                                :separator="' '"
                                placeholder="一键应用到全部待发商品"
                                style="width: 300px;" />
                            <el-input
                                v-model="batchDefaultPlace"
                                placeholder="或直接输入统一自提点"
                                maxlength="32"
                                style="width: 220px;" />
                            <el-button type="primary" plain icon="Plus" @click="addBatchItem">再加一件闲置</el-button>
                        </div>

                        <el-card
                            v-for="(item, idx) in batchItems"
                            :key="item._uid"
                            class="batch-item-card"
                            shadow="never">
                            <template #header>
                                <div class="batch-card-head">
                                    <span>第 {{ idx + 1 }} 件毕业闲置</span>
                                    <el-button
                                        v-if="batchItems.length > 1"
                                        type="danger"
                                        link
                                        icon="Delete"
                                        @click="removeBatchItem(idx)">
                                        移除此件
                                    </el-button>
                                </div>
                            </template>

                            <el-row :gutter="16">
                                <el-col :xs="24" :md="6">
                                    <el-upload
                                        :action="uploadUrl"
                                        :headers="uploadHeaders"
                                        :show-file-list="false"
                                        :on-success="(res) => handleBatchImgSuccess(idx, res)"
                                        :on-error="fileHandleError"
                                        accept="image/*">
                                        <div class="batch-uploader-box">
                                            <el-image
                                                v-if="item.imgList.length > 0"
                                                :src="item.imgList[0]"
                                                fit="cover"
                                                style="width: 100%; height: 140px; border-radius: 6px;" />
                                            <div v-else class="batch-upload-placeholder">
                                                <el-icon size="26"><UploadFilled /></el-icon>
                                                <span>上传图片并 AI 识类</span>
                                            </div>
                                        </div>
                                    </el-upload>
                                    <div v-if="item.aiHint" class="batch-ai-tip">{{ item.aiHint }}</div>
                                </el-col>
                                <el-col :xs="24" :md="18">
                                    <el-row :gutter="12">
                                        <el-col :span="12">
                                            <el-input v-model="item.idleName" placeholder="商品标题（必填）" maxlength="40" style="margin-bottom: 10px;" />
                                        </el-col>
                                        <el-col :span="6">
                                            <el-select v-model="item.idleLabel" placeholder="分类" style="width: 100%; margin-bottom: 10px;">
                                                <el-option v-for="c in categories" :key="c.value" :label="c.label" :value="c.value" />
                                            </el-select>
                                        </el-col>
                                        <el-col :span="6">
                                            <el-select v-model="item.itemCondition" placeholder="成色" style="width: 100%; margin-bottom: 10px;">
                                                <el-option v-for="c in conditions" :key="c" :label="c" :value="c" />
                                            </el-select>
                                        </el-col>
                                    </el-row>
                                    <el-row :gutter="12" style="margin-bottom: 10px;">
                                        <el-col :span="10">
                                            <el-input-number v-model="item.idlePrice" :precision="2" :min="0" :max="999999" style="width: 100%" />
                                        </el-col>
                                        <el-col :span="14">
                                            <el-input v-model="item.idlePlace" placeholder="自提点（默认同步上方统一地点）" maxlength="32" />
                                        </el-col>
                                    </el-row>
                                    <el-input
                                        type="textarea"
                                        :rows="2"
                                        v-model="item.idleDetails"
                                        placeholder="简述成色、购入时间与交接说明（必填）"
                                        maxlength="300" />
                                </el-col>
                            </el-row>
                        </el-card>

                        <div class="submit-section">
                            <el-button
                                type="primary"
                                size="large"
                                round
                                icon="Upload"
                                :loading="submitting"
                                @click="submitBatch">
                                一键批量发布（{{ batchItems.length }} 件）
                            </el-button>
                        </div>
                    </div>

                    <el-dialog v-model="imgDialogVisible">
                        <img width="100%" :src="dialogImageUrl" alt="">
                    </el-dialog>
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
import { getUploadHeaders } from '../../utils/auth';
import {
  API_BASE_URL,
  CAMPUS_CATEGORIES,
  ITEM_CONDITIONS,
  safeParsePictureList
} from '../../utils/campus';

let batchUidSeed = 1;

export default {
  name: 'release',
  components: { AppHead, AppBody, AppFoot },
  data() {
    return {
      uploadUrl: `${API_BASE_URL}/file`,
      uploadHeaders: getUploadHeaders(),
      isEditMode: false,
      editId: null,
      publishMode: 'single',
      imgDialogVisible: false,
      dialogImageUrl: '',
      options: options,
      selectedOptions: [],
      submitting: false,
      classifying: false,
      aiResult: null,
      categories: CAMPUS_CATEGORIES,
      conditions: ITEM_CONDITIONS,
      uploadFileList: [],
      imgList: [],
      idleItemInfo: {
        idleName: '',
        idleDetails: '',
        pictureList: '',
        idlePrice: 0,
        idlePlace: '',
        idleLabel: '',
        itemCondition: '9成新',
        idleStatus: 1
      },
      batchPlaceCascader: [],
      batchDefaultPlace: '男生宿舍 11号楼 一楼大厅',
      batchItems: []
    };
  },
  created() {
    this.batchItems = [this.createEmptyBatchItem(), this.createEmptyBatchItem()];
    const editId = this.$route.query.editId;
    if (editId) {
      this.isEditMode = true;
      this.editId = Number(editId);
      this.loadEditItem(this.editId);
    }
  },
  methods: {
    createEmptyBatchItem() {
      return {
        _uid: batchUidSeed++,
        idleName: '',
        idleDetails: '',
        imgList: [],
        idlePrice: 10,
        idlePlace: this.batchDefaultPlace || '男生宿舍 11号楼 一楼大厅',
        idleLabel: 5,
        itemCondition: '9成新',
        aiHint: ''
      };
    },
    loadEditItem(id) {
      this.$api.getIdleItem({ id }).then(res => {
        if (res.status_code === 1 && res.data) {
          const d = res.data;
          this.idleItemInfo = {
            id: d.id,
            idleName: d.idleName || '',
            idleDetails: d.idleDetails || '',
            pictureList: d.pictureList || '[]',
            idlePrice: Number(d.idlePrice || 0),
            idlePlace: d.idlePlace || '',
            idleLabel: d.idleLabel || '',
            itemCondition: d.itemCondition || '9成新',
            idleStatus: d.idleStatus || 1
          };
          this.imgList = safeParsePictureList(d.pictureList);
        } else {
          this.$message.error(res.msg || '加载商品信息失败');
        }
      });
    },
    handleLocationChange(value) {
      if (Array.isArray(value) && value.length > 0) {
        this.idleItemInfo.idlePlace = value.join(' ').slice(0, 32);
      }
    },
    handleBatchPlaceChange(value) {
      if (Array.isArray(value) && value.length > 0) {
        this.batchDefaultPlace = value.join(' ').slice(0, 32);
        this.batchItems.forEach(it => {
          it.idlePlace = this.batchDefaultPlace;
        });
      }
    },
    fileHandleRemove(file) {
      const url = file && file.response && file.response.data;
      if (!url) return;
      const idx = this.imgList.indexOf(url);
      if (idx !== -1) this.imgList.splice(idx, 1);
      this.$api.deleteFile({ url }).catch(() => {});
    },
    removeImgByIndex(index) {
      const [removed] = this.imgList.splice(index, 1);
      if (removed) {
        this.$api.deleteFile({ url: removed }).catch(() => {});
      }
    },
    fileHandlePreview(file) {
      if (file && file.response && file.response.data) {
        this.dialogImageUrl = file.response.data;
        this.imgDialogVisible = true;
      }
    },
    fileHandleSuccess(response, file, fileList) {
      if (!response || response.status_code !== 1 || !response.data) {
        this.$message.error((response && response.msg) || '图片上传失败');
        const idx = fileList.indexOf(file);
        if (idx !== -1) fileList.splice(idx, 1);
        return;
      }
      const isFirst = this.imgList.length === 0;
      this.imgList.push(response.data);
      if (isFirst) {
        this.runAiClassify(response.data);
      }
    },
    runAiClassify(imageUrl, options = {}) {
      if (!imageUrl) return;
      const forceApplyDescription = !!options.forceApplyDescription;
      this.classifying = true;
      this.$api.classifyImage({
        imageUrl,
        hintText: this.idleItemInfo.idleName || ''
      }).then(res => {
        this.classifying = false;
        if (res.status_code === 1 && res.data) {
          this.aiResult = res.data;
          if (res.data.idleLabel !== undefined && res.data.idleLabel !== null && res.data.idleLabel !== '') {
            this.idleItemInfo.idleLabel = Number(res.data.idleLabel);
          }
          if (res.data.suggestedCondition) {
            this.idleItemInfo.itemCondition = res.data.suggestedCondition;
          }
          if (res.data.suggestedDescription && (forceApplyDescription || !this.idleItemInfo.idleDetails.trim())) {
            this.idleItemInfo.idleDetails = res.data.suggestedDescription;
          }
          this.$message.success(`AI 已识别并自动选择分类：${res.data.categoryName}`);
        }
      }).catch(() => {
        this.classifying = false;
      });
    },
    applyAiTitle() {
      if (this.aiResult && this.aiResult.suggestedTitle) {
        this.idleItemInfo.idleName = this.aiResult.suggestedTitle;
      }
    },
    applyAiDescription() {
      if (this.aiResult && this.aiResult.suggestedDescription) {
        this.idleItemInfo.idleDetails = this.aiResult.suggestedDescription;
        this.$message.success('已填入 AI 生成的详细描述，可按需微调');
      }
    },
    handleAiWriteDescription() {
      if (this.aiResult && this.aiResult.suggestedDescription) {
        this.applyAiDescription();
      } else if (this.imgList.length > 0) {
        this.runAiClassify(this.imgList[0], { forceApplyDescription: true });
      }
    },
    fileHandleError() {
      this.$message.error('图片上传失败，请检查登录状态或 OSS 配置');
    },
    handleExceed(files, fileList) {
      this.$message.warning(`最多上传 10 张图片，当前已选 ${files.length + fileList.length} 张`);
    },
    submitSingle(targetStatus) {
      const f = this.idleItemInfo;
      if (!f.idleName || !f.idleName.trim()) {
        this.$message.error('请输入商品/公告标题');
        return;
      }
      if (!f.idleDetails || !f.idleDetails.trim()) {
        this.$message.error('请输入详细描述');
        return;
      }
      if (!f.idlePlace || !f.idlePlace.trim()) {
        this.$message.error('请选择或填写校内自提位置');
        return;
      }
      if (!f.idleLabel) {
        this.$message.error('请选择校园分类');
        return;
      }
      if (targetStatus === 1 && f.idleLabel !== 6 && Number(f.idlePrice) <= 0) {
        this.$message.error('请设置大于 0 的出售价格');
        return;
      }

      this.submitting = true;
      const payload = {
        idleName: f.idleName.trim(),
        idleDetails: f.idleDetails.trim(),
        pictureList: JSON.stringify(this.imgList),
        idlePrice: f.idleLabel === 6 ? 0 : Number(f.idlePrice || 0),
        idlePlace: f.idlePlace.trim(),
        idleLabel: Number(f.idleLabel),
        itemCondition: f.itemCondition || '9成新',
        idleStatus: targetStatus
      };

      const req = this.isEditMode
        ? this.$api.updateIdleItem({ id: this.editId, ...payload })
        : this.$api.addIdleItem(payload);

      req.then(res => {
        this.submitting = false;
        if (res.status_code === 1) {
          if (targetStatus === 3) {
            this.$message.success('已保存到草稿箱！');
            this.$router.push({ path: '/me', query: { tab: '6' } });
          } else {
            this.$message.success(this.isEditMode ? '商品更新成功！' : '发布成功！');
            const targetId = this.isEditMode ? this.editId : (res.data && res.data.id);
            this.$router.replace({ path: '/details', query: { id: targetId } });
          }
        } else {
          this.$message.error(res.msg || '提交失败');
        }
      }).catch(() => {
        this.submitting = false;
        this.$message.error('网络错误，请稍后重试');
      });
    },
    addBatchItem() {
      if (this.batchItems.length >= 10) {
        this.$message.warning('单次最多批量发布 10 件毕业闲置');
        return;
      }
      this.batchItems.push(this.createEmptyBatchItem());
    },
    removeBatchItem(idx) {
      this.batchItems.splice(idx, 1);
    },
    handleBatchImgSuccess(idx, res) {
      if (!res || res.status_code !== 1 || !res.data) {
        this.$message.error((res && res.msg) || '图片上传失败');
        return;
      }
      const item = this.batchItems[idx];
      item.imgList = [res.data];
      item.aiHint = 'AI 识别分类中...';
      this.$api.classifyImage({ imageUrl: res.data, hintText: item.idleName || '' }).then(r => {
        if (r.status_code === 1 && r.data) {
          if (r.data.idleLabel !== undefined && r.data.idleLabel !== null && r.data.idleLabel !== '') {
            item.idleLabel = Number(r.data.idleLabel);
          }
          if (r.data.suggestedCondition) item.itemCondition = r.data.suggestedCondition;
          if (!item.idleName && r.data.suggestedTitle) item.idleName = r.data.suggestedTitle;
          if (!item.idleDetails && r.data.suggestedDescription) item.idleDetails = r.data.suggestedDescription;
          item.aiHint = `AI 已选：${r.data.categoryName}（${r.data.suggestedCondition}）`;
        } else {
          item.aiHint = '';
        }
      }).catch(() => {
        item.aiHint = '';
      });
    },
    submitBatch() {
      const payloadItems = [];
      for (let i = 0; i < this.batchItems.length; i++) {
        const it = this.batchItems[i];
        if (!it.idleName || !it.idleDetails || !it.idlePlace || !it.idleLabel) {
          this.$message.error(`第 ${i + 1} 件商品信息未填写完整（标题/描述/分类/自提点必填）`);
          return;
        }
        payloadItems.push({
          idleName: it.idleName.trim(),
          idleDetails: it.idleDetails.trim(),
          pictureList: JSON.stringify(it.imgList || []),
          idlePrice: Number(it.idlePrice || 0),
          idlePlace: it.idlePlace.trim(),
          idleLabel: Number(it.idleLabel),
          itemCondition: it.itemCondition || '9成新',
          idleStatus: 1
        });
      }

      this.submitting = true;
      this.$api.batchAddIdleItems({ items: payloadItems }).then(res => {
        this.submitting = false;
        if (res.status_code === 1) {
          this.$message.success(`成功批量发布 ${(res.data && res.data.length) || payloadItems.length} 件毕业闲置！`);
          this.$router.push({ path: '/me', query: { tab: '1' } });
        } else {
          this.$message.error(res.msg || '批量发布失败');
        }
      }).catch(() => {
        this.submitting = false;
        this.$message.error('网络异常，请稍后重试');
      });
    },
    resetForm() {
      this.$confirm('确定要重置当前表单内容吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.idleItemInfo = {
          idleName: '',
          idleDetails: '',
          pictureList: '',
          idlePrice: 0,
          idlePlace: '',
          idleLabel: '',
          itemCondition: '9成新',
          idleStatus: 1
        };
        this.selectedOptions = [];
        this.imgList = [];
        this.uploadFileList = [];
        this.aiResult = null;
      }).catch(() => {});
    }
  }
};
</script>

<style scoped>
.release-page-container {
    min-height: 85vh;
    padding: 20px;
    background-color: #f5f7fa;
}

.release-card {
    max-width: 1020px;
    margin: 0 auto 36px;
    border-radius: 12px;
}

.release-header {
    text-align: center;
}

.release-title {
    font-size: 24px;
    font-weight: 700;
    color: #303133;
    margin: 0 0 6px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
}

.release-subtitle {
    font-size: 13px;
    color: #909399;
    margin: 0 0 14px;
}

.mode-switch {
    margin-top: 8px;
}

.form-section {
    margin-bottom: 18px;
    border-radius: 8px;
    border: 1px solid #ebeef5;
}

.section-header {
    font-size: 15px;
    font-weight: 600;
    color: var(--campus-primary, #137963);
    display: flex;
    align-items: center;
    gap: 6px;
}

.notice-hint {
    padding-top: 32px;
    color: #909399;
    font-size: 14px;
    display: flex;
    align-items: center;
    gap: 4px;
}

.image-preview-section {
    margin-top: 16px;
}

.preview-header-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
}

.preview-title {
    font-size: 13px;
    color: #606266;
}

.image-preview-list {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
}

.preview-item {
    position: relative;
}

.preview-image {
    width: 100px;
    height: 100px;
    border-radius: 6px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.remove-img-btn {
    position: absolute;
    top: -6px;
    right: -6px;
}

.ai-result-banner {
    margin-top: 16px;
    padding: 12px 16px;
    background: var(--campus-primary-soft, #ecf5f2);
    border: 1px solid var(--campus-primary-border, #c5e3da);
    border-radius: 8px;
}

.ai-result-top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    flex-wrap: wrap;
    gap: 10px;
    margin-bottom: 6px;
}

.ai-action-links {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
}

.field-label-with-action {
    display: inline-flex;
    align-items: center;
    gap: 10px;
}

.ai-summary {
    font-size: 14px;
    color: #303133;
}

.ai-reason {
    font-size: 12px;
    color: #606266;
}

.batch-common-bar {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
    padding: 14px;
    background: #f8fafc;
    border-radius: 8px;
    margin-bottom: 16px;
}

.bar-label {
    font-size: 14px;
    font-weight: 600;
    color: #303133;
}

.batch-item-card {
    margin-bottom: 16px;
    border-radius: 8px;
}

.batch-card-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
}

.batch-uploader-box {
    width: 100%;
    cursor: pointer;
}

.batch-upload-placeholder {
    width: 100%;
    height: 140px;
    border: 1px dashed #dcdfe6;
    border-radius: 6px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    color: #909399;
    font-size: 12px;
    background: #fafafa;
}

.batch-upload-placeholder:hover {
    border-color: var(--campus-primary, #137963);
    color: var(--campus-primary, #137963);
}

.batch-ai-tip {
    margin-top: 6px;
    font-size: 12px;
    color: #67c23a;
    text-align: center;
}

.submit-section {
    display: flex;
    justify-content: center;
    gap: 14px;
    margin-top: 24px;
    flex-wrap: wrap;
}
</style>
