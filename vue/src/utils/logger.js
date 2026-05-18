/**
 * 日志工具
 * 生产环境下自动禁用调试日志
 */

const isDev = import.meta.env.DEV

export const logger = {
  log: (...args) => {
    if (isDev) {
      console.log(...args)
    }
  },
  
  warn: (...args) => {
    if (isDev) {
      console.warn(...args)
    }
  },
  
  error: (...args) => {
    // 错误日志始终输出
    console.error(...args)
  },
  
  info: (...args) => {
    if (isDev) {
      console.info(...args)
    }
  },
  
  debug: (...args) => {
    if (isDev) {
      console.debug(...args)
    }
  }
}

export default logger
