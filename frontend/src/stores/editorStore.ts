import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Character } from '../api/characterApi'
import type { Asset } from '../api/assetApi'
import type { Node, ContentBlock } from '../api/nodeApi'
import type { Choice } from '../api/choiceApi'
import { projectApi, type Project } from '../api/projectApi'

export const useEditorStore = defineStore('editor', () => {
  const currentProject = ref<Project | null>(null)
  const characters = ref<Character[]>([])
  const assets = ref<Asset[]>([])
  const nodes = ref<Node[]>([])
  const choices = ref<Choice[]>([])
  const currentNode = ref<Node | null>(null)
  const loading = ref(false)

  function setCurrentProject(project: Project | null) {
    currentProject.value = project
  }

  async function ensureCurrentProject(projectId: number): Promise<Project | null> {
    if (currentProject.value && currentProject.value.id === projectId) {
      return currentProject.value
    }
    try {
      const res = await projectApi.getProject(projectId)
      currentProject.value = res.data
      return res.data
    } catch {
      currentProject.value = null
      return null
    }
  }

  function setCharacters(chars: Character[]) {
    characters.value = chars
  }

  function setAssets(ass: Asset[]) {
    assets.value = ass
  }

  function setNodes(nds: Node[]) {
    nodes.value = nds
  }

  function setChoices(chs: Choice[]) {
    choices.value = chs
  }

  function setCurrentNode(node: Node | null) {
    currentNode.value = node
  }

  function addBlock(block: ContentBlock) {
    if (currentNode.value) {
      currentNode.value.blocks.push(block)
    }
  }

  function removeBlock(index: number) {
    if (currentNode.value) {
      currentNode.value.blocks.splice(index, 1)
    }
  }

  return {
    currentProject, characters, assets, nodes, choices, currentNode, loading,
    setCurrentProject, ensureCurrentProject,
    setCharacters, setAssets, setNodes, setChoices, setCurrentNode, addBlock, removeBlock
  }
})

