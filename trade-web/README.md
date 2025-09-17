
## Getting Started

First, run the development server:

```bash
npm run dev
# or
yarn dev
# or
pnpm dev
```

Tài liệu i18n: https://react.i18next.com/
Tài liệu Redux Toolkit: https://redux-toolkit.js.org/

Tài liệu Framework Next JS: https://nextjs.org/
Tài liệu CSS: https://tailwindcss.com/


Trong SRC:
    + hooks: Viết các hook dùng chung ở đây
    + pages: là các page , tuân theo quy tắc của next js
    + services: Gồm có cầu hình của i18n và có thể sử dụng createApi và createSlice của redux toolkit để làm các task liên quan đến API
    + store: nơi gốc , cấu hình store của Redux 
    + Utils: Nơi viết các function hay dùng, ví dụ hàm tính tổng a+b ,... Và viết type dữ liệu hoặc enum