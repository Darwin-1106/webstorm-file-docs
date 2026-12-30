# Ngày tháng | date time ngày tháng năm thời gian lịch
## Ngày/tháng/năm | date day month year format today định dạng hôm nay dd/mm/yyyy
```js
const text = new Date().toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }); // 30/12/2026
```
## Lấy riêng ngày, tháng, năm | day month year getDate getMonth getFullYear
Tháng trong JavaScript đếm từ 0, nên phải cộng 1.
```js
const now = new Date();
const day = now.getDate(); // 30
const month = now.getMonth() + 1; // 12
const year = now.getFullYear(); // 2026
```
## Ngày và giờ | datetime hour minute giờ phút định dạng
```js
const text = new Date().toLocaleString('vi-VN', { dateStyle: 'short', timeStyle: 'short' }); // 14:05 30/12/26
```
## Chỉ giờ và phút | time hour minute clock giờ phút đồng hồ
```js
const time = new Date().toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' }); // 14:05
```
## Thứ trong tuần | weekday day of week thứ hai chủ nhật
```js
const weekday = new Date().toLocaleDateString('vi-VN', { weekday: 'long' }); // Thứ Tư
```
## Ngày viết đầy đủ | long full date thứ ngày tháng năm
```js
const text = new Date().toLocaleDateString('vi-VN', { dateStyle: 'full' }); // Thứ Tư, 30 tháng 12, 2026
```
## Dạng yyyy-mm-dd | iso input date sql định dạng năm tháng ngày
Dùng cho `<input type="date">` hoặc gửi lên API. Tính theo giờ trên máy, không bị lệch ngày như `toISOString()`.
```js
const text = new Date().toLocaleDateString('sv-SE'); // 2026-12-30
```
## Cộng hoặc trừ ngày | add subtract days tomorrow yesterday ngày mai hôm qua tuần sau
```js
const date = new Date();
date.setDate(date.getDate() + 7); // 7 ngày sau; dùng - 7 để lùi lại
```
## Cộng hoặc trừ tháng | add subtract month tháng sau tháng trước
Ngày 31 cộng 1 tháng có thể nhảy sang tháng kế tiếp nữa, vì tháng sau không có ngày 31.
```js
const date = new Date();
date.setMonth(date.getMonth() + 1);
```
## Số ngày giữa hai ngày | difference between days count khoảng cách đếm còn bao nhiêu ngày
```js
const start = new Date('2026-12-01');
const end = new Date('2026-12-30');
const days = Math.round((end.getTime() - start.getTime()) / 86_400_000); // 29
```
## So sánh hai ngày | compare before after expired hết hạn quá hạn
```js
const deadline = new Date('2027-01-15');
const isExpired = deadline.getTime() < Date.now(); // false
```
## Ngày đầu và cuối tháng | first last day of month start end số ngày trong tháng
```js
const now = new Date();
const firstDay = new Date(now.getFullYear(), now.getMonth(), 1);
const lastDay = new Date(now.getFullYear(), now.getMonth() + 1, 0);
const daysInMonth = lastDay.getDate(); // 31
```
## Chuỗi dd/mm/yyyy thành Date | parse string to date đổi chuyển chuỗi
`new Date('30/12/2026')` cho kết quả sai, nên phải tách ra.
```js
const [day, month, year] = '30/12/2026'.split('/').map(Number);
const date = new Date(year, month - 1, day);
```
## Kiểm tra ngày hợp lệ | valid invalid date check
```js
const date = new Date('không phải ngày');
const isValid = !Number.isNaN(date.getTime()); // false
```
## Cách đây bao lâu | relative time ago phút trước ngày trước
```js
const relative = new Intl.RelativeTimeFormat('vi', { numeric: 'auto' });
const text = relative.format(-3, 'day'); // 3 ngày trước
```
## Tính tuổi | age birthday sinh nhật tuổi
```js
const birthday = new Date(2000, 5, 15); // 15/06/2000
const now = new Date();
const hadBirthday = now >= new Date(now.getFullYear(), birthday.getMonth(), birthday.getDate());
const age = now.getFullYear() - birthday.getFullYear() - (hadBirthday ? 0 : 1); // 26
```

# Thông báo | alert message notification cảnh báo thông báo popup
## Cảnh báo | alert warning cảnh báo
```js
alert('Bạn chưa nhập email!');
```
## Hỏi có hoặc không | confirm yes no delete xác nhận xóa
```js
if (confirm('Bạn có chắc muốn xóa không?')) {
  // người dùng bấm OK
}
```
## Hỏi nhập một giá trị | prompt input nhập hỏi
```js
const name = prompt('Tên của bạn là gì?');
if (name) {
  alert(`Xin chào ${name}`);
}
```
## In ra console | console log error warn table debug in lỗi
```js
console.log('Giá trị:', { id: 1 });
console.warn('Cảnh báo');
console.error('Có lỗi');
console.table([{ id: 1, name: 'An' }, { id: 2, name: 'Bình' }]);
```
## Thông báo góc màn hình | toast snackbar thông báo nhỏ tự tắt
Tự biến mất sau 3 giây. Không cần cài thư viện.
```js
const toast = document.createElement('div');
toast.textContent = 'Đã lưu!';
toast.role = 'status';
toast.style.cssText = 'position:fixed;right:20px;bottom:20px;padding:12px 18px;border-radius:8px;background:#222;color:#fff';
document.body.append(toast);
setTimeout(() => toast.remove(), 3000);
```
## Hộp thoại | dialog modal popup cửa sổ hộp thoại
```html
<dialog id="dialog">
  <p>Nội dung</p>
  <form method="dialog"><button>Đóng</button></form>
</dialog>
<button onclick="document.getElementById('dialog').showModal()">Mở</button>
```

# Hẹn giờ | timer time hẹn giờ chờ
## Chạy sau vài giây | setTimeout delay sau chờ trễ
```js
const timer = setTimeout(() => {
  console.log('Đã qua 2 giây');
}, 2000);
// clearTimeout(timer); để hủy
```
## Lặp lại mỗi giây | setInterval repeat every lặp lại đồng hồ
```js
const timer = setInterval(() => {
  console.log(new Date().toLocaleTimeString('vi-VN'));
}, 1000);
// clearInterval(timer); để dừng
```
## Đếm ngược | countdown đếm ngược otp
```js
let seconds = 10;
const timer = setInterval(() => {
  seconds--;
  console.log(`Còn ${seconds} giây`);
  if (seconds === 0) clearInterval(timer);
}, 1000);
```
## Chờ trong hàm async | sleep wait await delay chờ dừng
```js
await new Promise(resolve => setTimeout(resolve, 1000));
```
## Đo thời gian chạy | performance measure duration đo tốc độ
```js
const start = performance.now();
// code cần đo
const duration = Math.round(performance.now() - start);
console.log(`${duration} ms`);
```

# Số và tiền | number money số tiền
## Tiền Việt Nam | currency money price vnd format giá tiền đồng định dạng
```js
const price = (150000).toLocaleString('vi-VN', { style: 'currency', currency: 'VND' }); // 150.000 ₫
```
## Dấu chấm hàng nghìn | thousand separator format number hàng nghìn định dạng số
```js
const text = (1234567).toLocaleString('vi-VN'); // 1.234.567
```
## Làm tròn | round ceil floor làm tròn lên xuống
```js
const nearest = Math.round(4.6); // 5
const down = Math.floor(4.6); // 4
const up = Math.ceil(4.2); // 5
```
## Giữ 2 số sau dấu phẩy | decimal toFixed thập phân
`toFixed` trả về chuỗi, bọc bằng `Number()` để có số.
```js
const text = (3.14159).toFixed(2); // 3.14
```
## Phần trăm | percent phần trăm giảm giá discount
```js
const percent = (0.256).toLocaleString('vi-VN', { style: 'percent', maximumFractionDigits: 1 }); // 25,6%
const discounted = 200000 * (1 - 15 / 100); // 170000
```
## Số ngẫu nhiên | random number ngẫu nhiên xúc xắc
```js
const min = 1;
const max = 6;
const random = Math.floor(Math.random() * (max - min + 1)) + min;
```
## Chuỗi thành số | parse string to number parseInt parseFloat đổi chuyển số
```js
const amount = Number('42.5'); // 42.5
const isNumber = !Number.isNaN(amount); // true
```
## Thêm số 0 phía trước | pad zero padStart 01 02
```js
const text = String(7).padStart(2, '0'); // 07
```
## Giới hạn trong khoảng | clamp min max giới hạn
```js
const value = Math.min(Math.max(120, 0), 100); // 100
```

# Chuỗi | string text chuỗi chữ
## Ghép biến vào chuỗi | template literal join concat ghép nối biến
```js
const name = 'An';
const text = `Xin chào ${name}`; // Xin chào An
```
## Viết hoa chữ đầu | capitalize uppercase first letter viết hoa
```js
const word = 'phở bò';
const text = word.charAt(0).toUpperCase() + word.slice(1); // Phở bò
```
## Chữ hoa, chữ thường | uppercase lowercase viết hoa thường
```js
const upper = 'Hà Nội'.toUpperCase(); // HÀ NỘI
const lower = 'Hà Nội'.toLowerCase(); // hà nội
```
## Bỏ khoảng trắng thừa | trim whitespace space khoảng trắng
```js
const text = '  Hà   Nội '.trim().replace(/\s+/g, ' '); // Hà Nội
```
## Tách chuỗi và nối lại | split join tách nối
```js
const parts = 'phở, bún, chả'.split(', ');
const text = parts.join(' - '); // phở - bún - chả
```
## Thay thế | replace replaceAll thay thế đổi chữ
```js
const text = 'a-b-c'.replaceAll('-', '/'); // a/b/c
```
## Kiểm tra có chứa | includes contains startsWith endsWith chứa tìm trong chuỗi
```js
const hasWord = 'Bún chả Hà Nội'.toLowerCase().includes('hà nội'); // true
```
## Cắt ngắn và thêm dấu ba chấm | truncate ellipsis slice substring cắt rút gọn
```js
const long = 'Một đoạn mô tả rất dài';
const text = long.length > 12 ? long.slice(0, 12) + '…' : long; // Một đoạn mô …
```
## Bỏ dấu tiếng Việt | remove accent diacritics normalize bỏ dấu tìm kiếm
```js
const text = 'Phở Đặc Biệt'.normalize('NFD').replace(/\p{M}/gu, '').replace(/đ/g, 'd').replace(/Đ/g, 'D'); // Pho Dac Biet
```
## Đường dẫn thân thiện | slug url seo đường dẫn
```js
const slug = 'Phở Bò Đặc Biệt'.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replace(/đ/g, 'd')
  .replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, ''); // pho-bo-dac-biet
```
## Mã ngẫu nhiên | uuid id random unique mã duy nhất
```js
const id = crypto.randomUUID();
```

# Mảng | array list mảng danh sách
## Lọc | filter lọc
```js
const dishes = [{ name: 'Phở', price: 50000 }, { name: 'Bún chả', price: 60000 }];
const cheap = dishes.filter(dish => dish.price < 55000);
```
## Tìm một phần tử | find search id tìm
```js
const users = [{ id: 1, name: 'An' }, { id: 2, name: 'Bình' }];
const user = users.find(user => user.id === 2);
```
## Đổi từng phần tử | map transform đổi chuyển
```js
const users = [{ id: 1, name: 'An' }, { id: 2, name: 'Bình' }];
const names = users.map(user => user.name); // An,Bình
```
## Duyệt qua | loop forEach for of duyệt lặp
```js
const names = ['An', 'Bình'];
for (const [index, name] of names.entries()) {
  console.log(index + 1, name);
}
```
## Sắp xếp số | sort number ascending descending sắp xếp tăng giảm
`toSorted` tạo mảng mới, còn `sort` đổi luôn mảng cũ.
```js
const numbers = [30, 4, 21];
const ascending = numbers.toSorted((a, b) => a - b); // 4,21,30
const descending = numbers.toSorted((a, b) => b - a); // 30,21,4
```
## Sắp xếp theo tên | sort string name alphabet sắp xếp chữ abc
```js
const names = ['Ớt', 'Đậu', 'An'];
const sorted = names.toSorted((a, b) => a.localeCompare(b, 'vi')); // An,Đậu,Ớt
```
## Sắp xếp theo ngày | sort date newest oldest sắp xếp mới nhất cũ nhất
```js
const posts = [{ id: 1, date: '2026-01-05' }, { id: 2, date: '2026-12-01' }];
const newestFirst = posts.toSorted((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime());
```
## Tính tổng | sum total reduce tổng cộng giỏ hàng
```js
const items = [{ price: 50000, quantity: 2 }, { price: 30000, quantity: 1 }];
const total = items.reduce((sum, item) => sum + item.price * item.quantity, 0); // 130000
```
## Lớn nhất, nhỏ nhất | max min lớn nhất nhỏ nhất
```js
const numbers = [30, 4, 21];
const max = Math.max(...numbers); // 30
const min = Math.min(...numbers); // 4
```
## Bỏ phần tử trùng | unique distinct duplicate set trùng
```js
const unique = [...new Set([1, 2, 2, 3])]; // 1,2,3
```
## Thêm, sửa, xóa không đổi mảng cũ | add update remove delete push id thêm sửa xóa state
Dùng được với state của React.
```js
const items = [{ id: 1, name: 'An' }, { id: 2, name: 'Bình' }];
const added = [...items, { id: 3, name: 'Chi' }];
const updated = items.map(item => item.id === 2 ? { ...item, name: 'Bảo' } : item);
const removed = items.filter(item => item.id !== 1);
```
## Kiểm tra có tồn tại | some every includes exists có tất cả
```js
const prices = [20, 50];
const hasExpensive = prices.some(price => price > 40); // true
const allPositive = prices.every(price => price > 0); // true
```
## Nhóm theo | group by nhóm phân loại
```js
const dishes = [{ name: 'Phở', type: 'nước' }, { name: 'Bún chả', type: 'khô' }, { name: 'Bún bò', type: 'nước' }];
const byType = new Map();
for (const dish of dishes) byType.set(dish.type, [...(byType.get(dish.type) ?? []), dish]);
```
## Phân trang | page pagination slice trang
```js
const items = Array.from({ length: 25 }, (_, i) => i + 1);
const page = 3;
const pageSize = 10;
const pageItems = items.slice((page - 1) * pageSize, page * pageSize); // 21,22,23,24,25
const pageCount = Math.ceil(items.length / pageSize); // 3
```
## Dãy số | range numbers sequence dãy
```js
const range = Array.from({ length: 5 }, (_, i) => i + 1); // 1,2,3,4,5
```

# Object | object json đối tượng
## Sao chép và sửa | copy spread merge clone sao chép gộp
```js
const user = { name: 'An', age: 20 };
const older = { ...user, age: 21 };
const deepCopy = structuredClone(user);
```
## Lấy ra vài trường | destructuring lấy trường bỏ key
```js
const user = { name: 'An', email: 'an@example.com', password: 'x' };
const { password, ...safeUser } = user;
```
## Duyệt qua các key | keys values entries loop duyệt
```js
const scores = { An: 9, Bình: 7 };
for (const [name, score] of Object.entries(scores)) {
  console.log(name, score);
}
```
## Giá trị có thể thiếu | optional chaining null undefined default mặc định rỗng
```js
const user = JSON.parse('{ "name": "An" }');
const city = user.address?.city ?? 'Chưa có'; // Chưa có
```
## Object thành JSON và ngược lại | json stringify parse chuyển đổi
```js
const json = JSON.stringify({ id: 1 }); // {"id":1}
const data = JSON.parse(json);
```

# Điều kiện và vòng lặp | condition loop điều kiện vòng lặp
## Nếu, ngược lại | if else điều kiện nếu
```js
const score = 8;
if (score >= 8) {
  console.log('Giỏi');
} else if (score >= 5) {
  console.log('Đạt');
} else {
  console.log('Chưa đạt');
}
```
## Nhiều trường hợp | switch case trường hợp
```js
let role = 'admin';
switch (role) {
  case 'admin':
    console.log('Quản trị');
    break;
  case 'user':
    console.log('Người dùng');
    break;
  default:
    console.log('Khách');
}
```
## Chọn một trong hai giá trị | ternary điều kiện ngắn
```js
const stock = 0;
const label = stock > 0 ? 'Còn hàng' : 'Hết hàng'; // Hết hàng
```
## Lặp với số đếm | for loop vòng lặp đếm
```js
for (let i = 0; i < 5; i++) {
  console.log(i);
}
```
## Lặp khi còn đúng | while loop vòng lặp
```js
let count = 3;
while (count > 0) {
  console.log(count);
  count--;
}
```
## Bắt lỗi | try catch finally error throw lỗi
```js
try {
  throw new Error('Có gì đó sai');
} catch (error) {
  console.error(error instanceof Error ? error.message : error);
} finally {
  console.log('Luôn chạy');
}
```

# Gọi API | api fetch http request gọi server
## Lấy dữ liệu | get fetch load lấy tải dữ liệu
```js
const response = await fetch('/api/dishes');
if (!response.ok) throw new Error(`Lỗi ${response.status}`);
const dishes = await response.json();
```
## Gửi dữ liệu | post send create put patch gửi tạo
```js
const response = await fetch('/api/dishes', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ name: 'Phở', price: 50000 }),
});
if (!response.ok) throw new Error(`Lỗi ${response.status}`);
```
## Xóa | delete remove xóa
```js
const id = 1;
const response = await fetch(`/api/dishes/${id}`, { method: 'DELETE' });
if (!response.ok) throw new Error(`Lỗi ${response.status}`);
```
## Gửi kèm token | token bearer authorization header đăng nhập
```js
const token = 'TOKEN';
const response = await fetch('/api/me', { headers: { Authorization: `Bearer ${token}` } });
```
## Tham số trên địa chỉ | query params search url tham số
```js
const params = new URLSearchParams({ keyword: 'phở', page: '1' });
const url = `/api/dishes?${params}`; // /api/dishes?keyword=ph%E1%BB%9F&page=1
```
## Gọi nhiều API cùng lúc | promise all parallel cùng lúc song song
```js
const [users, dishes] = await Promise.all([
  fetch('/api/users').then(response => response.json()),
  fetch('/api/dishes').then(response => response.json()),
]);
```
## Tự hủy khi quá lâu | timeout abort cancel hủy quá lâu
```js
const response = await fetch('/api/dishes', { signal: AbortSignal.timeout(5000) });
```
## Tải file lên | upload file image formdata ảnh tải lên
```js
const input = document.createElement('input');
input.type = 'file';
input.accept = 'image/*';
input.onchange = async () => {
  const file = input.files?.[0];
  if (!file) return;
  const body = new FormData();
  body.append('image', file);
  await fetch('/api/upload', { method: 'POST', body });
};
input.click();
```

# Trình duyệt | browser dom window trình duyệt trang web
## Lưu vào localStorage | localStorage save storage lưu nhớ
Đừng lưu mật khẩu hay token quan trọng ở đây: script nào trên trang cũng đọc được.
```js
localStorage.setItem('cart', JSON.stringify([{ id: 1, quantity: 2 }]));
const cart = JSON.parse(localStorage.getItem('cart') ?? '[]');
localStorage.removeItem('cart');
```
## Chuyển trang, tải lại | redirect navigate reload location chuyển trang tải lại
```js
location.href = '/login'; // chuyển trang
// location.reload();      tải lại trang
// history.back();         quay lại
```
## Mở tab mới | open new tab window mở tab
```js
window.open('https://example.com', '_blank', 'noopener');
```
## Sao chép vào clipboard | copy clipboard sao chép
```js
await navigator.clipboard.writeText('Nội dung cần chép');
```
## Bắt sự kiện bấm | click event addEventListener button nút bấm sự kiện
```js
document.querySelector('#save')?.addEventListener('click', () => {
  console.log('Đã bấm');
});
```
## Bắt phím | keydown keyboard enter escape phím
```js
document.addEventListener('keydown', event => {
  if (event.key === 'Escape') console.log('Đóng');
});
```
## Đổi nội dung và class | innerText textContent classList element đổi nội dung ẩn hiện
```js
const element = document.querySelector('#title');
if (element) {
  element.textContent = 'Tiêu đề mới';
  element.classList.toggle('hidden');
}
```
## Cuộn lên đầu trang | scroll top smooth cuộn
```js
window.scrollTo({ top: 0, behavior: 'smooth' });
```
## Tải file xuống | download file blob tải xuống xuất
```js
const blob = new Blob(['Nội dung'], { type: 'text/plain' });
const link = document.createElement('a');
link.href = URL.createObjectURL(blob);
link.download = 'ghi-chu.txt';
link.click();
URL.revokeObjectURL(link.href);
```
## Vị trí của người dùng | geolocation location map gps vị trí bản đồ
```js
navigator.geolocation.getCurrentPosition(
  position => console.log(position.coords.latitude, position.coords.longitude),
  error => console.error(error.message),
);
```

# Kiểm tra dữ liệu | validate validation form check kiểm tra biểu mẫu
## Email | email regex mail
Chỉ kiểm tra dạng chữ. Muốn biết email có thật thì phải gửi thư xác nhận.
```js
const email = 'an@example.com';
const isEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email); // true
```
## Số điện thoại Việt Nam | phone mobile số điện thoại
Số di động: 0 hoặc +84, rồi đầu số 3, 5, 7, 8, 9.
```js
const phone = '0912345678';
const isPhone = /^(0|\+84)[35789]\d{8}$/.test(phone); // true
```
## Mật khẩu | password strong mật khẩu
Ít nhất 8 ký tự, có chữ và số.
```js
const password = 'matkhau123';
const isStrong = password.length >= 8 && /\p{L}/u.test(password) && /\d/.test(password); // true
```
## Không để trống | required empty blank trống bắt buộc
```js
const name = '   ';
const isEmpty = name.trim() === ''; // true
```
## Lấy dữ liệu từ form | form submit formdata gửi biểu mẫu
```js
const form = document.querySelector('form');
if (form) {
  form.addEventListener('submit', event => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(form));
    console.log(data);
  });
}
```

# React | react component giao diện
## State | useState state counter biến đếm
Cần `import { useState } from 'react';`. Đặt trong component.
```jsx
const [count, setCount] = useState(0);
```
## Tải dữ liệu khi mở trang | useEffect fetch load tải dữ liệu
Cần `import { useEffect, useState } from 'react';`. Đặt trong component.
```tsx
const [dishes, setDishes] = useState<{ id: number; name: string }[]>([]);
const [error, setError] = useState('');

useEffect(() => {
  const controller = new AbortController();
  fetch('/api/dishes', { signal: controller.signal })
    .then(response => {
      if (!response.ok) throw new Error(`Lỗi ${response.status}`);
      return response.json();
    })
    .then(setDishes)
    .catch(error => {
      if (error.name !== 'AbortError') setError(error.message);
    });
  return () => controller.abort();
}, []);
```
## Component | component props function thành phần
```tsx
type GreetingProps = { name: string };

export function Greeting({ name }: GreetingProps) {
  return <p>Xin chào {name}</p>;
}
```
## Ô nhập | input onChange text ô nhập
Cần `const [name, setName] = useState('');`
```jsx
<input value={name} onChange={event => setName(event.target.value)} placeholder="Tên" />
```
## Danh sách | list map key danh sách
```jsx
<ul>
  {dishes.map(dish => <li key={dish.id}>{dish.name}</li>)}
</ul>
```
## Hiện theo điều kiện | conditional render if ẩn hiện điều kiện
```jsx
{error ? <p role="alert">{error}</p> : <p>Đã tải xong</p>}
```
## Nút bấm | button onClick click nút bấm
```jsx
<button type="button" onClick={() => alert('Đã bấm')}>Bấm</button>
```
## Form | form submit onSubmit formdata gửi biểu mẫu
```jsx
<form
  onSubmit={event => {
    event.preventDefault();
    const data = Object.fromEntries(new FormData(event.currentTarget));
    console.log(data);
  }}
>
  <input name="email" type="email" required />
  <button>Gửi</button>
</form>
```
## Chờ người dùng gõ xong | debounce search input tìm kiếm trễ
Cần `const [keyword, setKeyword] = useState('');`
```jsx
useEffect(() => {
  const timer = setTimeout(() => {
    console.log('Tìm', keyword);
  }, 300);
  return () => clearTimeout(timer);
}, [keyword]);
```

# Server Node | node express server backend api
## Route GET | route get express endpoint
Express 5 tự bắt lỗi của hàm async. Express 4 cần thêm `try/catch`.
```js
router.get('/dishes/:id', async (req, res) => {
  const dish = await prisma.dish.findUnique({ where: { id: Number(req.params.id) } });
  if (!dish) return res.status(404).json({ message: 'Không tìm thấy' });
  res.json(dish);
});
```
## Route POST | route post express create tạo
```js
router.post('/dishes', async (req, res) => {
  const { name, price } = req.body;
  if (!name || !Number.isFinite(price)) return res.status(400).json({ message: 'Thiếu tên hoặc giá' });
  const dish = await prisma.dish.create({ data: { name, price } });
  res.status(201).json(dish);
});
```
## Biến môi trường | env environment process biến môi trường cấu hình
```js
const port = Number(process.env.PORT ?? 3000);
```
## Đọc và ghi file | file read write fs đọc ghi
Cần `import { readFile, writeFile } from 'node:fs/promises';`
```js
const text = await readFile('data.json', 'utf8');
await writeFile('copy.json', text);
```
## Tìm kiếm và phân trang Prisma | prisma findMany search pagination tìm kiếm phân trang
```js
const page = 1;
const pageSize = 10;
const dishes = await prisma.dish.findMany({
  where: { name: { contains: 'phở' } },
  orderBy: { createdAt: 'desc' },
  skip: (page - 1) * pageSize,
  take: pageSize,
});
```

# Hàm và kiểu | function type hàm kiểu
## Hàm | function arrow return hàm
```ts
function add(a: number, b: number): number {
  return a + b;
}

const double = (value: number) => value * 2;
```
## Hàm async | async await promise bất đồng bộ
```ts
async function loadUser(id: number) {
  const response = await fetch(`/api/users/${id}`);
  if (!response.ok) throw new Error(`Lỗi ${response.status}`);
  return response.json();
}
```
## Kiểu dữ liệu | type interface typescript kiểu
```ts
type User = {
  id: number;
  name: string;
  email?: string; // có thể không có
  role: 'admin' | 'user';
};
```
## Class | class constructor extends lớp
```ts
class Cart {
  private items: string[] = [];

  add(item: string) {
    this.items.push(item);
  }

  get count() {
    return this.items.length;
  }
}
```
## Import và export | import export module nhập xuất
```js
export function hello() {}
// Ở file khác: import { hello } from './hello';
```
