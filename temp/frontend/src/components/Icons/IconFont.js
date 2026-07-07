import { Icon } from "@arco-design/web-vue";

const options = {
	src: import.meta.env.VITE_ICONFONT,
	extraProps: {
		class: "ac-icon",
	},
};

const IconFont = Icon.addFromIconFontCn(options);
export default IconFont;
