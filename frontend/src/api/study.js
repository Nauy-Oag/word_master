import request from './request'

/**
 * 提交学习反馈
 * @param {Object} data - { wordId: number, feedback: 0|1|2 }
 * feedback: 0=不认识, 1=模糊, 2=认识
 */
export function submitFeedback(data) {
  return request.post('/study/feedback', data)
}

/**
 * 获取学习统计
 */
export function getStudyStats() {
  return request.get('/study/stats')
}

