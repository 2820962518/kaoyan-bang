<template>
  <div>
    <div class="page-header">
      <h2>院校管理</h2>
      <button class="btn btn-primary" @click="showAdd = true">添加院校</button>
    </div>

    <!-- 添加/编辑弹窗 -->
    <div v-if="showAdd" class="card" style="margin-bottom: 16px">
      <h3>{{ editId ? "编辑院校" : "添加院校" }}</h3>
      <div class="form-group">
        <label>名称</label><input v-model="form.name" class="form-control" />
      </div>
      <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px">
        <div class="form-group">
          <label>省份</label
          ><input v-model="form.province" class="form-control" />
        </div>
        <div class="form-group">
          <label>城市</label><input v-model="form.city" class="form-control" />
        </div>
      </div>
      <div class="form-group">
        <label>地址</label><input v-model="form.address" class="form-control" />
      </div>
      <div class="form-group">
        <label>招生电话</label
        ><input v-model="form.contact" class="form-control" />
      </div>
      <div class="form-group">
        <label>官网</label><input v-model="form.website" class="form-control" />
      </div>
      <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px">
        <div class="form-group">
          <label>类别</label>
          <select v-model="form.type" class="form-control">
            <option value="">请选择</option>
            <option value="985/211/双一流">985/211/双一流</option>
            <option value="211/双一流">211/双一流</option>
            <option value="双一流">双一流</option>
            <option value="普通">普通</option>
          </select>
        </div>
        <div class="form-group">
          <label>分类</label>
          <select v-model="form.category" class="form-control">
            <option value="">请选择</option>
            <option value="综合类">综合类</option>
            <option value="理工类">理工类</option>
            <option value="师范类">师范类</option>
            <option value="医药类">医药类</option>
            <option value="农林类">农林类</option>
          </select>
        </div>
      </div>
      <div class="form-group">
        <label>简介</label
        ><textarea
          v-model="form.description"
          class="form-control"
          rows="3"
        ></textarea>
      </div>
      <button class="btn btn-primary" @click="submitForm">
        {{ editId ? "保存修改" : "确认添加" }}
      </button>
      <button class="btn btn-default" @click="cancelForm">取消</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>
    <div v-else class="card" style="padding: 0">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>名称</th>
            <th>省份</th>
            <th>类型</th>
            <th>分类</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in universities" :key="u.id">
            <td>{{ u.id }}</td>
            <td>{{ u.name }}</td>
            <td>{{ u.province }}</td>
            <td>{{ u.type || "-" }}</td>
            <td>{{ u.category || "-" }}</td>
            <td>
              <button class="btn btn-primary btn-small" @click="startEdit(u)">
                编辑
              </button>
              <button
                class="btn btn-danger btn-small"
                @click="handleDelete(u.id)"
              >
                删除
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from "vue";
import {
  getUniversities,
  adminAddUniversity,
  adminUpdateUniversity,
  adminDeleteUniversity,
} from "../../api";

const universities = ref([]);
const loading = ref(true);
const showAdd = ref(false);
const editId = ref(null);

const emptyForm = () => ({
  name: "",
  province: "",
  city: "",
  address: "",
  contact: "",
  website: "",
  type: "",
  category: "",
  description: "",
});
const form = reactive(emptyForm());

const load = async () => {
  loading.value = true;
  const res = await getUniversities();
  universities.value = res.data.data;
  loading.value = false;
};

const startEdit = (u) => {
  editId.value = u.id;
  showAdd.value = true;
  Object.assign(form, u);
};

const cancelForm = () => {
  showAdd.value = false;
  editId.value = null;
  Object.assign(form, emptyForm());
};

const submitForm = async () => {
  if (!form.name) return alert("请填写院校名称");
  if (editId.value) {
    await adminUpdateUniversity(editId.value, form);
  } else {
    await adminAddUniversity(form);
  }
  cancelForm();
  load();
};

const handleDelete = async (id) => {
  if (!confirm("确定删除？")) return;
  await adminDeleteUniversity(id);
  load();
};

onMounted(load);
</script>
