import request from '@/utils/request'

/**
 * 获取清单模板信息
 */
export function getTemplate(type) {
  return request({
    url: `/property-inventory/template/${type}`,
    method: 'get'
  })
}

/**
 * 创建空白清单
 */
export function createEmptyInventory(data) {
  return request({
    url: '/property-inventory/create',
    method: 'get',
    params: data
  })
}

/**
 * 分页查询清单
 */
export function getInventoryPage(params) {
  return request({
    url: '/property-inventory/page',
    method: 'get',
    params
  })
}

/**
 * 根据ID查询清单（含明细）
 */
export function getInventoryById(id) {
  return request({
    url: `/property-inventory/${id}`,
    method: 'get'
  })
}

/**
 * 保存清单（新建或更新）
 */
export function saveInventory(data) {
  return request({
    url: '/property-inventory/save',
    method: 'post',
    data
  })
}

/**
 * 更新清单主信息
 */
export function updateInventory(data) {
  return request({
    url: '/property-inventory/update',
    method: 'put',
    data
  })
}

/**
 * 确认清单
 */
export function confirmInventory(id) {
  return request({
    url: `/property-inventory/confirm/${id}`,
    method: 'post'
  })
}

/**
 * 归档清单
 */
export function archiveInventory(id) {
  return request({
    url: `/property-inventory/archive/${id}`,
    method: 'post'
  })
}

/**
 * 作废清单
 */
export function voidInventory(id) {
  return request({
    url: `/property-inventory/void/${id}`,
    method: 'post'
  })
}

/**
 * 删除清单
 */
export function deleteInventory(id) {
  return request({
    url: `/property-inventory/${id}`,
    method: 'delete'
  })
}

/**
 * 添加空白行
 */
export function addBlankItem(inventoryId) {
  return request({
    url: '/property-inventory/item/add',
    method: 'post',
    params: { inventoryId }
  })
}

/**
 * 批量添加空白行
 */
export function addBlankItems(inventoryId, count) {
  return request({
    url: '/property-inventory/item/add-batch',
    method: 'post',
    params: { inventoryId, count }
  })
}

/**
 * 删除明细行
 */
export function deleteItem(itemId) {
  return request({
    url: `/property-inventory/item/${itemId}`,
    method: 'delete'
  })
}

/**
 * 更新明细行
 */
export function updateItem(data) {
  return request({
    url: '/property-inventory/item',
    method: 'put',
    data
  })
}

/**
 * ========== AI智能填写接口 ==========
 */

/**
 * AI智能识别（从案件文档中提取财物信息）
 */
export function smartRecognize(data) {
  return request({
    url: '/property-inventory/ai/recognize',
    method: 'post',
    data
  })
}

/**
 * AI智能补全（根据已有信息推断缺失字段）
 */
export function smartComplete(items, inventoryType, caseType) {
  return request({
    url: '/property-inventory/ai/complete',
    method: 'post',
    data: items,
    params: { inventoryType, caseType }
  })
}

/**
 * 验证清单数据完整性
 */
export function validateInventory(items, type) {
  return request({
    url: '/property-inventory/ai/validate',
    method: 'post',
    data: items,
    params: { type }
  })
}

/**
 * 获取统计信息
 */
export function getStatistics() {
  return request({
    url: '/property-inventory/statistics',
    method: 'get'
  })
}

/**
 * 导出清单数据（JSON格式���
 */
export function exportInventory(id) {
  return request({
    url: `/property-inventory/export/${id}`,
    method: 'get'
  })
}

/**
 * 批量导出清单
 */
export function batchExport(ids) {
  return request({
    url: '/property-inventory/export/batch',
    method: 'post',
    data: ids
  })
}
