import { createServer } from './traveler-app-frontend/node_modules/vite/dist/node/index.js'
import vue from './traveler-app-frontend/node_modules/@vitejs/plugin-vue/dist/index.mjs'
import path from 'path'

const root = path.resolve('traveler-app-frontend')

const server = await createServer({
  root,
  plugins: [vue.default],
  resolve: {
    alias: {
      '@': path.resolve(root, 'src')
    }
  },
  server: {
    port: 3000,
    host: true,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      }
    }
  }
})

await server.listen()
server.printUrls()
console.log('Backend API → http://127.0.0.1:8080')
