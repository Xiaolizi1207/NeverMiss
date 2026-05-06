<script>
	export default {
		onLaunch: function() {
			console.log('App Launch')
		},
		onShow: function() {
			console.log('App Show')
		},
		onHide: function() {
			console.log('App Hide')
		}
	}
</script>

<style lang="scss">
	@import '@/node_modules/uview-plus/theme.scss';
/* 全局变量定义 */
//移除滚动条
::-webkit-scrollbar {
  display: none;  
  width: 0 !important;  
  height: 0 !important;  
  -webkit-appearance: none;  
  background: transparent;  
}



:root {
  /* 基础色 */
  --primary: #0f172a;
  --bg-page: #f8fafc;
  --white: #ffffff;

  /* Red Scale */
  --red-50: #fef2f2;
  --red-100: #fee2e2;
  --red-200: #fecaca;
  --red-500: #ef4444;
  --red-600: #dc2626;
  --red-700: #b91c1c;

  /* Orange Scale (修复渐变缺失) */
  --orange-50: #fff7ed;
  --orange-100: #ffedd5;
  --orange-200: #fed7aa;
  --orange-400: #fb923c; /* 关键修复 */
  --orange-500: #f97316;
  --orange-600: #ea580c;
  --orange-700: #c2410c;

  /* Yellow Scale (修复渐变缺失) */
  --yellow-500: #eab308; /* 关键修复 */
  --yellow-600: #ca8a04;

  /* Green Scale */
  --green-50: #f0fdf4;
  --green-100: #dcfce7;
  --green-200: #bbf7d0;
  --green-500: #22c55e;
  --green-600: #16a34a;
  --green-700: #15803d;

  /* Emerald Scale (补充) */
  --emerald-50: #ecfdf5;
  --emerald-500: #10b981;
  --emerald-600: #059669;

  /* Cyan Scale (补充) */
  --cyan-500: #06b6d4;

  /* Blue Scale */
  --blue-50: #eff6ff;
  --blue-100: #dbeafe;
  --blue-200: #bfdbfe;
  --blue-500: #3b82f6;
  --blue-600: #2563eb;
  --blue-700: #1d4ed8;

  /* Indigo Scale */
  --indigo-50: #eef2ff;
  --indigo-500: #6366f1;
  --indigo-600: #4f46e5;

  /* Purple Scale */
  --purple-50: #faf5ff;
  --purple-100: #f3e8ff;
  --purple-200: #e9d5ff;
  --purple-500: #a855f7;
  --purple-600: #9333ea;
  --purple-700: #7e22ce;
  --purple-900: #581c87;

  /* Pink Scale */
  --pink-50: #fdf2f8;
  --pink-500: #ec4899;
  --pink-600: #db2777;

  /* Gray Scale */
  --gray-50: #f9fafb;
  --gray-100: #f3f4f6;
  --gray-200: #e5e7eb;
  --gray-400: #9ca3af;
  --gray-500: #6b7280;
  --gray-600: #4b5563;
  --gray-700: #374151;
  --gray-900: #111827;
}
/* 全局样式 */
page {
  background-color: var(--bg-page);
  font-family: system-ui, -apple-system, sans-serif;
  color: var(--gray-900);
}

view, text, image {
  box-sizing: border-box;
}
</style>