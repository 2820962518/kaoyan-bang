<template>
  <div>
    <div class="page-header"><h2>发布帖子</h2></div>
    <div class="card">
      <div class="form-group"><label>标题</label><input v-model="form.title" class="form-control" placeholder="帖子标题" /></div>
      <div class="form-group"><label>内容</label><textarea v-model="form.content" class="form-control" rows="10" placeholder="帖子内容..."></textarea></div>
      <button class="btn btn-primary" @click="submit">发布</button>
      <button class="btn btn-default" @click="$router.back()" style="margin-left:8px">取消</button>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { createDiscussion } from '../../api'

const router = useRouter()
const user = JSON.parse(localStorage.getItem('user') || '{}')
const form = reactive({ userId: user.id, title: '', content: '' })

const submit = async () => {
  if (!form.title || !form.content) return alert('请填写标题和内容')
  try {
    await createDiscussion(form)
    router.push('/student/discussions')
  } catch (e) { alert('发布失败') }
}
</script>
