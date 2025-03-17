<template>
    <div>
        <LoginO2uthForm v-if="currentForm === 'oauth'" @switch-form="handleSwitchForm" @close="$emit('close')" />
        <LoginNormalForm v-else-if="currentForm === 'normal'" @switch-form="handleSwitchForm" @close="$emit('close')" />
        <ForgotPasswordForm v-else-if="currentForm === 'forgotPassword'" @switch-form="handleSwitchForm" @close="$emit('close')" />
        <RegisterForm v-else-if="currentForm === 'register'" @switch-form="handleSwitchForm" @close="$emit('close')" />
        <EmailRegisterForm v-else-if="currentForm === 'emailRegister'" @switch-form="handleSwitchForm" @close="$emit('close')" />
    </div>
</template>

<script>
// import { ref } from "vue";
import LoginO2uthForm from "./LoginO2uthForm.vue";
import LoginNormalForm from "./LoginNormalForm.vue";
import ForgotPasswordForm from "./ForgotPasswordForm.vue";
import RegisterForm from "./RegisterForm.vue";
import EmailRegisterForm from "./EmailRegisterForm.vue";

export default {
    props: {
        currentForm: {
            type: String,
            default: "oauth",
        },
    },
    components: {
        LoginO2uthForm,
        LoginNormalForm,
        ForgotPasswordForm,
        RegisterForm,
        EmailRegisterForm,
    },
    methods: {
        handleSwitchForm(form) {
            this.$emit("switch", form);
        },
    },
};
</script>
