<template>
  <div id="app">
     <router-view></router-view>
  </div>
</template>


<script>
export default {
  name: 'App',
  components:{
  },
  methods:{
    toMainHandler(){
      this.$router.push('/main')
    }
  }
}
</script>

<style>
*{
  margin: 0;
  padding: 0;
}
</style>
