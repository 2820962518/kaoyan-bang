<template>
	<a-trigger v-model:popup-visible="data.visible" class="icon-select-container" trigger="focus"
		:unmount-on-close="false" :blur-to-close="false" @show="loadData" @hide="() => data.list = []">
		<a-input v-model="data.value" :placeholder="placeholder">
			<template #suffix>
				<IconApps />
			</template>
		</a-input>
		<template #content>
			<a-card title="IconFont图标选择器" :bordered="false" class="icon-select-list">
				<a-input-search v-model="data.search.value" placeholder="请输入class样式名称" />
				<a-scrollbar class="icon-grid-list">
					<a-spin class="icon-spin" :loading="data.loading" tip="正在加载...">
						<a-row :gutter="[12, 12]">
							<a-col v-for="(item, index) in data.list" :key="index" :span="4">
								<a-card @click="selectIcon(item.font_class)">
									<icon-font :type="`icon-${item.font_class}`" :size="32" />
									<span>{{ `icon-${item.font_class}` }}</span>
								</a-card>
							</a-col>
						</a-row>
					</a-spin>
				</a-scrollbar>
				<template #actions>
					<a-pagination v-model:current="data.current" :pageSize="data.pageSize" :total="data.total"
						@change="pageOnChange" />
				</template>
			</a-card>
		</template>
	</a-trigger>
</template>

<script setup>
import { computed, onMounted, reactive, watch } from "vue";
import IconFont from "@components/Icons/IconFont";
import { IconApps } from '@arco-design/web-vue/es/icon';
import api from "@request/api";
import { delay } from "@plugins/timeHelper";
const props = defineProps({
	form: {
		type: Object,
		default: {}
	},
	modelValue: {
		type: String,
		default: ""
	},
	placeholder: {
		type: String,
		default: ""
	}
});

const data = reactive({
	value: props.modelValue,
	visible: false,
	loading: false,
	search: {
		value: "",
		loading: false,
		disabled: false,
	},
	allList: [],
	list: [],
	current: 1,
	pageSize: 54,
	total: 0
});

const emit = defineEmits(["update:modelValue"]);

watch(() => data.search.value, (newVal, oldVal) => {
	if (newVal) {
		dataFilter();
	}
})

watch(() => data.value, (newVal, oldVal) => {
	if (newVal && oldVal) {
		emit("update:modelValue", data.value);
	}
})

watch(() => data.visible, (newVal, oldVal) => {
	if (newVal == false && oldVal == true) {
		data.search.value = "";
		data.list = [];
	}
})

const loadData = async () => {
	data.loading = true;
	const res = await api.public("/static/iconfont/request.json");
	data.allList = res;
	data.total = data.allList.length;
	data.loading = false;
	dataFilter();
}

const dataFilter = () => {
	// data.list = data.allList.filter(item => item.font_class.indexOf(value) > -1);
	const array = data.allList.filter(item => item.font_class.indexOf(data.search.value) > -1);
	data.list = paginate(array, data.pageSize, data.current);
}

const selectIcon = value => {
	const newVal = `icon-${value}`;
	data.value = newVal;
	data.visible = false;
	emit("update:modelValue", data.value);
}

const paginate = (array, page_size, page_number) => {
	// 计算分页开始的索引
	const start = (page_number - 1) * page_size;
	// 计算分页结束的索引
	const end = page_number * page_size;
	// 返回当前页的数据
	return array.slice(start, end);
}

const pageOnChange = current => {
	dataFilter();
}

loadData();
</script>

<style lang="less" scoped>
.icon-select-list {
	.icon-spin {
		width: 100%;
		min-height: 200px;
	}

	:deep(.arco-card-actions) {
		margin: 0;
		padding: 9px 16px;
		justify-content: center;
		border-top: 1px solid var(--color-neutral-3);
	}
}
</style>
