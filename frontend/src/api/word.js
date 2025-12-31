import request from './request'

/**
 * 分页获取单词列表
 */
export function getWordList(params) {
  return request.get('/words', { params })
}

/**
 * 获取单词详情
 */
export function getWordDetail(id) {
  return request.get(`/words/${id}`)
}

/**
 * 获取待学习单词
 */
export function getStudyWords(count = 10) {
  return request.get('/words/study', { params: { count } })
}

/**
 * 获取待复习单词
 */
export function getReviewWords(count = 10) {
  return request.get('/words/review', { params: { count } })
}

/**
 * 获取所有分类
 */
export function getCategories() {
  return request.get('/words/categories')
}

