<template>
  <div class="rules-config-container">
    <!-- 顶部说明 -->
    <div class="intro-section">
      <div class="intro-content">
        <div class="intro-icon">
          <el-icon><Setting /></el-icon>
        </div>
        <div class="intro-text">
          <h3>规则引擎配置</h3>
          <p>配置案件预警规则、阈值和触发条件，系统将根据规则自动识别风险。案件管理部门配置为基础规则，承办人可在基础上进行个性化调整。</p>
        </div>
      </div>
    </div>

    <!-- 配置级别说明 -->
    <div class="config-level-notice">
      <el-alert type="info" :closable="false" show-icon>
        <template #title>
          <span>配置说明：</span>
          <span style="color: #909399">
            <el-tag size="small" type="success" style="margin: 0 4px">案件管理部门</el-tag> 配置为基础规则，
            <el-tag size="small" type="warning" style="margin: 0 4px">承办人</el-tag> 可在部门规则基础上进行个性化修改
          </span>
        </template>
      </el-alert>
    </div>

    <!-- 规则分类 -->
    <div class="rule-categories">
      <div 
        v-for="cat in categories" 
        :key="cat.key"
        class="category-item" 
        :class="{'active': currentCategory === cat.key}"
        @click="setCategory(cat.key)"
      >
        <span class="cat-icon">{{ cat.icon }}</span>
        <span class="cat-name">{{ cat.name }}</span>
        <span class="cat-count">{{ getCategoryCount(cat.key) }}条规则</span>
      </div>
    </div>

    <!-- 全分类概览视图（默认显示） -->
    <div v-if="showOverview" class="overview-cards">
      <div class="overview-header">
        <h3>配置概览</h3>
        <el-button type="primary" size="small" @click="showOverview = false">
          <el-icon><Setting /></el-icon>
          进入详细配置
        </el-button>
      </div>
      <div class="overview-grid">
        <!-- 期限规则概览 -->
        <div class="overview-card deadline-card" @click="setCategory('deadline'); showOverview = false">
          <div class="card-header">
            <span class="card-icon">⏰</span>
            <span class="card-title">期限规则</span>
            <el-tag :type="getEnabledCount('deadline') > 0 ? 'success' : 'info'" size="small">
              {{ getEnabledCount('deadline') }} 已启用
            </el-tag>
          </div>
          <div class="card-rules">
            <div v-for="rule in getRulesByCategory('deadline')" :key="rule.id" class="rule-mini">
              <span class="rule-mini-name">{{ rule.name }}</span>
              <el-switch :model-value="rule.enabled" size="small" @click.stop @change="(val) => toggleRule(rule.id, val)" />
            </div>
          </div>
          <div class="card-footer">
            <span class="view-more">点击配置 →</span>
          </div>
        </div>

        <!-- 文书规范概览 -->
        <div class="overview-card document-card" @click="setCategory('document'); showOverview = false">
          <div class="card-header">
            <span class="card-icon">📄</span>
            <span class="card-title">文书规范</span>
            <el-tag :type="getEnabledCount('document') > 0 ? 'success' : 'info'" size="small">
              {{ getEnabledCount('document') }} 已启用
            </el-tag>
          </div>
          <div class="card-rules">
            <div v-for="rule in getRulesByCategory('document')" :key="rule.id" class="rule-mini">
              <span class="rule-mini-name">{{ rule.name }}</span>
              <el-tag size="small" :type="rule.verifyMode === 'force' ? 'danger' : 'warning'">
                {{ rule.verifyMode === 'force' ? '强制' : '提示' }}
              </el-tag>
            </div>
          </div>
          <div class="card-footer">
            <span class="view-more">点击配置 →</span>
          </div>
        </div>

        <!-- 财物管理概览 -->
        <div class="overview-card property-card" @click="setCategory('property'); showOverview = false">
          <div class="card-header">
            <span class="card-icon">💰</span>
            <span class="card-title">财物管理</span>
            <el-tag :type="getEnabledCount('property') > 0 ? 'success' : 'info'" size="small">
              {{ getEnabledCount('property') }} 已启用
            </el-tag>
          </div>
          <div class="card-rules">
            <div v-for="rule in getRulesByCategory('property')" :key="rule.id" class="rule-mini">
              <span class="rule-mini-name">{{ rule.name }}</span>
              <el-switch :model-value="rule.enabled" size="small" @click.stop @change="(val) => toggleRule(rule.id, val)" />
            </div>
          </div>
          <div class="card-footer">
            <span class="view-more">点击配置 →</span>
          </div>
        </div>

        <!-- 程序合规概览 -->
        <div class="overview-card procedure-card" @click="setCategory('procedure'); showOverview = false">
          <div class="card-header">
            <span class="card-icon">📋</span>
            <span class="card-title">程序合规</span>
            <el-tag :type="getEnabledCount('procedure') > 0 ? 'success' : 'info'" size="small">
              {{ getEnabledCount('procedure') }} 已启用
            </el-tag>
          </div>
          <div class="card-rules">
            <div v-for="rule in getRulesByCategory('procedure')" :key="rule.id" class="rule-mini">
              <span class="rule-mini-name">{{ rule.name }}</span>
              <el-tag size="small" type="info">
                {{ rule.stages?.length || 0 }} 节点
              </el-tag>
            </div>
          </div>
          <div class="card-footer">
            <span class="view-more">点击配置 →</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 二级分类标签页 -->
    <div class="sub-category-tabs" v-if="currentCategory === 'deadline' || currentCategory === 'procedure' || !showOverview">
      <el-radio-group v-model="subCategory" size="default">
        <el-radio-button label="dept">部门基础配置</el-radio-button>
        <el-radio-button label="personal">承办人个性化</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 规则列表 -->
    <div class="rules-list">
      <div class="rules-header">
        <div class="rules-title-wrapper">
          <el-button link type="primary" @click="showOverview = true" v-if="!showOverview">
            <el-icon><ArrowLeft /></el-icon>
            返回概览
          </el-button>
          <span class="rules-title">{{ showOverview ? '' : (currentCategoryName + ' - ' + (subCategory === 'dept' ? '部门基础配置' : '承办人个性化配置')) }}</span>
        </div>
        <el-button type="primary" @click="showAddDialog" v-if="subCategory === 'dept' && !showOverview">
          <el-icon><Plus /></el-icon>
          新增规则
        </el-button>
        <el-button type="warning" @click="showPersonalDialog" v-else-if="subCategory === 'personal'">
          <el-icon><Edit /></el-icon>
          修改个人配置
        </el-button>
      </div>

      <!-- 部门配置模式 -->
      <div v-if="subCategory === 'dept' && !showOverview" class="rule-card" v-for="rule in filteredRules" :key="rule.id">
        <div class="rule-header">
          <div class="rule-info">
            <span class="rule-name">{{ rule.name }}</span>
            <el-tag :type="rule.enabled ? 'success' : 'info'" size="small">
              {{ rule.enabled ? '已启用' : '已禁用' }}
            </el-tag>
            <el-tag type="warning" size="small" v-if="rule.allowPersonalize">
              <el-icon><Unlock /></el-icon>
              允许承办人个性化
            </el-tag>
          </div>
          <div class="rule-actions">
            <el-button link type="primary" @click="editRule(rule)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="danger" @click="deleteRule(rule.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>

        <p class="rule-desc">{{ rule.description }}</p>

        <!-- 文书规范特有配置 -->
        <div v-if="currentCategory === 'document'" class="document-config">
          <div class="config-section">
            <h4><el-icon><Document /></el-icon> 文书类型配置</h4>
            <div class="doc-types">
              <el-checkbox-group v-model="rule.docTypes" @change="markChanged(rule)">
                <el-checkbox label="prosecution">起诉书</el-checkbox>
                <el-checkbox label="interrogation">讯问笔录</el-checkbox>
                <el-checkbox label="evidence">证据材料</el-checkbox>
                <el-checkbox label="decision">决定书</el-checkbox>
                <el-checkbox label="report">调查报告</el-checkbox>
              </el-checkbox-group>
            </div>
          </div>
          <div class="config-section">
            <h4><el-icon><Check /></el-icon> 校验方式</h4>
            <el-radio-group v-model="rule.verifyMode" @change="markChanged(rule)">
              <el-radio label="force">强制校验（必须修正）</el-radio>
              <el-radio label="suggest">提示校验（仅提醒）</el-radio>
            </el-radio-group>
          </div>
        </div>

        <!-- 财物管理特有配置 -->
        <div v-if="currentCategory === 'property'" class="property-config">
          <div class="config-section">
            <h4><el-icon><Wallet /></el-icon> 财物监控项</h4>
            <div class="property-items">
              <el-checkbox-group v-model="rule.monitorItems" @change="markChanged(rule)">
                <el-checkbox label="tag">标签完整性</el-checkbox>
                <el-checkbox label="ledger">台账一致性</el-checkbox>
                <el-checkbox label="transfer">移交记录</el-checkbox>
                <el-checkbox label="frozen">冻结/解冻</el-checkbox>
              </el-checkbox-group>
            </div>
          </div>
        </div>

        <!-- 流程节点特有配置 -->
        <div v-if="currentCategory === 'procedure'" class="procedure-config">
          <div class="config-section">
            <h4><el-icon><Operation /></el-icon> 流程节点配置</h4>
            <div class="stage-list">
              <div v-for="stage in rule.stages" :key="stage.key" class="stage-item">
                <span class="stage-name">{{ stage.name }}</span>
                <div class="stage-settings">
                  <el-switch 
                    :model-value="stage.enabled" 
                    @change="(val) => updateStage(rule, stage, 'enabled', val)"
                    active-text="启用"
                    inactive-text="停用"
                  />
                  <el-input-number 
                    :model-value="stage.days" 
                    @change="(val) => updateStage(rule, stage, 'days', val)"
                    :min="1" 
                    :max="365"
                    size="small"
                    controls-position="right"
                  />
                  <span class="days-label">天</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 通用参数配置 -->
        <div class="rule-params">
          <div class="param-item" v-for="param in rule.params" :key="param.key">
            <span class="param-label">{{ param.label }}</span>
            <div class="param-control">
              <el-input-number 
                v-if="param.type === 'number'" 
                :model-value="param.value"
                @update:model-value="(val) => updateParam(rule.id, param.key, val)"
                :min="0" 
                size="small"
                style="width: 120px"
              />
              <el-select 
                v-else-if="param.type === 'select'" 
                :model-value="param.value"
                @update:model-value="(val) => updateParam(rule.id, param.key, val)"
                size="small"
                style="width: 150px"
              >
                <el-option 
                  v-for="(opt, idx) in param.options" 
                  :key="idx" 
                  :label="opt" 
                  :value="idx" 
                />
              </el-select>
            </div>
          </div>
        </div>

        <div class="rule-footer">
          <span class="trigger-count">最近30天触发：{{ rule.triggerCount }}次</span>
          <el-switch 
            :model-value="rule.enabled" 
            @change="(val) => toggleRule(rule.id, val)" 
            active-color="#1a365d"
          />
        </div>
      </div>

      <!-- 承办人个性化配置模式 -->
      <div v-else-if="subCategory === 'personal' && !showOverview" class="personal-config-section">
        <el-alert type="info" :closable="false" show-icon style="margin-bottom: 20px">
          <template #title>
            <span>说明：</span>
            以下规则允许承办人进行个性化调整。红色项表示沿用部门配置，绿色项表示已自定义。
          </template>
        </el-alert>

        <div class="rule-card personal" v-for="rule in personalizableRules" :key="rule.id">
          <div class="rule-header">
            <div class="rule-info">
              <span class="rule-name">{{ rule.name }}</span>
              <el-tag :type="rule.personalized ? 'success' : 'warning'" size="small">
                {{ rule.personalized ? '已自定义' : '使用部门配置' }}
              </el-tag>
            </div>
            <div class="rule-actions">
              <el-button link type="primary" @click="editPersonalRule(rule)">
                <el-icon><Edit /></el-icon>
                {{ rule.personalized ? '修改' : '自定义' }}
              </el-button>
              <el-button link type="info" @click="resetToDept(rule)" v-if="rule.personalized">
                <el-icon><RefreshLeft /></el-icon>
                恢复默认
              </el-button>
            </div>
          </div>

          <div class="personal-params">
            <div class="param-item" v-for="param in rule.params" :key="param.key">
              <span class="param-label">{{ param.label }}</span>
              <div class="param-value">
                <el-tag :type="rule.personalized ? 'success' : 'danger'" size="small" effect="plain">
                  {{ param.type === 'select' ? param.options[param.value] : param.value }}
                </el-tag>
                <span v-if="!rule.personalized" class="default-label">（部门默认）</span>
                <span v-else class="customized-label">（已自定义）</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="filteredRules.length === 0 && subCategory === 'dept' && !showOverview" description="暂无规则，点击上方按钮添加" />
      <el-empty v-if="personalizableRules.length === 0 && subCategory === 'personal'" description="该分类暂无支持个性化的规则" />
    </div>

    <!-- 新增/编辑规则对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑规则' : '新增规则'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form :model="ruleForm" label-width="120px">
        <el-form-item label="规则名称" required>
          <el-input v-model="ruleForm.name" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" required>
          <el-select v-model="ruleForm.category" placeholder="请选择" style="width: 100%">
            <el-option 
              v-for="cat in categories" 
              :key="cat.key" 
              :label="cat.name" 
              :value="cat.key" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="规则描述" required>
          <el-input 
            v-model="ruleForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入规则描述" 
          />
        </el-form-item>
        <el-form-item label="风险等级" required>
          <el-select v-model="ruleForm.riskLevel" placeholder="请选择" style="width: 100%">
            <el-option label="高风险" value="high" />
            <el-option label="中风险" value="medium" />
            <el-option label="低风险" value="low" />
          </el-select>
        </el-form-item>
        <el-form-item label="允许承办人个性化">
          <el-switch v-model="ruleForm.allowPersonalize" />
          <span style="color: #909399; margin-left: 10px; font-size: 12px">开启后承办人可在部门规则基础上调整参数</span>
        </el-form-item>
        
        <!-- 文书规范特有表单 -->
        <template v-if="ruleForm.category === 'document'">
          <el-form-item label="文书类型">
            <el-checkbox-group v-model="ruleForm.docTypes">
              <el-checkbox label="prosecution">起诉书</el-checkbox>
              <el-checkbox label="interrogation">讯问笔录</el-checkbox>
              <el-checkbox label="evidence">证据材料</el-checkbox>
              <el-checkbox label="decision">决定书</el-checkbox>
              <el-checkbox label="report">调查报告</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="校验方式">
            <el-radio-group v-model="ruleForm.verifyMode">
              <el-radio label="force">强制校验（必须修正）</el-radio>
              <el-radio label="suggest">提示校验（仅提醒）</el-radio>
            </el-radio-group>
          </el-form-item>
        </template>

        <!-- 财物管理特有表单 -->
        <template v-if="ruleForm.category === 'property'">
          <el-form-item label="监控项目">
            <el-checkbox-group v-model="ruleForm.monitorItems">
              <el-checkbox label="tag">标签完整性</el-checkbox>
              <el-checkbox label="ledger">台账一致性</el-checkbox>
              <el-checkbox label="transfer">移交记录</el-checkbox>
              <el-checkbox label="frozen">冻结/解冻</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </template>

        <!-- 流程节点特有表单 -->
        <template v-if="ruleForm.category === 'procedure'">
          <el-form-item label="流程节点">
            <div class="stage-form-list">
              <div v-for="(stage, idx) in ruleForm.stages" :key="idx" class="stage-form-item">
                <el-input v-model="stage.name" placeholder="节点名称" style="width: 120px" />
                <el-input-number v-model="stage.days" :min="1" :max="365" placeholder="天数" controls-position="right" style="width: 100px" />
                <el-button link type="danger" @click="removeStage(idx)"><el-icon><Delete /></el-icon></el-button>
              </div>
              <el-button link type="primary" @click="addStage"><el-icon><Plus /></el-icon> 添加节点</el-button>
            </div>
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmAddRule">确定</el-button>
      </template>
    </el-dialog>

    <!-- 承办人个性化配置对话框 -->
    <el-dialog
      v-model="personalDialogVisible"
      title="承办人个性化配置"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-alert type="warning" :closable="false" show-icon style="margin-bottom: 20px">
        <template #title>
          自定义配置将覆盖部门基础规则，仅对当前承办人生效
        </template>
      </el-alert>
      <el-form :model="personalForm" label-width="120px">
        <el-form-item label="规则名称">
          <span style="font-weight: bold">{{ personalForm.name }}</span>
        </el-form-item>
        <el-form-item label="部门默认值">
          <el-tag type="danger">{{ getDeptDefault(personalForm) }}</el-tag>
        </el-form-item>
        <el-form-item v-for="param in personalForm.params" :key="param.key" :label="param.label">
          <el-input-number 
            v-if="param.type === 'number'"
            v-model="personalForm.personalValue"
            :min="0" 
            size="small"
            style="width: 150px"
          />
          <el-select 
            v-else-if="param.type === 'select'"
            v-model="personalForm.personalValue"
            size="small"
            style="width: 150px"
          >
            <el-option 
              v-for="(opt, idx) in param.options" 
              :key="idx" 
              :label="opt" 
              :value="idx" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="personalDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePersonalConfig">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Setting, Plus, Delete, Edit, Unlock, Document, Check, Wallet, Operation, RefreshLeft, ArrowLeft } from '@element-plus/icons-vue'

// 分类配置
const categories = [
  { key: 'deadline', name: '期限规则', icon: '⏰' },
  { key: 'document', name: '文书规范', icon: '📄' },
  { key: 'property', name: '财物管理', icon: '💰' },
  { key: 'procedure', name: '程序合规', icon: '📋' }
]

const currentCategory = ref('deadline')
const subCategory = ref('dept')
const showOverview = ref(true) // 默认显示概览

const currentCategoryName = computed(() => {
  return categories.find(c => c.key === currentCategory.value)?.name || ''
})

const getCategoryCount = (cat) => {
  return rules.value.filter(r => r.category === cat).length
}

// 获取分类下的已启用数量
const getEnabledCount = (cat) => {
  return rules.value.filter(r => r.category === cat && r.enabled).length
}

// 获取指定分类的规则
const getRulesByCategory = (cat) => {
  return rules.value.filter(r => r.category === cat)
}

// 规则数据
const rules = ref([
  // 期限规则
  {
    id: 1,
    name: '案件超期预警',
    category: 'deadline',
    description: '距离法定办案期限剩余N天时触发预警',
    enabled: true,
    allowPersonalize: true,
    triggerCount: 45,
    params: [
      { key: 'days', label: '预警提前天数', type: 'number', value: 3 },
      { key: 'level', label: '风险等级', type: 'select', value: 0, options: ['高风险', '中风险', '低风险'] }
    ]
  },
  {
    id: 2,
    name: '退查重报提醒',
    category: 'deadline',
    description: '案件退查后重新报捕时进行提醒',
    enabled: true,
    allowPersonalize: true,
    triggerCount: 12,
    params: [
      { key: 'hours', label: '提醒时限(小时)', type: 'number', value: 24 }
    ]
  },
  // 文书规范
  {
    id: 3,
    name: '文书格式检查',
    category: 'document',
    description: '检测起诉书、讯问笔录等文书格式是否规范',
    enabled: true,
    allowPersonalize: false,
    triggerCount: 23,
    docTypes: ['prosecution', 'interrogation', 'evidence'],
    verifyMode: 'suggest',
    params: [
      { key: 'strict', label: '严格程度', type: 'select', value: 1, options: ['宽松', '标准', '严格'] }
    ]
  },
  {
    id: 4,
    name: '文书内容智能校对',
    category: 'document',
    description: '对文书内容进行错别字、标点、格式等智能校对',
    enabled: true,
    allowPersonalize: true,
    triggerCount: 56,
    docTypes: ['prosecution', 'decision', 'report'],
    verifyMode: 'suggest',
    params: [
      { key: 'level', label: '校对级别', type: 'select', value: 1, options: ['基础', '标准', '严格'] }
    ]
  },
  // 财物管理
  {
    id: 5,
    name: '涉案财物异常',
    category: 'property',
    description: '监控涉案财物标签缺失、台账不符等异常情况',
    enabled: true,
    allowPersonalize: true,
    triggerCount: 12,
    monitorItems: ['tag', 'ledger'],
    params: [
      { key: 'checkFrequency', label: '检查频率', type: 'select', value: 0, options: ['实时', '每日', '每周'] }
    ]
  },
  {
    id: 6,
    name: '财物移交超时',
    category: 'property',
    description: '涉案财物移交超过规定时限时预警',
    enabled: true,
    allowPersonalize: true,
    triggerCount: 5,
    monitorItems: ['transfer'],
    params: [
      { key: 'days', label: '移交期限(天)', type: 'number', value: 7 }
    ]
  },
  // 程序合规
  {
    id: 7,
    name: '程序步骤缺失',
    category: 'procedure',
    description: '检测案件流程中关键步骤是否缺失',
    enabled: false,
    allowPersonalize: true,
    triggerCount: 8,
    stages: [
      { key: 'receive', name: '收案', enabled: true, days: 1 },
      { key: 'accept', name: '受理', enabled: true, days: 3 },
      { key: 'review', name: '审查', enabled: true, days: 7 },
      { key: 'prosecute', name: '起诉', enabled: true, days: 5 },
      { key: 'trial', name: '审判', enabled: false, days: 30 }
    ],
    params: [
      { key: 'criticalSteps', label: '关键步骤', type: 'select', value: 0, options: ['全部', '主要步骤'] }
    ]
  },
  {
    id: 8,
    name: '羁押期限预警',
    category: 'procedure',
    description: '嫌疑人羁押期限临近时自动预警',
    enabled: true,
    allowPersonalize: true,
    triggerCount: 18,
    stages: [
      { key: 'detention', name: '拘留', enabled: true, days: 14 },
      { key: 'arrest', name: '逮捕', enabled: true, days: 7 },
      { key: 'extend', name: '延长羁押', enabled: true, days: 30 }
    ],
    params: [
      { key: 'advance', label: '提前预警(天)', type: 'number', value: 3 }
    ]
  }
])

// 可个性化规则
const personalizableRules = computed(() => {
  return rules.value.filter(r => r.allowPersonalize && r.category === currentCategory.value).map(rule => ({
    ...rule,
    personalized: rule.personalized || false
  }))
})

// 筛选后的规则
const filteredRules = computed(() => {
  return rules.value.filter(r => r.category === currentCategory.value)
})

// 对话框状态
const dialogVisible = ref(false)
const personalDialogVisible = ref(false)
const isEdit = ref(false)

// 规则表单
const ruleForm = reactive({
  name: '',
  category: 'deadline',
  description: '',
  riskLevel: 'medium',
  allowPersonalize: true,
  docTypes: [],
  verifyMode: 'suggest',
  monitorItems: [],
  stages: [
    { key: 'stage1', name: '', enabled: true, days: 1 }
  ]
})

// 个性化表单
const personalForm = reactive({
  id: null,
  name: '',
  personalValue: null,
  params: []
})

// 切换分类
const setCategory = (cat) => {
  currentCategory.value = cat
  subCategory.value = 'dept'
}

// 显示新增对话框
const showAddDialog = () => {
  isEdit.value = false
  Object.assign(ruleForm, {
    name: '',
    category: currentCategory.value,
    description: '',
    riskLevel: 'medium',
    allowPersonalize: true,
    docTypes: [],
    verifyMode: 'suggest',
    monitorItems: [],
    stages: [{ key: 'stage1', name: '', enabled: true, days: 1 }]
  })
  dialogVisible.value = true
}

// 编辑规则
const editRule = (rule) => {
  isEdit.value = true
  Object.assign(ruleForm, {
    id: rule.id,
    name: rule.name,
    category: rule.category,
    description: rule.description,
    riskLevel: rule.riskLevel || 'medium',
    allowPersonalize: rule.allowPersonalize,
    docTypes: rule.docTypes || [],
    verifyMode: rule.verifyMode || 'suggest',
    monitorItems: rule.monitorItems || [],
    stages: rule.stages ? [...rule.stages] : [{ key: 'stage1', name: '', enabled: true, days: 1 }]
  })
  dialogVisible.value = true
}

// 确认新增/编辑规则
const confirmAddRule = () => {
  if (!ruleForm.name || !ruleForm.description) {
    ElMessage.warning('请填写完整信息')
    return
  }

  if (isEdit.value) {
    const rule = rules.value.find(r => r.id === ruleForm.id)
    if (rule) {
      Object.assign(rule, {
        name: ruleForm.name,
        description: ruleForm.description,
        riskLevel: ruleForm.riskLevel,
        allowPersonalize: ruleForm.allowPersonalize,
        docTypes: ruleForm.docTypes,
        verifyMode: ruleForm.verifyMode,
        monitorItems: ruleForm.monitorItems,
        stages: ruleForm.stages
      })
      ElMessage.success('更新成功')
    }
  } else {
    const rule = {
      id: Date.now(),
      name: ruleForm.name,
      category: ruleForm.category,
      description: ruleForm.description,
      enabled: true,
      allowPersonalize: ruleForm.allowPersonalize,
      triggerCount: 0,
      params: [],
      docTypes: ruleForm.docTypes,
      verifyMode: ruleForm.verifyMode,
      monitorItems: ruleForm.monitorItems,
      stages: ruleForm.stages
    }
    rules.value.unshift(rule)
    ElMessage.success('添加成功')
  }
  dialogVisible.value = false
}

// 切换规则启用状态
const toggleRule = (id, enabled) => {
  const rule = rules.value.find(r => r.id === id)
  if (rule) {
    rule.enabled = enabled
    ElMessage.success(enabled ? '规则已启用' : '规则已禁用')
  }
}

// 删除规则
const deleteRule = async (id) => {
  try {
    await ElMessageBox.confirm('删除后无法恢复，确认删除该规则？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    rules.value = rules.value.filter(r => r.id !== id)
    ElMessage.success('删除成功')
  } catch {}
}

// 更新参数值
const updateParam = (ruleId, paramKey, value) => {
  const rule = rules.value.find(r => r.id === ruleId)
  if (rule) {
    const param = rule.params.find(p => p.key === paramKey)
    if (param) {
      param.value = value
    }
  }
}

// 标记已修改
const markChanged = (rule) => {
  // 触发响应式更新
}

// 更新流程节点
const updateStage = (rule, stage, key, value) => {
  stage[key] = value
}

// 添加流程节点
const addStage = () => {
  ruleForm.stages.push({ key: `stage${Date.now()}`, name: '', enabled: true, days: 1 })
}

// 移除流程节点
const removeStage = (idx) => {
  ruleForm.stages.splice(idx, 1)
}

// 显示个人配置对话框
const showPersonalDialog = () => {
  if (personalizableRules.value.length === 0) {
    ElMessage.info('该分类暂无支持个性化的规则')
    return
  }
  const rule = personalizableRules.value[0]
  Object.assign(personalForm, {
    id: rule.id,
    name: rule.name,
    personalValue: rule.params[0]?.value || 0,
    params: rule.params
  })
  personalDialogVisible.value = true
}

// 编辑个人规则
const editPersonalRule = (rule) => {
  Object.assign(personalForm, {
    id: rule.id,
    name: rule.name,
    personalValue: rule.params[0]?.value || 0,
    params: rule.params
  })
  personalDialogVisible.value = true
}

// 获取部门默认值
const getDeptDefault = (form) => {
  const rule = rules.value.find(r => r.id === form.id)
  if (rule && rule.params[0]) {
    const param = rule.params[0]
    return param.type === 'select' ? param.options[param.value] : param.value
  }
  return '-'
}

// 保存个人配置
const savePersonalConfig = () => {
  const rule = rules.value.find(r => r.id === personalForm.id)
  if (rule) {
    if (rule.params[0]) {
      rule.params[0].personalValue = personalForm.personalValue
    }
    rule.personalized = true
    ElMessage.success('个人配置已保存')
  }
  personalDialogVisible.value = false
}

// 恢复默认
const resetToDept = async (rule) => {
  try {
    await ElMessageBox.confirm('确认恢复为部门默认配置？', '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    if (rule.params[0]) {
      delete rule.params[0].personalValue
    }
    rule.personalized = false
    ElMessage.success('已恢复为部门默认配置')
  } catch {}
}
</script>

<style scoped>
.rules-config-container {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

/* 说明区域 */
.intro-section {
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 16px;
  box-shadow: 0 4px 16px rgba(26, 54, 93, 0.2);
}

.intro-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.intro-icon {
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.intro-text h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.intro-text p {
  margin: 0;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.5;
}

/* 配置级别说明 */
.config-level-notice {
  margin-bottom: 16px;
}

/* 规则分类 */
.rule-categories {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.category-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  cursor: pointer;
  border: 2px solid transparent;
}

.category-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.category-item.active {
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  transform: scale(1.02);
  border-color: #1a365d;
}

.cat-icon {
  font-size: 32px;
}

.cat-name {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.cat-count {
  font-size: 12px;
  color: #909399;
}

.category-item.active .cat-name,
.category-item.active .cat-count {
  color: rgba(255, 255, 255, 0.8);
}

/* 概览视图 */
.overview-cards {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 16px;
}

.overview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.overview-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.overview-card {
  background: linear-gradient(135deg, #f8fafc 0%, #f0f4f8 100%);
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.overview-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.overview-card.deadline-card:hover {
  border-color: #409eff;
  background: linear-gradient(135deg, #ecf5ff 0%, #e6f0ff 100%);
}

.overview-card.document-card:hover {
  border-color: #67c23a;
  background: linear-gradient(135deg, #f0f9eb 0%, #e8f5e0 100%);
}

.overview-card.property-card:hover {
  border-color: #e6a23c;
  background: linear-gradient(135deg, #fdf6ec 0%, #f8ecd8 100%);
}

.overview-card.procedure-card:hover {
  border-color: #909399;
  background: linear-gradient(135deg, #f4f4f5 0%, #e8e8ec 100%);
}

.overview-card .card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e8e8ec;
}

.card-icon {
  font-size: 24px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}

.card-rules {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-height: 80px;
}

.rule-mini {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 8px;
  background: #fff;
  border-radius: 6px;
  font-size: 13px;
}

.rule-mini-name {
  color: #606266;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-footer {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e8e8ec;
  text-align: center;
}

.view-more {
  font-size: 13px;
  color: #409eff;
  font-weight: 500;
}

/* 二级分类 */
.sub-category-tabs {
  margin-bottom: 16px;
  background: #fff;
  padding: 12px 16px;
  border-radius: 8px;
}

/* 规则列表 */
.rules-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.rules-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.rules-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

/* 规则卡片 */
.rule-card {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 16px;
  border: 1px solid #ebeef5;
  transition: all 0.2s;
}

.rule-card:last-child {
  margin-bottom: 0;
}

.rule-card:hover {
  border-color: #1a365d;
  box-shadow: 0 4px 12px rgba(26, 54, 93, 0.1);
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.rule-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rule-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.rule-actions {
  display: flex;
  gap: 8px;
}

.rule-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 16px 0;
}

/* 配置区域 */
.config-section {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
}

.config-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 8px;
}

.doc-types,
.property-items {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

/* 流程节点 */
.stage-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stage-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.stage-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.stage-settings {
  display: flex;
  align-items: center;
  gap: 16px;
}

.days-label {
  font-size: 12px;
  color: #909399;
}

/* 参数配置 */
.rule-params {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
}

.param-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.param-item:not(:last-child) {
  border-bottom: 1px solid #f0f0f0;
}

.param-label {
  font-size: 14px;
  color: #606266;
}

/* 规则底部 */
.rule-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.trigger-count {
  font-size: 13px;
  color: #909399;
}

/* 个人配置模式 */
.personal-config-section {
  padding: 0 8px;
}

.rule-card.personal {
  border-left: 4px solid #e6a23c;
}

.personal-params {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.param-value {
  display: flex;
  align-items: center;
  gap: 8px;
}

.default-label {
  font-size: 12px;
  color: #f56c6c;
}

.customized-label {
  font-size: 12px;
  color: #67c23a;
}

/* 流程节点表单 */
.stage-form-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stage-form-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

@media (max-width: 768px) {
  .rule-categories {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
