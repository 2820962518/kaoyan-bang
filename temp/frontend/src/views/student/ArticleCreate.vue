<template>
  <div>
    <div class="page-header"><h2>发布文章</h2></div>
    <div class="card">
      <div class="form-group">
        <label>标题</label
        ><input
          v-model="form.title"
          class="form-control"
          placeholder="文章标题"
        />
      </div>
      <div class="form-group">
        <label>分类</label>
        <!-- 后续可以用字典来存储 -->
        <select v-model="form.category" class="form-control">
          <option value="经验分享">经验分享</option>
          <option value="资料推荐">资料推荐</option>
          <option value="政策解读">政策解读</option>
          <option value="其他">其他</option>
        </select>
      </div>
      <div class="form-group">
        <label>摘要</label
        ><input
          v-model="form.summary"
          class="form-control"
          placeholder="文章摘要(可选)"
        />
      </div>
      <div class="form-group">
        <label>正文</label
        ><textarea
          v-model="form.content"
          class="form-control"
          rows="12"
          placeholder="文章正文..."
        ></textarea>
      </div>
      <button class="btn btn-primary" @click="submit">提交发布</button>
      <button
        class="btn btn-default"
        @click="$router.back()"
        style="margin-left: 8px"
      >
        取消
      </button>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import { useRouter } from "vue-router";
import { createArticle } from "../../api";

const router = useRouter();
const user = JSON.parse(localStorage.getItem("user") || "{}");
const form = reactive({
  userId: user.id,
  title: "",
  category: "经验分享",
  summary: "",
  content: "",
});

const submit = async () => {
  if (!form.title || !form.content) return alert("请填写标题和正文");
  try {
    await createArticle(form);
    alert("发布成功，等待审核");
    router.push("/student/articles");
  } catch (e) {
    alert("发布失败");
  }
};
</script>
