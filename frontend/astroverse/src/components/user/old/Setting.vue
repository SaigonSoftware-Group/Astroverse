<template>
    <div class="flex h-full p-6 bg-gray-100">
        <!-- Sidebar with Setting Options -->
        <div class="w-1/4 min-h-[500px] bg-white rounded-l-lg shadow-lg p-4">
            <!-- Sidebar Header -->
            <h3 class="text-lg font-bold text-gray-700 mb-4">Settings</h3>

            <!-- Settings Options -->
            <ul class="space-y-2">
                <!-- General Setting -->
                <li
                    @click="switchSetting('general')"
                    :class="{
                        'bg-blue-100 text-blue-600': activeSetting === 'general',
                        'text-gray-600': activeSetting !== 'general',
                    }"
                    class="cursor-pointer p-2 rounded-md hover:bg-blue-50 transition-colors duration-200"
                >
                    <i class="fas fa-cog mr-2"></i> General Setting
                </li>
                <!-- Security Setting -->
                <li
                    @click="switchSetting('security')"
                    :class="{
                        'bg-blue-100 text-blue-600': activeSetting === 'security',
                        'text-gray-600': activeSetting !== 'security',
                    }"
                    class="cursor-pointer p-2 rounded-md hover:bg-blue-50 transition-colors duration-200"
                >
                    <i class="fas fa-shield-alt mr-2"></i> Security Setting
                </li>

                <!-- Account Setting -->
                <li
                    @click="switchSetting('account')"
                    :class="{
                        'bg-blue-100 text-blue-600': activeSetting === 'account',
                        'text-gray-600': activeSetting !== 'account',
                    }"
                    class="cursor-pointer p-2 rounded-md hover:bg-blue-50 transition-colors duration-200"
                >
                    <i class="fas fa-user mr-2"></i> Account Setting
                </li>
            </ul>
        </div>

        <!-- Content Area for Selected Setting -->
        <div class="w-3/4 flex flex-col bg-white rounded-r-lg shadow-lg p-6">
            <!-- Security Setting Content -->
            <div v-if="activeSetting === 'security'" class="text-gray-700">
                <h2 class="text-xl font-bold mb-4">Security Setting</h2>
                <p>Manage your security settings here, including password changes, two-factor authentication, and more.</p>
                <!-- Additional Security Settings Content -->
            </div>

            <!-- General Setting Content -->
            <div v-else-if="activeSetting === 'general'" class="text-gray-700 flex flex-col h-full">
                <!-- Theme Setting: Light or Dark -->
                <div class="mb-4">
                    <label class="block text-gray-600 font-semibold mb-2">Theme</label>
                    <div class="flex items-center space-x-4">
                        <button
                            @click="setTheme('light')"
                            :class="{
                                'bg-blue-500 text-white': theme === 'light',
                                'bg-gray-200 text-gray-700': theme !== 'light',
                            }"
                            class="px-4 py-2 rounded-lg transition-colors duration-300"
                        >
                            Light
                        </button>
                        <button
                            @click="setTheme('dark')"
                            :class="{
                                'bg-blue-500 text-white': theme === 'dark',
                                'bg-gray-200 text-gray-700': theme !== 'dark',
                            }"
                            class="px-4 py-2 rounded-lg transition-colors duration-300"
                        >
                            Dark
                        </button>
                    </div>
                </div>

                <!-- Language Setting -->
                <div class="mb-4">
                    <label class="block text-gray-600 font-semibold mb-2">Language</label>
                    <select v-model="language" class="w-full max-w-xs p-2 border rounded-lg">
                        <option value="en">English</option>
                        <option value="es">Spanish</option>
                        <option value="fr">French</option>
                        <option value="de">German</option>
                        <option value="it">Italian</option>
                        <option value="vn">Vietnamese</option>
                        <!-- Add more languages as needed -->
                    </select>
                </div>

                <!-- Font Size Setting -->
                <div class="mb-4">
                    <label class="block text-gray-600 font-semibold mb-2">Font Size</label>
                    <input type="range" v-model="fontSize" min="12" max="24" class="w-full max-w-xs" />
                    <p class="text-gray-500 mt-2">Current Font Size: {{ fontSize }}px</p>
                </div>

                <!-- Font Family Setting -->
                <div class="mb-4">
                    <label class="block text-gray-600 font-semibold mb-2">Font Family</label>
                    <select v-model="fontFamily" class="w-full max-w-xs p-2 border rounded-lg">
                        <option value="Arial">Arial</option>
                        <option value="Verdana">Verdana</option>
                        <option value="Georgia">Georgia</option>
                        <option value="Courier New">Courier New</option>
                        <option value="Times New Roman">Times New Roman</option>
                        <!-- Add more fonts as needed -->
                    </select>
                </div>

                <!-- Save and Reset Buttons -->
                <div class="flex space-x-4 mt-auto">
                    <button @click="saveSettings" class="px-4 py-2 bg-green-500 text-white rounded-lg hover:bg-green-600 transition-colors duration-300">Save Changes</button>
                    <button @click="resetSettings" class="px-4 py-2 bg-red-500 text-white rounded-lg hover:bg-red-600 transition-colors duration-300">Reset to Default</button>
                </div>
            </div>

            <!-- Account Setting Content -->
            <div v-else-if="activeSetting === 'account'" class="text-gray-700">
                <h2 class="text-xl font-bold mb-4">Account Setting</h2>
                <p>Update your account information, manage linked accounts, and view account activity.</p>
                <!-- Additional Account Settings Content -->
            </div>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            activeSetting: "general", // Default active setting
            theme: "light", // Default theme
            language: "en", // Default language
            fontSize: 16, // Default font size
            fontFamily: "Arial", // Default font family
        };
    },
    methods: {
        // Method to switch between settings
        switchSetting(setting) {
            this.activeSetting = setting;
        },
        setTheme(theme) {
            this.theme = theme;
            // Apply theme changes (additional logic can be added here)
            document.body.className = theme === "dark" ? "dark-theme" : "light-theme";
        },
        saveSettings() {
            // Save the settings to local storage or a server if needed
            alert("Settings have been saved!");
        },
        resetSettings() {
            // Reset settings to their default values
            this.theme = "light";
            this.language = "en";
            this.fontSize = 16;
            this.fontFamily = "Arial";
            alert("Settings have been reset to default!");
        },
    },
};
</script>

<style scoped>
/* Additional styling can be added here */
</style>
