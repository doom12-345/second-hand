# 二手书寄售平台 · 前端工程

Vue 3 + Vite + Vant 4，移动端 H5 页面。当前已完成**买家购物模块**（负责人：张慧文）。

## 一、跑起来

```bash
cd frontend
npm install        # 首次安装依赖（已配 npmmirror 镜像，约 30 秒）
npm run dev        # 启动开发服务器
```

浏览器打开 http://localhost:5173 （建议 F12 切手机模式，或把窗口拖窄到手机比例）。

> 后端必须先启动（8080 端口）。前端通过 Vite 代理把 `/api` 转发到后端，不需要改接口地址。

## 二、页面清单（买家模块）

| 路由 | 页面 | 文件 | 说明 |
|---|---|---|---|
| `/` | 首页 | `views/Home_张慧文.vue` | 分类入口 + 热门榜（Redis 缓存）+ 最新上架 |
| `/category` | 分类浏览 | `views/Category_张慧文.vue` | 左侧一级分类 / 右侧子分类筛选 + 排序 + 分页加载 |
| `/search` | 搜索筛选 | `views/Search_张慧文.vue` | 关键词 + 价格区间 + 排序（综合/价格/销量） |
| `/book/:id` | 图书详情 | `views/BookDetail_张慧文.vue` | 图片轮播、品相、瑕疵说明、加购/立即购买 |
| `/cart` | 购物车 | `views/Cart_张慧文.vue` | 勾选、改数量、侧滑删除、全选结算 |
| `/checkout` | 确认订单 | `views/Checkout_张慧文.vue` | 商品清单 + 满减/运费试算 + 应付金额 |

公共组件：`components/BookCard_张慧文.vue`（列表卡片，封面缺失自动降级为渐变色块）。

## 三、与后端的接口对应

| 页面功能 | 接口 | 后端实现 |
|---|---|---|
| 搜索/筛选/排序 | `GET /api/books` | `BuyerController_张慧文#pageBooks` |
| 热门榜 | `GET /api/books/hot` | `BuyerController_张慧文#hotBooks`（Redis 缓存 30 分钟） |
| 图书详情 | `GET /api/books/{id}` | `BuyerController_张慧文#detail` |
| 分类树 | `GET /api/categories` | `BuyerController_张慧文#categories` |
| 购物车 CRUD | `GET/POST/PUT/DELETE /api/cart` | `CartController_张慧文` |
| 结算试算 | `POST /api/cart/checkout` | `CartController_张慧文#checkout` |

接口统一返回 `{ code, message, data }`，`api/http.js` 已做拆包：页面里 `await fetchBooks(...)` 直接拿到 `data`。

## 四、待联调的部分

- **用户身份**：登录模块未完成，`api/http.js` 先用请求头 `X-User-Id`（默认 2，即 buyer01）。登录接口好后改成从 JWT 解析即可。
- **提交订单**：结算页的"提交订单"按钮目前只做提示，等订单模块提供 `POST /api/orders` 后对接。
- **封面图**：演示数据里的 `/img/book/*.jpg` 暂无真实文件，页面会自动显示渐变占位块，不影响演示。

## 五、目录结构

```
frontend/
├── index.html
├── vite.config.js          端口 5173，/api 代理到 8080
├── package.json
└── src/
    ├── main.js             入口，注册 Vant 与路由
    ├── App.vue             外层容器 + 底部 Tabbar
    ├── api/
    │   ├── http.js         axios 封装（拆包、错误提示、用户身份）
    │   └── buyer.js        买家模块接口
    ├── components/
    │   └── BookCard_张慧文.vue
    ├── router/index.js
    ├── styles/global.css
    └── views/              6 个页面
```
