import DOMPurify from 'dompurify'

// 白名单允许 target="_blank"，但 DOMPurify 不会自动补 rel，
// 被净化的富文本链接可开新窗口并持有 window.opener（reverse tabnabbing）。
let hookInstalled = false
function ensureOpenerHook() {
  if (hookInstalled) return
  DOMPurify.addHook('afterSanitizeAttributes', (node) => {
    if (node.tagName === 'A' && node.getAttribute('target') === '_blank') {
      node.setAttribute('rel', 'noopener noreferrer')
    }
  })
  hookInstalled = true
}

export function sanitizeHtml(value) {
  ensureOpenerHook()
  return DOMPurify.sanitize(String(value || ''), {
    ALLOWED_TAGS: [
      'p',
      'br',
      'strong',
      'em',
      'u',
      's',
      'ul',
      'ol',
      'li',
      'h1',
      'h2',
      'h3',
      'h4',
      'h5',
      'h6',
      'blockquote',
      'pre',
      'code',
      'img',
      'a',
      'span',
      'div',
    ],
    ALLOWED_ATTR: ['href', 'src', 'alt', 'title', 'target', 'rel'],
  })
}
