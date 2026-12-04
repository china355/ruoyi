<template>
  <div class="markdown-view" v-html="html"></div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  content: {
    type: String,
    default: ''
  }
})

function escapeHtml(text) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

function renderInline(text) {
  let out = text
  out = out.replace(/`([^`]+)`/g, '<code>$1</code>')
  out = out.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
  out = out.replace(/\[([^\]]+)\]\((https?:[^)\s]+)\)/g, '<a href="$2" target="_blank" rel="noopener">$1</a>')
  return out
}

function renderMarkdown(text) {
  if (!text) {
    return ''
  }
  // 先抽出围栏代码块，避免块内内容被二次解析
  const codeBlocks = []
  let rest = text.replace(/```(\w*)\n?([\s\S]*?)```/g, (match, lang, code) => {
    const index = codeBlocks.length
    codeBlocks.push('<pre><code>' + escapeHtml(code.replace(/\n$/, '')) + '</code></pre>')
    return '\n@@CODE' + index + '@@\n'
  })
  const lines = escapeHtml(rest).split('\n')
  let html = ''
  let listOpen = false
  let orderedOpen = false
  const closeLists = () => {
    if (listOpen) {
      html += '</ul>'
      listOpen = false
    }
    if (orderedOpen) {
      html += '</ol>'
      orderedOpen = false
    }
  }
  for (const rawLine of lines) {
    const line = rawLine.trimEnd()
    const codeMatch = line.trim().match(/^@@CODE(\d+)@@$/)
    if (codeMatch) {
      closeLists()
      html += codeBlocks[Number(codeMatch[1])]
      continue
    }
    const heading = line.match(/^(#{1,3})\s+(.*)$/)
    if (heading) {
      closeLists()
      const level = heading[1].length
      html += '<h' + level + '>' + renderInline(heading[2].trim()) + '</h' + level + '>'
      continue
    }
    const ulMatch = line.match(/^\s*[-*]\s+(.*)$/)
    if (ulMatch) {
      if (!listOpen) {
        closeLists()
        html += '<ul>'
        listOpen = true
      }
      html += '<li>' + renderInline(ulMatch[1].trim()) + '</li>'
      continue
    }
    const olMatch = line.match(/^\s*\d+[.)]\s+(.*)$/)
    if (olMatch) {
      if (!orderedOpen) {
        closeLists()
        html += '<ol>'
        orderedOpen = true
      }
      html += '<li>' + renderInline(olMatch[1].trim()) + '</li>'
      continue
    }
    if (line.trim() === '') {
      closeLists()
      continue
    }
    closeLists()
    html += '<p>' + renderInline(line.trim()) + '</p>'
  }
  closeLists()
  return html
}

const html = computed(() => renderMarkdown(props.content))
</script>

<style scoped>
.markdown-view {
  line-height: 1.8;
  word-break: break-word;
}
.markdown-view :deep(h1) {
  font-size: 20px;
  margin: 12px 0 8px;
}
.markdown-view :deep(h2) {
  font-size: 18px;
  margin: 12px 0 8px;
}
.markdown-view :deep(h3) {
  font-size: 16px;
  margin: 10px 0 6px;
}
.markdown-view :deep(p) {
  margin: 6px 0;
}
.markdown-view :deep(ul),
.markdown-view :deep(ol) {
  margin: 6px 0 6px 20px;
}
.markdown-view :deep(pre) {
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
  overflow-x: auto;
  margin: 8px 0;
}
.markdown-view :deep(code) {
  font-family: Consolas, Monaco, monospace;
  font-size: 13px;
}
.markdown-view :deep(p code) {
  background: #f5f7fa;
  border-radius: 3px;
  padding: 1px 5px;
}
.markdown-view :deep(a) {
  color: #409eff;
}
</style>
