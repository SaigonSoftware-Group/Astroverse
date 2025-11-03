import { createApp } from 'vue'
import '@fortawesome/fontawesome-free/css/all.min.css';
import 'quill/dist/quill.snow.css';
import '@vueup/vue-quill/dist/vue-quill.snow.css';
import { createHead } from '@vueuse/head'
import App from './App.vue'

import './style.css'
import router from './router'
import store from "./store"; // Import store

import naive from 'naive-ui'

import Toast from 'vue-toastification';
import 'vue-toastification/dist/index.css';

import { createVfm } from 'vue-final-modal'
import 'vue-final-modal/style.css'
const head = createHead()
const app = createApp(App)
// Remove VueMeta from the chain
app.use(router).use(store).use(Toast).use(naive).use(createVfm()).use(head);

store.dispatch("initializeLoginState");

app.mount('#app')




//!!
// import { createApp } from 'vue'
// import App from './App.vue'
// import './style.css'
// import router from './router'
// import store from "./store"

// const app = createApp(App).use(router).use(store)

// // Lazy load non-critical plugins
// if (window.location.pathname.includes('/admin') || window.location.pathname.includes('/author')) {
//   import('naive-ui').then(module => {
//     app.use(module.default)
//   })
// }

// // Only load toast when needed
// const loadToastification = () => import('vue-toastification').then(({ default: Toast }) => {
//   app.use(Toast)
// })

// // Load Vue Final Modal only when needed
// const loadVfm = () => import('vue-final-modal').then(({ createVfm }) => {
//   app.use(createVfm())
// })

// // Trigger these loads when user interaction suggests they'll be needed
// if (document.readyState === 'complete') {
//   setTimeout(() => {
//     loadToastification()
//     loadVfm()
//   }, 1000)
// } else {
//   window.addEventListener('load', () => {
//     setTimeout(() => {
//       loadToastification()
//       loadVfm()
//     }, 1000)
//   })
// }

// app.mount('#app')

