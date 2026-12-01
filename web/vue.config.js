// module.exports = {
//   publicPath: './',
//   devServer: {
//     proxy: {
//       '/dev-api': {  // 普通请求
//         target: 'http://192.168.65.6:8081',
//         changeOrigin: true,
//         pathRewrite: { '^/dev-api': '' }
//       },
//       '/node-api': {  // 节点请求
//         target: 'http://192.168.65.6:8081',
//         changeOrigin: true,
//         pathRewrite: { '^/node-api': '' }
//       },
//       '/dpu-api': {  // DPU 专用请求
//         target: 'http://192.168.65.6:8081',
//         changeOrigin: true,
//         pathRewrite: { '^/dpu-api': '' }
//       }
//     }
//   }
// }

module.exports = {
  publicPath: './',
  chainWebpack: config => {
    config
      .plugin('html')
      .tap(args => {
        args[0].title = '极客天成DPU裸金属管理系统'
        return args
      })
  },
  devServer: {
    port: 80, // 匹配你本地开发的 80 端口
    proxy: {
      '/dev-api': {  // 普通请求
        target: 'http://192.168.43.21:8081',  // 添加 http://
        changeOrigin: true,
        pathRewrite: { '^/dev-api': '' }
      },
      '/node-api': {  // 节点请求
        target: 'http://192.168.43.21:8081',  // 添加 http://
        changeOrigin: true,
        pathRewrite: { '^/node-api': '' }
      },
      '/dpu-api': {  // DPU 专用请求
        target: 'http://192.168.43.21:8081',  // 添加 http://
        changeOrigin: true,
        pathRewrite: { '^/dpu-api': '' }
      },
      '/ipmi': {
        target:'http://192.168.43.21:8081',
        changeOrigin: true,
        pathRewrite: { '^/ipmi': '/ipmi' }
      }
    }
  }
}