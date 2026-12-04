<template>
  <div class="mindmap-view">
    <el-empty v-if="!treeData.length" description="暂无导图数据" />
    <el-tree v-else :data="treeData" :props="treeProps" default-expand-all highlight-current />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 契约 MINDMAP 结构：{ root: { label, children: [{ label, children }] } }
  data: {
    type: Object,
    default: null
  }
})

const treeProps = {
  label: 'label',
  children: 'children'
}

let keySeed = 0

function convert(node) {
  if (!node) {
    return null
  }
  keySeed += 1
  return {
    id: keySeed,
    label: node.label || '未命名节点',
    children: (node.children || []).map(convert).filter(Boolean)
  }
}

const treeData = computed(() => {
  if (!props.data || !props.data.root) {
    return []
  }
  keySeed = 0
  const root = convert(props.data.root)
  return root ? [root] : []
})
</script>

<style scoped>
.mindmap-view {
  padding: 4px 0;
}
</style>
