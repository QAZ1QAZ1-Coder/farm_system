const BASE_URL = import.meta.env.VITE_BASE_URL || 'http://localhost:9090'

export function getImageUrl(path) {
  if (!path || path === 'undefined' || path === 'null') return ''

  if (path.startsWith('http://') || path.startsWith('https://')) {
    let filePath = path

    if (path.includes('/api/files/')) {
      filePath = path.substring(path.indexOf('/api/files/'))
      return BASE_URL + filePath
    }
    if (path.includes('/files/')) {
      filePath = path.substring(path.indexOf('/files/'))
      if (!filePath.startsWith('/api/')) {
        filePath = '/api' + filePath
      }
      return BASE_URL + filePath
    }

    return path
  }

  if (path.startsWith('/api/files/')) return BASE_URL + path
  if (path.startsWith('/files/')) return BASE_URL + '/api' + path

  return BASE_URL + '/api/files/preview/' + path
}

export function getAvatarUrl(avatar) {
  if (!avatar || avatar === 'undefined' || avatar === 'null') return ''
  return getImageUrl(avatar)
}

export { BASE_URL }
