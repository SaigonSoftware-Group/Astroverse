import { createApp } from 'vue'
import '@fortawesome/fontawesome-free/css/all.min.css';
import 'quill/dist/quill.snow.css';
import App from './App.vue'
import './style.css'
import router from './router'
const app = createApp(App)
app.use(router)
app.mount('#app')
