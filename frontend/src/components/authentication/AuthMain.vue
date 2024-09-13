
<template>
    <div>
        <!-- Listen for 'switch-form' event and switch current form accordingly -->
        <LoginO2uthForm v-if="currentForm === 'oauth'" @switch-form="currentForm = $event" />
        <LoginNormalForm v-else-if="currentForm === 'normal'" @switch-form="currentForm = $event" />
        <ForgotPasswordForm v-else-if="currentForm === 'forgotPassword'" @switch-form="currentForm = $event" />
        <RegisterForm v-else-if="currentForm === 'register'" @switch-form="currentForm = $event" />
        <EmailRegisterForm v-else-if="currentForm === 'emailRegister'" @switch-form="currentForm = $event" />
    </div>
</template>

<script>
// import { ref } from "vue";
import LoginO2uthForm from './LoginO2uthForm.vue'
import LoginNormalForm from './LoginNormalForm.vue'
import ForgotPasswordForm from './ForgotPasswordForm.vue'
import RegisterForm from './RegisterForm.vue'
import EmailRegisterForm from './EmailRegisterForm.vue'

export default{
    components:{
        LoginO2uthForm,
        LoginNormalForm,
        ForgotPasswordForm,
        RegisterForm,
        EmailRegisterForm
    },
    data(){
        return{
            currentForm: 'oauth'
        }
    }
}
</script>