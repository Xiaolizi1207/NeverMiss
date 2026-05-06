import request from '@/utils/request';

/**
 * 获取AI洞察统计信息
 * @returns {Promise} 返回统计数据 {insights, highPriority, analyzed}
 */
export function getInsightStats() {
  return request({
    url: '/insight/stats',
    method: 'get'
  })
}

/**
 * 获取分页的洞察任务列表
 * @param {Object} query - 查询参数
 * @param {string} query.filterType - 筛选类型 (ALL/DEADLINE/TASK/URGENT/FILE/SCHEDULE)
 * @param {number} query.current - 当前页码
 * @param {number} query.size - 每页条数
 * @note userId 通过请求头自动传递，无需在查询参数中传递
 * @returns {Promise} 返回分页数据
 */
export function getInsightTasksPage(query) {
  return request({
    url: '/insight/tasks/page',
    method: 'get',
    params: query
  })
}

/**
 * 获取工作日程表数据（按月份）
 * @param {Object} params - 查询参数
 * @param {string} params.date - 日期，格式：YYYY-MM-01（用于按月查询）
 * @note userId 通过请求头自动传递，无需参数中传递
 * @returns {Promise} 返回该月份的所有任务列表
 */
export function getWorkSchedule(params) {
  return request({
    url: '/home/work/schedule',
    method: 'get',
    params: params
  })
}

/**
 * 获取今日收集的文件列表
 * @param {Object} params - 查询参数
 * @param {string} params.userId - 用户ID
 * @param {number} params.current - 当前页码
 * @param {number} params.size - 每页条数
 * @returns {Promise} 返回文件列表
 */
export function getCollectedFiles(params) {
  return request({
    url: '/home/today/file',
    method: 'get',
    params
  })
}
