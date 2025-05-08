<template>
    <div class="flex mr-3 max-w-4xl flex-col w-[60%] max-md:ml-0 max-md:w-full">
      <UserInfo />

    </div>
  </template>
  
  <script>
  import UserInfo from './UserInfo.vue'

  
  export default {
    name: 'ProfileMainContent',
    components: {
      UserInfo
    }
  }
  </script>