const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  // 关闭eslint语法检查
  lintOnSave:false,
  transpileDependencies: true,

  //开发才能生效
  devServer:{
    proxy:{
      '/api':{
        target:"http://127.0.0.1:7070",
        changeOrigin: true,
        pathRewrite: { '^/api': "" }
      }
    }
  }
})
