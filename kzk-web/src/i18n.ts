import { createI18n } from 'vue-i18n'
import zh from './locales/zh-CN.json'
import ja from './locales/ja-JP.json'
import en from './locales/en-US.json'
export default createI18n({legacy:false,locale:localStorage.getItem('locale')||'zh-CN',fallbackLocale:'zh-CN',messages:{'zh-CN':zh,'ja-JP':ja,'en-US':en}})
