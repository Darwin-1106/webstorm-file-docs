# Zod | zod validate schema kiểm tra dữ liệu
## Kiểm tra object | z.object schema object kiểm tra
Cần `import { z } from 'zod';`
```js
const dishSchema = z.object({
  name: z.string().trim().min(1, 'Vui lòng nhập tên'),
  price: z.number().int().positive(),
});
```
## Kiểm tra và lấy lỗi | safeparse error issues lỗi
```js
const result = dishSchema.safeParse({ name: '', price: 1 });
if (!result.success) console.log(result.error.issues.map(issue => issue.message));
else console.log(result.data.name);
```
## Kiểu TypeScript từ schema | z.infer type kiểu
```ts
type Dish = z.infer<typeof dishSchema>;
```
## Email và mật khẩu | email password đăng ký
Zod 3 viết là `z.string().email()`.
```js
const accountSchema = z.object({
  email: z.email('Email không hợp lệ'),
  password: z.string().min(8, 'Mật khẩu cần ít nhất 8 ký tự'),
});
```
## Hai mật khẩu phải giống nhau | refine confirm password nhập lại mật khẩu
```js
const passwordSchema = z
  .object({ password: z.string().min(8), confirm: z.string() })
  .refine(data => data.password === data.confirm, { message: 'Mật khẩu nhập lại không khớp', path: ['confirm'] });
```
## Số từ query hoặc form | coerce number query chuỗi thành số
```js
const querySchema = z.object({
  page: z.coerce.number().int().min(1).default(1),
  limit: z.coerce.number().int().max(50).default(10),
});
```
## Không bắt buộc, giá trị cố định, mảng | optional enum array default tùy chọn
```js
const filterSchema = z.object({
  keyword: z.string().optional(),
  status: z.enum(['pending', 'done']).default('pending'),
  tags: z.array(z.string()).max(10),
});
```
## Schema để cập nhật | partial update cập nhật
```js
const updateSchema = dishSchema.partial();
```

# Axios | axios http request gọi api
## Lấy dữ liệu | get params lấy
Cần `import axios from 'axios';`
```js
const { data } = await axios.get('/api/dishes', { params: { page: 1 } });
```
## Gửi dữ liệu | post send gửi
```js
const { data } = await axios.post('/api/dishes', { name: 'Phở', price: 50000 });
```
## Tạo client dùng chung | create instance baseurl dùng chung
```js
const api = axios.create({ baseURL: '/api', timeout: 10_000, withCredentials: true });
```
## Tự gắn token | interceptor request token authorization
```js
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
```
## Bắt lỗi | isaxioserror error catch lỗi
```js
try {
  await axios.get('/api/me');
} catch (error) {
  if (axios.isAxiosError(error)) console.error(error.response?.status, error.response?.data?.message);
  else throw error;
}
```

# TanStack Query | react query usequery cache tải dữ liệu
## Tải dữ liệu | usequery fetch loading tải
Cần `import { useQuery } from '@tanstack/react-query';`
```tsx
function DishList() {
  const { data, isPending, error } = useQuery({
    queryKey: ['dishes'],
    queryFn: async (): Promise<{ id: number; name: string }[]> => {
      const response = await fetch('/api/dishes');
      if (!response.ok) throw new Error(`Lỗi ${response.status}`);
      return response.json();
    },
  });
  if (isPending) return <p>Đang tải…</p>;
  if (error) return <p role="alert">{error.message}</p>;
  return <ul>{data.map(dish => <li key={dish.id}>{dish.name}</li>)}</ul>;
}
```
## Gửi rồi tải lại danh sách | usemutation invalidatequeries thêm sửa xóa
Cần `import { useMutation, useQueryClient } from '@tanstack/react-query';`
```tsx
const queryClient = useQueryClient();
const removeDish = useMutation({
  mutationFn: (id: number) => fetch(`/api/dishes/${id}`, { method: 'DELETE' }),
  onSuccess: () => queryClient.invalidateQueries({ queryKey: ['dishes'] }),
});
```
## Cài đặt ban đầu | queryclientprovider setup cài đặt
```jsx
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';

const queryClient = new QueryClient();

export function App() {
  return <QueryClientProvider client={queryClient}><h1>Xin chào</h1></QueryClientProvider>;
}
```

# Thư viện khác | library thư viện
## React Hook Form | react hook form useform register biểu mẫu
Cần `import { useForm } from 'react-hook-form';`
```tsx
function LoginForm() {
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<{ email: string }>();
  return (
    <form onSubmit={handleSubmit(data => console.log(data.email))}>
      <input type="email" aria-label="Email" {...register('email', { required: 'Vui lòng nhập email' })} />
      {errors.email && <p role="alert">{errors.email.message}</p>}
      <button disabled={isSubmitting}>Gửi</button>
    </form>
  );
}
```
## Zustand: kho dữ liệu chung | zustand store state giỏ hàng dùng chung
Cần `import { create } from 'zustand';`
```ts
type CartStore = { items: string[]; add: (item: string) => void; clear: () => void };

const useCart = create<CartStore>(set => ({
  items: [],
  add: item => set(state => ({ items: [...state.items, item] })),
  clear: () => set({ items: [] }),
}));
```
## date-fns: định dạng ngày | date-fns format date ngày tháng năm
Cần `import { addDays, format, formatDistanceToNow } from 'date-fns';` và `import { vi } from 'date-fns/locale';`
```js
const text = format(new Date(), 'dd/MM/yyyy HH:mm');
const nextWeek = addDays(new Date(), 7);
const ago = formatDistanceToNow(new Date(2026, 0, 1), { addSuffix: true, locale: vi });
```
## Day.js: định dạng ngày | dayjs format date ngày tháng năm
Cần `import dayjs from 'dayjs';`
```js
const text = dayjs().format('DD/MM/YYYY HH:mm');
const nextMonth = dayjs().add(1, 'month').toDate();
```
## Socket.IO: phía trình duyệt | socket.io client realtime chat thời gian thực
Cần `import { io } from 'socket.io-client';`
```ts
const socket = io('http://localhost:3000');
socket.on('message', (text: string) => console.log(text));
socket.emit('message', 'Xin chào');
```
## Socket.IO: phía server | socket.io server realtime chat thời gian thực
Cần `import { Server } from 'socket.io';`
```ts
const io = new Server(3000, { cors: { origin: 'http://localhost:5173' } });
io.on('connection', socket => {
  socket.on('message', (text: string) => io.emit('message', text));
});
```
## Nodemailer: gửi email | nodemailer send email gửi thư
Cần `import nodemailer from 'nodemailer';`
```ts
const mailer = nodemailer.createTransport(process.env.SMTP_URL!);
await mailer.sendMail({ from: 'quan@example.com', to: 'an@example.com', subject: 'Đặt bàn', text: 'Đã nhận đặt bàn.' });
```

# Test | test vitest jest kiểm thử
## Một test | test expect describe viết test
```js
import { describe, expect, test } from 'vitest';

describe('tính tổng', () => {
  test('cộng hai số', () => {
    expect(1 + 2).toBe(3);
  });
});
```
## So sánh object và mảng | toequal tocontain matchers so sánh
```js
expect({ id: 1 }).toEqual({ id: 1 });
expect(['phở', 'bún']).toContain('bún');
expect([1, 2, 3]).toHaveLength(3);
```
## Phải báo lỗi | tothrow rejects error lỗi
```js
expect(() => JSON.parse('{')).toThrow();
await expect(Promise.reject(new Error('Hỏng'))).rejects.toThrow('Hỏng');
```
## Hàm giả | mock vi.fn spy hàm giả
```js
const onSave = vi.fn();
onSave('phở');
expect(onSave).toHaveBeenCalledWith('phở');
```
## Thời gian giả | fake timers date setsystemtime thời gian giả
```js
vi.useFakeTimers();
vi.setSystemTime(new Date(2026, 11, 30));
vi.advanceTimersByTime(1000);
vi.useRealTimers();
```
## Chạy trước mỗi test | beforeeach aftereach setup chuẩn bị
```js
beforeEach(() => {
  localStorage.clear();
});
```
## Cùng test với nhiều dữ liệu | test.each table nhiều trường hợp
```js
test.each([[1, 1, 2], [2, 3, 5]])('%i + %i = %i', (a, b, sum) => {
  expect(a + b).toBe(sum);
});
```
## Test component React | testing library render screen click
Cần `@testing-library/react` và `@testing-library/user-event`.
```jsx
test('bấm nút', async () => {
  const onClick = vi.fn();
  render(<button onClick={onClick}>Lưu</button>);
  await userEvent.click(screen.getByRole('button', { name: 'Lưu' }));
  expect(onClick).toHaveBeenCalledOnce();
});
```
## Test API Express | supertest request api test
Cần `import request from 'supertest';`
```js
test('GET /health', async () => {
  const response = await request(app).get('/health');
  expect(response.status).toBe(200);
  expect(response.body).toEqual({ ok: true });
});
```

# Git | git github lệnh
## Lưu thay đổi | commit add lưu
```sh
git add .
git commit -m "Thêm trang thực đơn"
```
## Đẩy lên GitHub | push origin đẩy lên
```sh
git push -u origin HEAD
```
## Lấy code mới về | pull fetch lấy về
```sh
git pull --rebase
```
## Tạo nhánh mới | branch switch create tạo nhánh
```sh
git switch -c ten-nhanh
```
## Chuyển nhánh | switch checkout đổi nhánh
```sh
git switch main
```
## Gộp nhánh | merge gộp
```sh
git switch main
git merge ten-nhanh
```
## Hủy commit cuối, giữ code | undo reset soft hủy commit
Chỉ dùng khi chưa push.
```sh
git reset --soft HEAD~1
```
## Đảo ngược một commit đã push | revert undo pushed đảo ngược
```sh
git revert MA_COMMIT
```
## Bỏ thay đổi của một file | restore discard bỏ thay đổi
Thay đổi chưa commit sẽ mất hẳn.
```sh
git restore ten-file.ts
```
## Cất tạm thay đổi | stash cất tạm
```sh
git stash -u
git stash pop
```
## Xem đã đổi gì | diff status log lịch sử xem
```sh
git status
git diff
git log --oneline -10
```
## Sửa lời nhắn commit cuối | amend message sửa commit
Chỉ dùng khi chưa push.
```sh
git commit --amend -m "Lời nhắn mới"
```
## Xóa nhánh | delete branch xóa nhánh
```sh
git branch -d ten-nhanh
git push origin --delete ten-nhanh
```
## Ngừng theo dõi một file | rm cached gitignore ngừng theo dõi .env
```sh
git rm --cached .env
```
## Tải dự án về | clone tải về
```sh
git clone https://github.com/TEN/DU-AN.git
```

# Lệnh npm | npm command lệnh cài đặt
## Tạo dự án React | vite create react tạo dự án
```sh
npm create vite@latest ten-du-an -- --template react-ts
```
## Tạo dự án Next.js | create next app tạo dự án
```sh
npx create-next-app@latest ten-du-an
```
## Cài thư viện | install add package cài
```sh
npm install zod
npm install -D vitest
```
## Gỡ và cập nhật thư viện | uninstall update outdated gỡ cập nhật
```sh
npm uninstall lodash
npm outdated
npm update
```
## Lệnh của Prisma | prisma migrate generate studio lệnh
```sh
npx prisma migrate dev --name ten-thay-doi
npx prisma generate
npx prisma studio
```
## Tìm chương trình đang chiếm cổng | port in use eaddrinuse kill cổng
Dành cho PowerShell. Thay 3000 bằng cổng của bạn.
```sh
Get-NetTCPConnection -LocalPort 3000 -State Listen | Select-Object OwningProcess
```

# File cấu hình | config json cấu hình
## tsconfig.json | tsconfig typescript config cấu hình
```json
{
  "compilerOptions": {
    "target": "ES2023",
    "module": "NodeNext",
    "strict": true,
    "noUncheckedIndexedAccess": true,
    "skipLibCheck": true,
    "outDir": "dist"
  },
  "include": ["src"]
}
```
## Script trong package.json | package scripts dev build start
```json
{
  "scripts": {
    "dev": "vite",
    "build": "tsc -b && vite build",
    "test": "vitest run",
    "lint": "eslint ."
  }
}
```
## Prettier | prettier format cấu hình
```json
{
  "singleQuote": true,
  "printWidth": 120,
  "trailingComma": "all"
}
```
## .gitignore | gitignore bỏ qua file
```txt
node_modules/
dist/
.next/
.env
.env.local
*.log
```
## .env.example | env example biến môi trường mẫu
```txt
DATABASE_URL="postgresql://USER:PASSWORD@localhost:5432/ten_db"
JWT_SECRET="thay-bang-chuoi-ngau-nhien"
PORT=3000
```
## Dockerfile cho Node | docker dockerfile container
```txt
FROM node:24-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build
USER node
EXPOSE 3000
CMD ["node", "dist/index.js"]
```
