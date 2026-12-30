# Bất đồng bộ | async promise await bất đồng bộ
## Thử lại khi lỗi | retry attempt thử lại
```ts
async function retry<T>(run: () => Promise<T>, times = 3): Promise<T> {
  for (let attempt = 1; ; attempt++) {
    try {
      return await run();
    } catch (error) {
      if (attempt >= times) throw error;
      await new Promise(resolve => setTimeout(resolve, 500 * attempt));
    }
  }
}
```
## Giới hạn thời gian chờ | timeout race quá lâu
```ts
function withTimeout<T>(promise: Promise<T>, milliseconds: number) {
  const timeout = new Promise<never>((_, reject) => setTimeout(() => reject(new Error('Quá thời gian')), milliseconds));
  return Promise.race([promise, timeout]);
}
```
## Chờ tất cả, kể cả cái bị lỗi | allSettled promise lỗi một phần
```js
const results = await Promise.allSettled([Promise.resolve(1), Promise.reject(new Error('Lỗi'))]);
for (const result of results) {
  if (result.status === 'fulfilled') console.log(result.value);
  else console.error(result.reason);
}
```
## Lấy kết quả nhanh nhất | promise any race nhanh nhất
```js
const fastest = await Promise.any([Promise.resolve('a'), Promise.resolve('b')]); // a
```
## Chạy lần lượt từng cái | sequential series for await tuần tự lần lượt
```js
for (const id of [1, 2, 3]) {
  await Promise.resolve(id); // thay bằng việc cần làm
}
```
## Chạy song song có giới hạn | concurrency limit pool giới hạn cùng lúc
```ts
async function mapLimit<T, R>(items: T[], limit: number, run: (item: T) => Promise<R>) {
  const results: R[] = [];
  let next = 0;
  const worker = async () => {
    while (next < items.length) {
      const index = next++;
      results[index] = await run(items[index]);
    }
  };
  await Promise.all(Array.from({ length: limit }, worker));
  return results;
}
```
## Tự tạo Promise | new promise resolve reject tạo
```ts
const promise = new Promise<string>((resolve, reject) => {
  const isOk = true;
  if (isOk) resolve('Xong');
  else reject(new Error('Hỏng'));
});
```
## Hủy việc đang chạy | abortcontroller cancel hủy
```js
const controller = new AbortController();
controller.signal.addEventListener('abort', () => console.log('Đã hủy'));
controller.abort();
```
## Hỏi lại định kỳ đến khi xong | polling status kiểm tra trạng thái định kỳ
```ts
async function waitUntil(isDone: () => Promise<boolean>, interval = 2000) {
  while (!(await isDone())) await new Promise(resolve => setTimeout(resolve, interval));
}
```
## Dùng then và catch | then catch finally promise
```js
Promise.resolve('dữ liệu')
  .then(data => console.log(data))
  .catch(error => console.error(error))
  .finally(() => console.log('Xong'));
```
## Chạy async ngay lập tức | iife async main chạy ngay
```js
(async () => {
  console.log('Bắt đầu');
})();
```

# Xử lý lỗi | error exception lỗi
## Lỗi tự tạo | custom error class lỗi riêng
```ts
class NotFoundError extends Error {
  constructor(readonly resource: string) {
    super(`Không tìm thấy ${resource}`);
    this.name = 'NotFoundError';
  }
}
```
## Phân biệt loại lỗi | instanceof error catch loại lỗi
```js
try {
  JSON.parse('{');
} catch (error) {
  if (error instanceof SyntaxError) console.error('JSON sai');
  else throw error;
}
```
## Giữ lỗi gốc | error cause nguyên nhân gốc
```js
try {
  JSON.parse('{');
} catch (error) {
  console.error(new Error('Không đọc được cấu hình', { cause: error }));
}
```
## Lấy câu báo lỗi an toàn | error message unknown lấy thông báo
```ts
const getMessage = (error: unknown) => error instanceof Error ? error.message : String(error);
```
## Trả về kết quả thay vì ném lỗi | result ok error kết quả
```ts
type Result<T> = { ok: true; value: T } | { ok: false; error: string };

function parseAge(text: string): Result<number> {
  const age = Number(text);
  return Number.isInteger(age) && age > 0 ? { ok: true, value: age } : { ok: false, error: 'Tuổi không hợp lệ' };
}
```
## Bắt lỗi toàn trang | global error unhandledrejection window lỗi chung
```js
window.addEventListener('error', event => console.error(event.message));
window.addEventListener('unhandledrejection', event => console.error(event.reason));
```
## Dừng nếu thiếu dữ liệu | assert throw required bắt buộc
```ts
function assert(condition: unknown, message: string): asserts condition {
  if (!condition) throw new Error(message);
}
```

# Class nâng cao | class oop hướng đối tượng lớp
## Kế thừa | extends super inheritance kế thừa
```ts
class Animal {
  constructor(readonly name: string) {}
  speak() {
    return `${this.name} kêu`;
  }
}

class Dog extends Animal {
  override speak() {
    return `${super.speak()} gâu gâu`;
  }
}
```
## Trường riêng tư | private field # riêng tư ẩn
```ts
class Account {
  #balance = 0;

  deposit(amount: number) {
    this.#balance += amount;
    return this.#balance;
  }
}
```
## Getter và setter | get set thuộc tính tính toán
```ts
class Product {
  #price = 0;

  get price() {
    return this.#price;
  }

  set price(value: number) {
    if (value < 0) throw new Error('Giá phải lớn hơn 0');
    this.#price = value;
  }
}
```
## Phương thức tĩnh | static factory tĩnh
```ts
class Point {
  constructor(readonly x: number, readonly y: number) {}

  static origin() {
    return new Point(0, 0);
  }
}
```
## Lớp trừu tượng | abstract trừu tượng
```ts
abstract class Shape {
  abstract area(): number;
}

class Square extends Shape {
  constructor(private readonly side: number) {
    super();
  }

  area() {
    return this.side ** 2;
  }
}
```
## Làm theo interface | implements interface triển khai
```ts
interface Logger {
  log(message: string): void;
}

class ConsoleLogger implements Logger {
  log(message: string) {
    console.log(message);
  }
}
```
## Phát và nghe sự kiện | event emitter observer pubsub sự kiện
```ts
class Emitter<T> {
  #listeners = new Set<(value: T) => void>();

  subscribe(listener: (value: T) => void) {
    this.#listeners.add(listener);
    return () => this.#listeners.delete(listener);
  }

  emit(value: T) {
    for (const listener of this.#listeners) listener(value);
  }
}
```

# TypeScript | typescript type kiểu
## Một trong nhiều kiểu | union kiểu hoặc
```ts
type Id = string | number;
```
## Chỉ nhận vài giá trị | literal union enum giá trị cố định
```ts
type Status = 'pending' | 'shipping' | 'done';
```
## Danh sách giá trị và kiểu cùng lúc | as const enum values tuple hằng
```ts
const STATUSES = ['pending', 'shipping', 'done'] as const;
type Status = (typeof STATUSES)[number];
```
## Enum | enum liệt kê
```ts
enum Role {
  Admin = 'admin',
  User = 'user',
}
```
## Trường không bắt buộc, chỉ đọc | optional readonly tùy chọn chỉ đọc
```ts
type Post = {
  readonly id: number;
  title: string;
  description?: string;
};
```
## Kiểu mảng | array type mảng kiểu
```ts
type Tags = string[];
type Users = { id: number; name: string }[];
```
## Kiểu hàm | function type kiểu hàm
```ts
type OnSelect = (id: number, isActive?: boolean) => void;
```
## Object với key bất kỳ | record index signature dictionary từ điển
```ts
type Prices = Record<string, number>;
```
## Mọi trường đều tùy chọn | partial update cập nhật một phần
```ts
type User = { id: number; name: string; email: string };
type UserUpdate = Partial<Omit<User, 'id'>>;
```
## Lấy vài trường của kiểu khác | pick chọn trường
```ts
type User = { id: number; name: string; password: string };
type UserSummary = Pick<User, 'id' | 'name'>;
```
## Bỏ vài trường của kiểu khác | omit bỏ trường
```ts
type User = { id: number; name: string; password: string };
type PublicUser = Omit<User, 'password'>;
```
## Bắt buộc mọi trường | required bắt buộc
```ts
type Options = { size?: number; color?: string };
type FullOptions = Required<Options>;
```
## Gộp hai kiểu | intersection extends gộp kết hợp kiểu
```ts
type WithDates = { createdAt: Date; updatedAt: Date };
type User = { id: number; name: string } & WithDates;
```
## Mở rộng interface | interface extends mở rộng
```ts
interface Person {
  name: string;
}

interface Employee extends Person {
  salary: number;
}
```
## Kiểu trả về của một hàm | returntype awaited kiểu trả về
```ts
async function getUser() {
  return { id: 1, name: 'An' };
}
type User = Awaited<ReturnType<typeof getUser>>;
```
## Kiểu tham số của một hàm | parameters kiểu tham số
```ts
function createUser(name: string, age: number) {
  return { name, age };
}
type CreateUserArgs = Parameters<typeof createUser>;
```
## Các key của một kiểu | keyof key kiểu
```ts
type User = { id: number; name: string };
type UserKey = keyof User;
```
## Kiểu lấy từ một biến | typeof variable kiểu của biến
```ts
const settings = { theme: 'dark', size: 14 };
type Settings = typeof settings;
```
## Hàm generic | generic t hàm kiểu chung
```ts
function first<T>(items: T[]): T | undefined {
  return items[0];
}
```
## Generic có điều kiện | generic extends constraint ràng buộc
```ts
function findById<T extends { id: number }>(items: T[], id: number) {
  return items.find(item => item.id === id);
}
```
## Lấy giá trị theo key an toàn | generic keyof get property
```ts
function getValue<T, K extends keyof T>(object: T, key: K): T[K] {
  return object[key];
}
```
## Kiểu trả về của API | api response generic interface dữ liệu
```ts
type ApiResponse<T> = {
  data: T;
  message?: string;
  meta?: { page: number; total: number };
};
```
## Phân biệt các dạng dữ liệu | discriminated union state trạng thái tải
```ts
type State =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'success'; data: string[] };

function describe(state: State) {
  switch (state.status) {
    case 'loading': return 'Đang tải';
    case 'error': return state.message;
    case 'success': return `${state.data.length} mục`;
  }
}
```
## Hàm kiểm tra kiểu | type guard is predicate kiểm tra kiểu
```ts
type User = { id: number; name: string };

function isUser(value: unknown): value is User {
  return typeof value === 'object' && value !== null && 'id' in value && 'name' in value;
}
```
## Báo lỗi nếu quên một trường hợp | never exhaustive check switch đủ trường hợp
```ts
type Shape = 'circle' | 'square';

function sides(shape: Shape) {
  switch (shape) {
    case 'circle': return 0;
    case 'square': return 4;
    default: {
      const missing: never = shape;
      throw new Error(`Chưa xử lý ${missing}`);
    }
  }
}
```
## Dữ liệu chưa rõ kiểu | unknown any safe chưa biết kiểu
```ts
function print(value: unknown) {
  if (typeof value === 'string') console.log(value.toUpperCase());
  else if (Array.isArray(value)) console.log(value.length);
}
```
## Kiểm tra kiểu mà giữ giá trị cụ thể | satisfies kiểm tra kiểu
```ts
const colors = {
  primary: '#ff0000',
  space: 8,
} satisfies Record<string, string | number>;
```
## Bỏ null khỏi kiểu | nonnullable null undefined bỏ
```ts
type City = string | null | undefined;
type RealCity = NonNullable<City>;
```
## Tuple | tuple cặp giá trị cố định
```ts
type Point = [x: number, y: number];
const start: Point = [0, 10];
```
## Kiểu ghép từ chuỗi | template literal type ghép chuỗi
```ts
type Size = 'sm' | 'lg';
type ButtonClass = `btn-${Size}`;
```
## Đổi mọi trường của kiểu | mapped type đổi trường
```ts
type User = { id: number; name: string };
type Errors = { [K in keyof User]?: string };
```
## Lấy kiểu bên trong | infer conditional type phần tử
```ts
type ItemOf<T> = T extends (infer Item)[] ? Item : never;
type Name = ItemOf<string[]>;
```
## Thêm kiểu cho window | declare global window khai báo
```ts
declare global {
  interface Window {
    appVersion?: string;
  }
}
export {};
```

# Import và export | import export module nhập xuất
## Export mặc định | export default mặc định
```js
export default function main() {}
// Ở file khác: import main from './main';
```
## Chỉ import kiểu | import type kiểu
```ts
export type User = { id: number };
// Ở file khác: import type { User } from './types';
```
## Tải module khi cần | dynamic import lazy tải khi cần
```js
const { default: path } = await import('node:path');
```
## Export lại từ một chỗ | barrel index export from gom
```js
// index.ts
// export * from './users';
// export { login } from './auth';
export {};
```
