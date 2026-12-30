# Express | express server backend api node
## Khởi động server | listen app start khởi động
```js
import express from 'express';

const app = express();
app.use(express.json());
app.get('/health', (req, res) => {
  res.json({ ok: true });
});
app.listen(3000, () => console.log('http://localhost:3000'));
```
## Tách route ra file riêng | router module file riêng
```js
import { Router } from 'express';

export const dishesRouter = Router();
dishesRouter.get('/', (req, res) => {
  res.json([]);
});
// Ở app.ts: app.use('/dishes', dishesRouter);
```
## Cho web khác gọi API | cors origin chéo tên miền
Cần cài `cors`.
```js
app.use(cors({ origin: 'http://localhost:5173', credentials: true }));
```
## Ghi nhật ký mỗi request | logger middleware nhật ký
```js
app.use((req, res, next) => {
  const start = Date.now();
  res.on('finish', () => console.log(req.method, req.originalUrl, res.statusCode, `${Date.now() - start}ms`));
  next();
});
```
## Chỉ cho người đã đăng nhập | auth middleware token đăng nhập xác thực
```ts
function requireLogin(req: Request, res: Response, next: NextFunction) {
  const token = req.headers.authorization?.replace('Bearer ', '');
  if (!token) return void res.status(401).json({ message: 'Bạn chưa đăng nhập' });
  // kiểm tra token ở đây
  next();
}
```
## Xử lý lỗi chung | error handler middleware lỗi chung
Đặt sau tất cả route. Phải đủ 4 tham số.
```ts
app.use((error: Error, req: Request, res: Response, next: NextFunction) => {
  console.error(error);
  res.status(500).json({ message: 'Có lỗi ở server' });
});
```
## Không có route này | 404 not found không tìm thấy
```js
app.use((req, res) => {
  res.status(404).json({ message: 'Không tìm thấy' });
});
```
## Bọc hàm async cho Express 4 | asynchandler wrapper async bắt lỗi
```ts
const asyncHandler = (handler: (req: Request, res: Response) => Promise<unknown>) =>
  (req: Request, res: Response, next: NextFunction) => {
    handler(req, res).catch(next);
  };
```
## Route PUT hoặc PATCH | put patch update cập nhật sửa
```js
router.patch('/dishes/:id', async (req, res) => {
  const { name, price } = req.body;
  const dish = await prisma.dish.update({ where: { id: Number(req.params.id) }, data: { name, price } });
  res.json(dish);
});
```
## Route DELETE | delete remove xóa
```js
router.delete('/dishes/:id', async (req, res) => {
  await prisma.dish.delete({ where: { id: Number(req.params.id) } });
  res.sendStatus(204);
});
```
## Danh sách có phân trang | pagination query page limit phân trang
```js
router.get('/dishes', async (req, res) => {
  const page = Math.max(1, Number(req.query.page) || 1);
  const limit = Math.min(50, Number(req.query.limit) || 10);
  const [items, total] = await Promise.all([
    prisma.dish.findMany({ skip: (page - 1) * limit, take: limit }),
    prisma.dish.count(),
  ]);
  res.json({ items, total, page, pageCount: Math.ceil(total / limit) });
});
```
## Đặt cookie đăng nhập | cookie httponly secure đăng nhập
```js
app.post('/login', (req, res) => {
  res.cookie('session', 'TOKEN', { httpOnly: true, secure: true, sameSite: 'lax', maxAge: 7 * 24 * 60 * 60 * 1000 });
  res.sendStatus(204);
});
```
## Phục vụ file tĩnh | static public files ảnh file tĩnh
```js
app.use('/images', express.static('public/images', { maxAge: '7d' }));
```
## Chuyển hướng | redirect chuyển hướng
```js
app.get('/cu', (req, res) => {
  res.redirect(301, '/moi');
});
```
## Giới hạn số lần gọi | rate limit chống spam giới hạn
Cần cài `express-rate-limit`.
```js
app.use('/login', rateLimit({ windowMs: 15 * 60 * 1000, limit: 10, message: { message: 'Thử lại sau 15 phút' } }));
```
## Nhận file tải lên | multer upload file ảnh tải lên
Cần cài `multer`.
```js
const upload = multer({ dest: 'uploads/', limits: { fileSize: 5 * 1024 * 1024 } });
app.post('/upload', upload.single('image'), (req, res) => {
  res.status(201).json({ file: req.file?.filename });
});
```
## Gửi thông báo liên tục | sse server sent events stream thời gian thực
```js
app.get('/events', (req, res) => {
  res.writeHead(200, { 'Content-Type': 'text/event-stream', 'Cache-Control': 'no-cache' });
  const timer = setInterval(() => res.write(`data: ${JSON.stringify({ time: Date.now() })}\n\n`), 5000);
  req.on('close', () => clearInterval(timer));
});
```
## Tắt server an toàn | graceful shutdown sigterm tắt
```js
const server = app.listen(3000);
process.on('SIGTERM', () => {
  server.close(() => process.exit(0));
});
```

# Bảo mật | security auth bảo mật đăng nhập
## Băm và kiểm tra mật khẩu | bcrypt hash compare password mật khẩu
Cần `import bcrypt from 'bcryptjs';`
```js
const passwordHash = await bcrypt.hash('matkhau123', 12);
const isCorrect = await bcrypt.compare('matkhau123', passwordHash);
```
## Tạo và đọc JWT | jwt token sign verify đăng nhập
Cần `import jwt from 'jsonwebtoken';`. Khóa bí mật phải nằm trong biến môi trường.
```ts
const token = jwt.sign({ userId: 1 }, process.env.JWT_SECRET!, { expiresIn: '15m' });
const payload = jwt.verify(token, process.env.JWT_SECRET!);
```
## Tạo token ngẫu nhiên | random token reset password session mã ngẫu nhiên
```js
import { createHash, randomBytes } from 'node:crypto';

const token = randomBytes(32).toString('base64url');
const tokenHash = createHash('sha256').update(token).digest('hex'); // chỉ lưu mã băm vào database
```
## So sánh chuỗi bí mật | timing safe equal compare secret so sánh
```ts
import { timingSafeEqual } from 'node:crypto';

const isSameSecret = (a: string, b: string) => {
  const [left, right] = [Buffer.from(a), Buffer.from(b)];
  return left.length === right.length && timingSafeEqual(left, right);
};
```
## Kiểm tra vai trò | role admin permission phân quyền vai trò
```ts
const requireRole = (...roles: string[]) => (req: Request & { user?: { role: string } }, res: Response, next: NextFunction) => {
  if (!req.user || !roles.includes(req.user.role)) return void res.status(403).json({ message: 'Bạn không có quyền' });
  next();
};
```

# Prisma | prisma database orm cơ sở dữ liệu
## Khởi tạo | prismaclient client kết nối khởi tạo
Dùng với Prisma 6 trở về trước. Từ Prisma 7, `PrismaClient` cần thêm `adapter`.
```js
import { PrismaClient } from '@prisma/client';

export const prisma = new PrismaClient();
```
## Lấy tất cả | findmany list lấy danh sách
```js
const dishes = await prisma.dish.findMany({ orderBy: { name: 'asc' } });
```
## Lấy một theo id | findunique one id lấy một
```js
const dish = await prisma.dish.findUnique({ where: { id: 1 } });
```
## Lấy cái đầu tiên khớp | findfirst first đầu tiên
```js
const dish = await prisma.dish.findFirst({ where: { price: { lt: 50000 } } });
```
## Thêm | create insert thêm
```js
const dish = await prisma.dish.create({ data: { name: 'Phở', price: 50000 } });
```
## Thêm nhiều | createmany insert many thêm nhiều
```js
await prisma.dish.createMany({ data: [{ name: 'Phở' }, { name: 'Bún chả' }], skipDuplicates: true });
```
## Sửa | update edit sửa cập nhật
```js
const dish = await prisma.dish.update({ where: { id: 1 }, data: { price: 55000 } });
```
## Có thì sửa, chưa có thì thêm | upsert update or create
```js
await prisma.user.upsert({
  where: { email: 'an@example.com' },
  update: { name: 'An' },
  create: { email: 'an@example.com', name: 'An' },
});
```
## Xóa | delete deletemany xóa
```js
await prisma.dish.delete({ where: { id: 1 } });
await prisma.dish.deleteMany({ where: { isActive: false } });
```
## Lấy kèm bảng liên quan | include relation join kèm quan hệ
```js
const restaurant = await prisma.restaurant.findUnique({
  where: { id: 1 },
  include: { dishes: true, reviews: { take: 5, orderBy: { createdAt: 'desc' } } },
});
```
## Chỉ lấy vài cột | select fields columns chọn cột
```js
const users = await prisma.user.findMany({ select: { id: true, name: true } });
```
## Nhiều điều kiện | where and or not điều kiện lọc
```js
const dishes = await prisma.dish.findMany({
  where: {
    price: { gte: 20000, lte: 60000 },
    OR: [{ name: { contains: 'phở', mode: 'insensitive' } }, { category: 'noodle' }],
    NOT: { isActive: false },
  },
});
```
## Có trong danh sách | in list ids danh sách
```js
const dishes = await prisma.dish.findMany({ where: { id: { in: [1, 2, 3] } } });
```
## Lọc theo bảng liên quan | some every none relation filter lọc quan hệ
```js
const restaurants = await prisma.restaurant.findMany({ where: { dishes: { some: { name: 'Phở' } } } });
```
## Lọc theo khoảng ngày | date range gte lt khoảng ngày
```js
const orders = await prisma.order.findMany({
  where: { createdAt: { gte: new Date('2026-12-01'), lt: new Date('2027-01-01') } },
});
```
## Đếm | count đếm
```js
const total = await prisma.dish.count({ where: { isActive: true } });
```
## Tổng, trung bình | aggregate sum avg max tổng trung bình
```js
const { _avg, _sum } = await prisma.order.aggregate({ _avg: { total: true }, _sum: { total: true } });
```
## Thống kê theo nhóm | groupby group statistics nhóm thống kê
```js
const stats = await prisma.order.groupBy({ by: ['status'], _count: true, _sum: { total: true } });
```
## Tăng một số | increment decrement tăng giảm lượt xem
```js
await prisma.article.update({ where: { id: 1 }, data: { views: { increment: 1 } } });
```
## Thêm kèm dữ liệu con | nested create connect thêm lồng
```js
await prisma.restaurant.create({
  data: { name: 'Quán A', dishes: { create: [{ name: 'Phở', price: 50000 }] }, owner: { connect: { id: 1 } } },
});
```
## Nhiều lệnh, cùng thành công hoặc cùng hủy | transaction giao dịch
```js
await prisma.$transaction(async tx => {
  const order = await tx.order.create({ data: { userId: 1, total: 100000 } });
  await tx.payment.create({ data: { orderId: order.id, amount: 100000 } });
});
```
## Phân trang theo con trỏ | cursor pagination tải thêm con trỏ
```js
const lastId = 20;
const next = await prisma.dish.findMany({ take: 10, skip: 1, cursor: { id: lastId }, orderBy: { id: 'asc' } });
```
## Bắt lỗi trùng dữ liệu | unique constraint p2002 error trùng lỗi
```ts
try {
  await prisma.user.create({ data: { email: 'an@example.com' } });
} catch (error) {
  if ((error as { code?: string }).code === 'P2002') console.error('Email đã được dùng');
  else throw error;
}
```
## Viết SQL trực tiếp | queryraw raw sql trực tiếp
Giá trị trong `${}` được truyền an toàn, không bị chèn SQL.
```js
const keyword = '%phở%';
const dishes = await prisma.$queryRaw`SELECT id, name FROM "Dish" WHERE name ILIKE ${keyword}`;
```
## Khai báo bảng | schema model table khai báo bảng
```prisma
model Dish {
  id           Int        @id @default(autoincrement())
  name         String
  price        Int
  isActive     Boolean    @default(true)
  createdAt    DateTime   @default(now())
  updatedAt    DateTime   @updatedAt
  restaurant   Restaurant @relation(fields: [restaurantId], references: [id], onDelete: Cascade)
  restaurantId Int

  @@index([restaurantId])
}
```
## Enum và cột không bắt buộc | schema enum optional unique
```prisma
enum Role {
  USER
  ADMIN
}

model User {
  id    Int     @id @default(autoincrement())
  email String  @unique
  name  String?
  role  Role    @default(USER)
}
```

# SQL | sql query database truy vấn cơ sở dữ liệu
## Lấy dữ liệu | select from lấy
```sql
SELECT id, name, price FROM dishes;
```
## Lọc | where and or lọc điều kiện
```sql
SELECT * FROM dishes WHERE price < 50000 AND is_active = TRUE;
```
## Tìm gần đúng | like ilike search tìm kiếm
`ILIKE` không phân biệt hoa thường, chỉ có ở PostgreSQL.
```sql
SELECT * FROM dishes WHERE name ILIKE '%phở%';
```
## Sắp xếp và lấy một phần | order by limit offset sắp xếp phân trang
```sql
SELECT * FROM dishes ORDER BY price DESC LIMIT 10 OFFSET 20;
```
## Nối hai bảng | inner join nối bảng
```sql
SELECT dishes.name, restaurants.name AS restaurant
FROM dishes
JOIN restaurants ON restaurants.id = dishes.restaurant_id;
```
## Nối và giữ cả dòng không khớp | left join nối trái
```sql
SELECT restaurants.name, COUNT(reviews.id) AS review_count
FROM restaurants
LEFT JOIN reviews ON reviews.restaurant_id = restaurants.id
GROUP BY restaurants.id, restaurants.name;
```
## Gom nhóm | group by having count sum nhóm thống kê
```sql
SELECT status, COUNT(*) AS orders, SUM(total) AS revenue
FROM orders
GROUP BY status
HAVING COUNT(*) > 5;
```
## Thêm | insert into values thêm
```sql
INSERT INTO dishes (name, price) VALUES ('Phở', 50000) RETURNING id;
```
## Sửa | update set sửa cập nhật
Quên `WHERE` là sửa cả bảng.
```sql
UPDATE dishes SET price = 55000 WHERE id = 1;
```
## Xóa | delete from xóa
Quên `WHERE` là xóa cả bảng.
```sql
DELETE FROM dishes WHERE id = 1;
```
## Có thì sửa, chưa có thì thêm | upsert on conflict
```sql
INSERT INTO users (email, name) VALUES ('an@example.com', 'An')
ON CONFLICT (email) DO UPDATE SET name = EXCLUDED.name;
```
## Tạo bảng | create table primary key tạo bảng
```sql
CREATE TABLE dishes (
  id SERIAL PRIMARY KEY,
  name TEXT NOT NULL,
  price INTEGER NOT NULL CHECK (price >= 0),
  restaurant_id INTEGER NOT NULL REFERENCES restaurants (id) ON DELETE CASCADE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
```
## Thêm cột | alter table add column thêm cột
```sql
ALTER TABLE dishes ADD COLUMN description TEXT;
```
## Tạo index cho nhanh | create index tăng tốc
```sql
CREATE INDEX dishes_restaurant_id_index ON dishes (restaurant_id);
```
## Bỏ dòng trùng | distinct unique trùng
```sql
SELECT DISTINCT city FROM restaurants;
```
## Điều kiện trong câu lệnh | case when điều kiện
```sql
SELECT name, CASE WHEN price < 50000 THEN 'Rẻ' ELSE 'Đắt' END AS level FROM dishes;
```
## Doanh thu theo ngày | date trunc revenue daily theo ngày tháng
```sql
SELECT DATE_TRUNC('day', created_at) AS day, SUM(total) AS revenue
FROM orders
GROUP BY day
ORDER BY day;
```
## Giao dịch | transaction begin commit rollback giao dịch
```sql
BEGIN;
UPDATE accounts SET balance = balance - 100 WHERE id = 1;
UPDATE accounts SET balance = balance + 100 WHERE id = 2;
COMMIT;
```

# Node.js | node nodejs file hệ thống
## Đọc và ghi JSON | read write json file đọc ghi
```js
import { readFile, writeFile } from 'node:fs/promises';

const data = JSON.parse(await readFile('data.json', 'utf8'));
await writeFile('data.json', JSON.stringify(data, null, 2));
```
## Ghép đường dẫn | path join resolve đường dẫn
```js
import path from 'node:path';

const file = path.join('uploads', 'images', 'pho.jpg');
const name = path.basename(file, path.extname(file)); // pho
```
## Thư mục của file hiện tại | dirname import.meta esm thư mục
```js
const folder = import.meta.dirname;
```
## Tạo thư mục | mkdir folder tạo thư mục
```js
import { mkdir } from 'node:fs/promises';

await mkdir('uploads/images', { recursive: true });
```
## Liệt kê file trong thư mục | readdir list files liệt kê
```js
import { readdir } from 'node:fs/promises';

const files = await readdir('.', { withFileTypes: true });
for (const file of files) console.log(file.isDirectory() ? 'Thư mục' : 'File', file.name);
```
## File có tồn tại không | exists access tồn tại
```js
import { existsSync } from 'node:fs';

const hasConfig = existsSync('config.json');
```
## Xóa file | unlink rm delete file xóa
```js
import { rm } from 'node:fs/promises';

await rm('uploads/old.jpg', { force: true });
```
## Thêm vào cuối file | appendfile log ghi thêm
```js
import { appendFile } from 'node:fs/promises';

await appendFile('app.log', `${new Date().toISOString()} Khởi động\n`);
```
## Chạy lệnh | exec child process command chạy lệnh
```js
import { execFile } from 'node:child_process';
import { promisify } from 'node:util';

const { stdout } = await promisify(execFile)('node', ['--version']);
```
## Tham số khi chạy script | argv arguments parseargs tham số dòng lệnh
```js
import { parseArgs } from 'node:util';

const { values } = parseArgs({ options: { port: { type: 'string', default: '3000' } } });
```
## Hỏi trong terminal | readline input question nhập terminal
```js
import { createInterface } from 'node:readline/promises';

const terminal = createInterface({ input: process.stdin, output: process.stdout });
const name = await terminal.question('Tên của bạn? ');
terminal.close();
```
## Server không cần thư viện | http createserver server
```js
import { createServer } from 'node:http';

createServer((request, response) => {
  response.writeHead(200, { 'Content-Type': 'application/json' });
  response.end(JSON.stringify({ path: request.url }));
}).listen(3000);
```
## Đọc file lớn từng dòng | stream readline large file dòng
```js
import { open } from 'node:fs/promises';

const file = await open('big.csv');
for await (const line of file.readLines()) console.log(line);
```
## Theo dõi file thay đổi | watch file change theo dõi
```js
import { watch } from 'node:fs';

watch('src', { recursive: true }, (event, name) => console.log(event, name));
```
## Đọc file .env | dotenv loadenvfile environment biến môi trường
Không cần cài thêm thư viện, từ Node 20.12.
```js
process.loadEnvFile('.env');
```
