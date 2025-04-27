import { createApp } from 'vue'
import '@fortawesome/fontawesome-free/css/all.min.css';
import 'quill/dist/quill.snow.css';
import '@vueup/vue-quill/dist/vue-quill.snow.css';
import App from './App.vue'
import './style.css'
import router from './router'
import store from "./store"; // Import store

import naive from 'naive-ui'

import Toast from 'vue-toastification';
import 'vue-toastification/dist/index.css';

import { createVfm } from 'vue-final-modal'
import 'vue-final-modal/style.css'

const app = createApp(App)
app.use(router).use(store).use(Toast).use(naive).use(createVfm());

store.dispatch("initializeLoginState");

app.mount('#app')

