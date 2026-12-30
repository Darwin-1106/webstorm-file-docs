# Xử lý mảng | array list mảng danh sách
## Phần tử cuối | last element at cuối
```js
const last = [1, 2, 3].at(-1); // 3
```
## Lấy vài phần tử đầu | first take slice top đầu
```js
const top = [9, 8, 7, 6].slice(0, 3); // 9,8,7
```
## Chèn vào giữa | insert splice toSpliced vị trí chèn
```js
const inserted = ['a', 'c'].toSpliced(1, 0, 'b'); // a,b,c
```
## Xóa theo vị trí | remove index splice toSpliced xóa
```js
const index = 1;
const removed = ['a', 'b', 'c'].toSpliced(index, 1); // a,c
```
## Sửa theo vị trí | update index with sửa
```js
const changed = ['a', 'b', 'c'].with(1, 'x'); // a,x,c
```
## Tìm vị trí | findIndex indexOf vị trí
```js
const index = [{ id: 5 }, { id: 8 }].findIndex(item => item.id === 8); // 1
```
## Đảo ngược thứ tự | reverse toReversed đảo ngược
```js
const reversed = [1, 2, 3].toReversed(); // 3,2,1
```
## Trộn ngẫu nhiên | shuffle random trộn xáo
```js
const cards = [1, 2, 3, 4, 5];
for (let i = cards.length - 1; i > 0; i--) {
  const j = Math.floor(Math.random() * (i + 1));
  [cards[i], cards[j]] = [cards[j], cards[i]];
}
```
## Lấy ngẫu nhiên một phần tử | random item pick ngẫu nhiên chọn
```js
const dishes = ['Phở', 'Bún chả', 'Bánh mì'];
const dish = dishes[Math.floor(Math.random() * dishes.length)];
```
## Chia thành nhóm nhỏ | chunk split groups chia nhóm hàng
```js
const items = [1, 2, 3, 4, 5];
const size = 2;
const chunks = Array.from({ length: Math.ceil(items.length / size) }, (_, i) => items.slice(i * size, (i + 1) * size));
```
## Nối nhiều mảng | concat merge spread gộp nối
```js
const all = [...[1, 2], ...[3, 4]]; // 1,2,3,4
```
## Làm phẳng | flat flatMap nested lồng nhau
```js
const flat = [[1, 2], [3]].flat(); // 1,2,3
const tags = [{ tags: ['a', 'b'] }, { tags: ['c'] }].flatMap(post => post.tags); // a,b,c
```
## Phần chung của hai mảng | intersection common giao chung
```js
const common = [1, 2, 3].filter(item => [2, 3, 4].includes(item)); // 2,3
```
## Có ở mảng này, không có ở mảng kia | difference hiệu khác nhau
```js
const onlyFirst = [1, 2, 3].filter(item => ![2, 3, 4].includes(item)); // 1
```
## Đếm mỗi loại có bao nhiêu | count by frequency đếm thống kê
```js
const votes = ['phở', 'bún', 'phở'];
const counts = new Map();
for (const vote of votes) counts.set(vote, (counts.get(vote) ?? 0) + 1);
```
## Mảng thành object theo id | index by id lookup dictionary tra cứu
```js
const users = [{ id: 1, name: 'An' }, { id: 2, name: 'Bình' }];
const byId = new Map(users.map(user => [user.id, user]));
const name = byId.get(2)?.name; // Bình
```
## Bỏ giá trị rỗng | remove empty null undefined falsy filter boolean rỗng
```js
const clean = ['a', '', null, 'b', undefined].filter(Boolean); // a,b
```
## Bỏ trùng theo id | unique by key duplicate object trùng
```js
const users = [{ id: 1, name: 'An' }, { id: 1, name: 'An' }, { id: 2, name: 'Bình' }];
const unique = [...new Map(users.map(user => [user.id, user])).values()];
```
## Sắp xếp theo nhiều điều kiện | sort multiple fields nhiều trường
Điều kiện sau chỉ dùng khi điều kiện trước bằng nhau.
```js
const users = [{ name: 'Bình', age: 20 }, { name: 'An', age: 20 }, { name: 'Chi', age: 18 }];
const sorted = users.toSorted((a, b) => a.age - b.age || a.name.localeCompare(b.name, 'vi'));
const names = sorted.map(user => user.name); // Chi,An,Bình
```
## Chia làm hai nhóm | partition split condition chia đôi
```js
const scores = [8, 3, 6];
const passed = scores.filter(score => score >= 5); // 8,6
const failed = scores.filter(score => score < 5); // 3
```
## Di chuyển phần tử | move reorder drag thay đổi thứ tự
```js
const items = ['a', 'b', 'c'];
const [moved] = items.splice(0, 1);
items.splice(2, 0, moved);
```
## Bật tắt một phần tử | toggle select chọn bỏ chọn
```js
const selected = [1, 2, 3];
const id = 2;
const next = selected.includes(id) ? selected.filter(item => item !== id) : [...selected, id]; // 1,3
```
## Object có giá trị lớn nhất | max by object lớn nhất đắt nhất
```js
const dishes = [{ name: 'Phở', price: 50000 }, { name: 'Bún chả', price: 60000 }];
const expensive = dishes.reduce((best, dish) => dish.price > best.price ? dish : best);
const name = expensive.name; // Bún chả
```
## Bảng hai chiều | matrix 2d grid ma trận bảng
```js
const rows = 3;
const columns = 4;
const grid = Array.from({ length: rows }, () => Array(columns).fill(0));
```
## Danh sách phẳng thành cây | tree nested parent children cây danh mục
```ts
const categories = [{ id: 1, parentId: 0 }, { id: 2, parentId: 1 }, { id: 3, parentId: 1 }];
const buildTree = (parentId = 0): object[] =>
  categories.filter(item => item.parentId === parentId).map(item => ({ ...item, children: buildTree(item.id) }));
const tree = buildTree();
```
## Tổng theo nhóm | sum by group tổng nhóm thống kê doanh thu
```js
const orders = [{ day: 'T2', total: 10 }, { day: 'T3', total: 5 }, { day: 'T2', total: 7 }];
const totals = new Map();
for (const order of orders) totals.set(order.day, (totals.get(order.day) ?? 0) + order.total);
```
## Dừng vòng lặp sớm | break continue dừng bỏ qua
`forEach` không dừng được, nên dùng `for...of`.
```js
for (const number of [1, 2, 3, 4]) {
  if (number === 2) continue;
  if (number === 4) break;
  console.log(number);
}
```

# Map và Set | map set collection
## Tạo và dùng Map | map get set has key value
```js
const stock = new Map([['phở', 10], ['bún', 5]]);
stock.set('phở', 9);
const left = stock.get('phở'); // 9
const hasBun = stock.has('bún'); // true
```
## Duyệt Map | loop map entries duyệt
```js
for (const [name, count] of new Map([['phở', 10]])) {
  console.log(name, count);
}
```
## Tạo và dùng Set | set add has delete duy nhất
```js
const tags = new Set(['mới']);
tags.add('hot');
tags.delete('mới');
const isHot = tags.has('hot'); // true
```
## Map thành object | map to object fromEntries chuyển đổi
```js
const object = Object.fromEntries(new Map([['a', 1], ['b', 2]]));
```
## Hợp, giao, hiệu của Set | union intersection difference tập hợp
```js
const a = new Set([1, 2]);
const b = new Set([2, 3]);
const union = [...a.union(b)]; // 1,2,3
const both = [...a.intersection(b)]; // 2
```
## Sắp xếp Map | sort map sắp xếp
```js
const counts = new Map([['a', 1], ['b', 5]]);
const sorted = [...counts].toSorted((x, y) => y[1] - x[1]);
```

# Xử lý object | object đối tượng
## Kiểm tra object rỗng | empty object rỗng trống
```js
const isEmpty = Object.keys({}).length === 0; // true
```
## Kiểm tra có key không | has key in hasOwn tồn tại
```js
const hasName = Object.hasOwn({ name: 'An' }, 'name'); // true
```
## Lọc các trường | filter object remove undefined lọc bỏ rỗng
```js
const filters = { keyword: 'phở', city: '', page: 1 };
const used = Object.fromEntries(Object.entries(filters).filter(([, value]) => value !== ''));
```
## Đổi mọi giá trị | map object values đổi
```js
const prices = { pho: 50, bun: 60 };
const doubled = Object.fromEntries(Object.entries(prices).map(([key, value]) => [key, value * 2]));
```
## Key lấy từ biến | dynamic key computed property key động
```js
const field = 'email';
const errors = { [field]: 'Không hợp lệ' };
```
## Sửa giá trị lồng bên trong | nested update immutable lồng nhau state
```js
const user = { name: 'An', address: { city: 'Hà Nội', street: 'Hàng Bông' } };
const moved = { ...user, address: { ...user.address, city: 'Huế' } };
```
## Chỉ thêm trường khi có điều kiện | conditional property điều kiện thêm
```js
const isAdmin = true;
const user = { name: 'An', ...(isAdmin && { role: 'admin' }) };
```
## Không cho sửa | freeze constant hằng khóa
```js
const CONFIG = Object.freeze({ pageSize: 10 });
```
## So sánh hai object | compare equal deep so sánh
Chỉ đúng với dữ liệu đơn giản có các key cùng thứ tự.
```js
const isEqual = JSON.stringify({ a: 1 }) === JSON.stringify({ a: 1 }); // true
```
## Sắp xếp theo key | sort keys sắp xếp
```js
const sorted = Object.fromEntries(Object.entries({ b: 1, a: 2 }).toSorted(([x], [y]) => x.localeCompare(y)));
const keys = Object.keys(sorted); // a,b
```
## Đổi tên trường | rename key đổi tên
```js
const { full_name: fullName, ...rest } = { full_name: 'An', age: 20 };
const user = { fullName, ...rest };
```
## In JSON dễ đọc | pretty print json indent format thụt lề
```js
const text = JSON.stringify({ id: 1, tags: ['a'] }, null, 2);
```
## Đọc JSON có thể hỏng | parse json safe try catch lỗi
```js
let settings = { theme: 'light' };
try {
  settings = JSON.parse('không phải json');
} catch {
  console.warn('JSON hỏng, dùng mặc định');
}
```

# Hàm hữu ích | function helper hàm
## Giá trị mặc định cho tham số | default parameter mặc định
```js
function greet(name = 'bạn') {
  return `Xin chào ${name}`;
}
```
## Nhận nhiều tham số | rest parameters spread nhiều tham số
```ts
function sum(...numbers: number[]) {
  return numbers.reduce((total, number) => total + number, 0);
}
```
## Tham số là object | options object destructuring tùy chọn
```ts
function createUser({ name, role = 'user' }: { name: string; role?: string }) {
  return { name, role };
}
```
## Debounce: chờ ngừng gọi mới chạy | debounce tìm kiếm gõ xong
```ts
function debounce<T extends unknown[]>(run: (...args: T) => void, wait = 300) {
  let timer: ReturnType<typeof setTimeout>;
  return (...args: T) => {
    clearTimeout(timer);
    timer = setTimeout(() => run(...args), wait);
  };
}
```
## Throttle: tối đa một lần mỗi khoảng | throttle scroll giới hạn
```ts
function throttle<T extends unknown[]>(run: (...args: T) => void, wait = 200) {
  let last = 0;
  return (...args: T) => {
    if (Date.now() - last < wait) return;
    last = Date.now();
    run(...args);
  };
}
```
## Nhớ kết quả đã tính | memoize cache nhớ kết quả
```ts
function memoize<K, V>(compute: (key: K) => V) {
  const cache = new Map<K, V>();
  return (key: K) => {
    if (!cache.has(key)) cache.set(key, compute(key));
    return cache.get(key) as V;
  };
}
```
## Chỉ chạy một lần | once một lần
```ts
function once<T>(run: () => T) {
  let result: { value: T } | undefined;
  return () => (result ??= { value: run() }).value;
}
```
## Closure: biến riêng của hàm | closure counter private đếm
```js
function createCounter() {
  let count = 0;
  return () => ++count;
}
```
## Đệ quy | recursion recursive đệ quy
```ts
function countDown(n: number) {
  if (n < 0) return;
  console.log(n);
  countDown(n - 1);
}
```
## Nhận hàm làm tham số | callback higher order hàm gọi lại
```ts
function repeat(times: number, run: (index: number) => void) {
  for (let i = 0; i < times; i++) run(i);
}
```
## Trả về hàm | currying higher order hàm trả hàm
```ts
const multiplyBy = (factor: number) => (value: number) => value * factor;
```
## Generator | generator yield sinh dãy
```js
function* ids() {
  let id = 1;
  while (true) yield id++;
}
```
## Thoát sớm thay vì if lồng nhau | early return guard clause thoát sớm
```ts
function getDiscount(user?: { isActive: boolean; orders: number }) {
  if (!user) return 0;
  if (!user.isActive) return 0;
  return user.orders > 10 ? 20 : 5;
}
```
## Bảng tra thay cho switch | lookup table map object thay switch
```js
const STATUS_TEXT = { pending: 'Chờ duyệt', shipping: 'Đang giao', done: 'Đã giao' };
const status = 'shipping';
const text = STATUS_TEXT[status]; // Đang giao
```

# Thuật toán | algorithm thuật toán phỏng vấn
## Tìm kiếm nhị phân | binary search nhị phân
Mảng phải được sắp xếp tăng dần.
```ts
function binarySearch(items: number[], target: number) {
  let low = 0;
  let high = items.length - 1;
  while (low <= high) {
    const middle = (low + high) >> 1;
    if (items[middle] === target) return middle;
    if (items[middle] < target) low = middle + 1;
    else high = middle - 1;
  }
  return -1;
}
```
## Fibonacci | fibonacci dãy số
```ts
function fibonacci(n: number) {
  let [a, b] = [0, 1];
  for (let i = 0; i < n; i++) [a, b] = [b, a + b];
  return a;
}
```
## Sắp xếp nổi bọt | bubble sort nổi bọt
```ts
function bubbleSort(items: number[]) {
  const result = [...items];
  for (let end = result.length - 1; end > 0; end--) {
    for (let i = 0; i < end; i++) {
      if (result[i] > result[i + 1]) [result[i], result[i + 1]] = [result[i + 1], result[i]];
    }
  }
  return result;
}
```
## Sắp xếp nhanh | quick sort sắp xếp nhanh
```ts
function quickSort(items: number[]): number[] {
  if (items.length < 2) return items;
  const [pivot, ...rest] = items;
  return [...quickSort(rest.filter(item => item < pivot)), pivot, ...quickSort(rest.filter(item => item >= pivot))];
}
```
## Hai số có tổng cho trước | two sum hai số tổng
```ts
function twoSum(numbers: number[], target: number) {
  const seen = new Map<number, number>();
  for (const [index, number] of numbers.entries()) {
    const other = seen.get(target - number);
    if (other !== undefined) return [other, index];
    seen.set(number, index);
  }
  return null;
}
```
## Chuỗi đối xứng | palindrome đối xứng
```ts
function isPalindrome(text: string) {
  const clean = text.toLowerCase().replace(/[^\p{L}\d]/gu, '');
  return clean === [...clean].reverse().join('');
}
```
## Hai từ cùng chữ cái | anagram đảo chữ
```ts
const letters = (word: string) => [...word.toLowerCase()].sort().join('');
const isAnagram = letters('listen') === letters('silent'); // true
```
## Ngăn xếp và hàng đợi | stack queue push pop shift ngăn xếp hàng đợi
```js
const stack = [1, 2];
stack.push(3);
const top = stack.pop(); // 3
const queue = [1, 2];
queue.push(3);
const first = queue.shift(); // 1
```
## Duyệt theo chiều rộng | bfs breadth first graph đồ thị
```ts
function bfs(graph: Record<string, string[]>, start: string) {
  const visited = new Set([start]);
  for (const node of visited) for (const next of graph[node] ?? []) visited.add(next);
  return [...visited];
}
```
## Duyệt theo chiều sâu | dfs depth first graph cây đồ thị
```ts
function dfs(graph: Record<string, string[]>, node: string, visited = new Set<string>()) {
  if (visited.has(node)) return visited;
  visited.add(node);
  for (const next of graph[node] ?? []) dfs(graph, next, visited);
  return visited;
}
```
## Ngoặc có đúng cặp không | valid parentheses brackets dấu ngoặc
```ts
function isBalanced(text: string) {
  const pairs = new Map([[')', '('], [']', '['], ['}', '{']]);
  const stack: string[] = [];
  for (const letter of text) {
    if ('([{'.includes(letter)) stack.push(letter);
    else if (pairs.has(letter) && stack.pop() !== pairs.get(letter)) return false;
  }
  return stack.length === 0;
}
```
