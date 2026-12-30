# Ngày tháng nâng cao | date time ngày tháng thời gian
## Bỏ phần giờ, chỉ giữ ngày | start of day midnight reset 00:00 đầu ngày
```js
const today = new Date();
today.setHours(0, 0, 0, 0);
```
## Hai thời điểm có cùng ngày không | same day today equal cùng ngày hôm nay
```js
const a = new Date(2026, 11, 30, 8);
const b = new Date(2026, 11, 30, 22);
const isSameDay = a.toDateString() === b.toDateString(); // true
```
## Ngày đầu tuần (thứ Hai) | start of week monday đầu tuần
```js
const monday = new Date();
monday.setDate(monday.getDate() - (monday.getDay() + 6) % 7);
```
## Có phải cuối tuần không | weekend saturday sunday cuối tuần thứ bảy chủ nhật
```js
const isWeekend = [0, 6].includes(new Date().getDay()); // false
```
## Cộng giờ hoặc phút | add hours minutes cộng giờ phút hết hạn
```js
const expiresAt = new Date(Date.now() + 15 * 60 * 1000); // 15 phút nữa
```
## Giây thành phút:giây | duration format mm:ss video nhạc đổi giây
```js
const seconds = 135;
const text = `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`; // 2:15
```
## Giây thành giờ:phút:giây | duration format hh:mm:ss đổi giây giờ
```js
const seconds = 3725;
const parts = [Math.floor(seconds / 3600), Math.floor(seconds / 60) % 60, seconds % 60];
const text = parts.map(part => String(part).padStart(2, '0')).join(':'); // 01:02:05
```
## Timestamp | unix epoch milliseconds seconds mốc thời gian
```js
const milliseconds = Date.now();
const unixSeconds = Math.floor(Date.now() / 1000);
const date = new Date(unixSeconds * 1000);
```
## Chuỗi ISO để gửi lên server | iso toISOString utc api chuỗi chuẩn
Luôn là giờ UTC, chậm hơn giờ Việt Nam 7 tiếng.
```js
const text = new Date(Date.UTC(2026, 11, 30, 7, 5)).toISOString(); // 2026-12-30T07:05:00.000Z
```
## Giờ ở nước khác | timezone múi giờ quốc gia tokyo new york
```js
const text = new Date().toLocaleString('vi-VN', { timeZone: 'Asia/Tokyo' });
```
## Năm nhuận | leap year năm nhuận
```js
const year = 2028;
const isLeap = new Date(year, 1, 29).getMonth() === 1; // true
```
## Quý trong năm | quarter quý
```js
const quarter = Math.floor(new Date().getMonth() / 3) + 1; // 4
```
## Tên tháng tiếng Việt | month name tên tháng
```js
const name = new Date().toLocaleDateString('vi-VN', { month: 'long' }); // tháng 12
```
## Danh sách ngày trong khoảng | date range list each day khoảng ngày liệt kê
```js
const start = new Date(2026, 11, 30);
const end = new Date(2027, 0, 2);
const days = [];
for (const day = new Date(start); day <= end; day.setDate(day.getDate() + 1)) days.push(day.toLocaleDateString('sv-SE'));
```
## Viết khoảng ngày | format range từ ngày đến ngày
```js
const format = new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
const text = format.formatRange(new Date(2026, 11, 1), new Date(2026, 11, 30));
```
## Lời chào theo buổi | greeting morning afternoon evening chào buổi sáng chiều tối
```js
const hour = new Date().getHours();
const greeting = hour < 11 ? 'Chào buổi sáng' : hour < 18 ? 'Chào buổi chiều' : 'Chào buổi tối'; // Chào buổi chiều
```
## Còn bao nhiêu ngày đến một ngày | days until countdown còn mấy ngày sự kiện
```js
const event = new Date(2027, 0, 9);
const today = new Date();
today.setHours(0, 0, 0, 0);
const daysLeft = Math.round((event.getTime() - today.getTime()) / 86_400_000); // 10
```
## Lịch của một tháng | calendar month grid lịch tháng ô ngày
Mỗi tuần 7 ô, bắt đầu từ thứ Hai; `null` là ô trống.
```js
const year = 2026;
const month = 11; // tháng 12
const blanks = (new Date(year, month, 1).getDay() + 6) % 7;
const total = new Date(year, month + 1, 0).getDate();
const cells = [...Array(blanks).fill(null), ...Array.from({ length: total }, (_, i) => i + 1)];
```

# Tính toán | number math số toán tính
## Số chẵn, số lẻ | even odd modulo chẵn lẻ chia dư
```js
const isEven = 8 % 2 === 0; // true
```
## Rút gọn số lớn | compact number 1.2k million followers nghìn triệu lượt xem
```js
const text = new Intl.NumberFormat('vi-VN', { notation: 'compact' }).format(1250000); // 1,3 Tr
```
## Dung lượng file | file size bytes kb mb dung lượng kích thước
```js
const bytes = 3_500_000;
const unit = Math.min(Math.floor(Math.log(bytes || 1) / Math.log(1024)), 3);
const text = `${(bytes / 1024 ** unit).toFixed(1)} ${['B', 'KB', 'MB', 'GB'][unit]}`; // 3.3 MB
```
## Trung bình cộng | average mean trung bình điểm
```js
const scores = [8, 9, 7];
const average = scores.reduce((sum, score) => sum + score, 0) / (scores.length || 1); // 8
```
## Trung vị | median trung vị
```js
const sorted = [5, 1, 9, 3].toSorted((a, b) => a - b);
const middle = Math.floor(sorted.length / 2);
const median = sorted.length % 2 ? sorted[middle] : (sorted[middle - 1] + sorted[middle]) / 2; // 4
```
## Làm tròn đến hàng nghìn | round nearest thousand làm tròn nghìn tiền
```js
const rounded = Math.round(123_456 / 1000) * 1000; // 123000
```
## Thuế VAT | vat tax thuế giá sau thuế
```js
const price = 100_000;
const total = Math.round(price * 1.08); // 108000
```
## Tiền trả góp mỗi tháng | loan interest installment lãi suất trả góp vay
```js
const loan = 100_000_000;
const monthlyRate = 0.12 / 12;
const months = 12;
const payment = Math.round(loan * monthlyRate / (1 - (1 + monthlyRate) ** -months)); // 8884879
```
## So sánh số thập phân | float compare 0.1 0.2 epsilon thập phân sai số
`0.1 + 0.2` không đúng bằng `0.3` trong máy tính.
```js
const isEqual = Math.abs(0.1 + 0.2 - 0.3) < Number.EPSILON; // true
```
## Đổi nhị phân, thập lục phân | binary hex convert base nhị phân hệ
```js
const binary = (10).toString(2); // 1010
const hex = (255).toString(16); // ff
const decimal = parseInt('1010', 2); // 10
```
## Số nguyên rất lớn | bigint big number số lớn
```js
const big = 9_007_199_254_740_993n + 1n; // 9007199254740994
```
## Số nguyên tố | prime number nguyên tố
```js
const number = 97;
let isPrime = number > 1;
for (let i = 2; i * i <= number; i++) if (number % i === 0) isPrime = false;
```
## Giai thừa | factorial giai thừa
```js
const factorial = Array.from({ length: 5 }, (_, i) => i + 1).reduce((result, n) => result * n, 1); // 120
```
## Ước chung lớn nhất | gcd lcm ước chung bội chung
```js
let a = 48;
let b = 36;
while (b) [a, b] = [b, a % b];
const gcd = a; // 12
```
## Khoảng cách hai điểm trên bản đồ | distance haversine km map gps khoảng cách bản đồ
```js
const [lat1, lon1, lat2, lon2] = [21.0285, 105.8542, 10.7769, 106.7009].map(degree => degree * Math.PI / 180);
const h = Math.sin((lat2 - lat1) / 2) ** 2 + Math.cos(lat1) * Math.cos(lat2) * Math.sin((lon2 - lon1) / 2) ** 2;
const kilometers = Math.round(2 * 6371 * Math.asin(Math.sqrt(h))); // 1144
```
## Số ngẫu nhiên an toàn | crypto random otp secure mã otp ngẫu nhiên
Dùng cho mã OTP; `Math.random()` đoán được nên không an toàn.
```js
const otp = String(crypto.getRandomValues(new Uint32Array(1))[0] % 1_000_000).padStart(6, '0');
```
## Độ C và độ F | temperature celsius fahrenheit nhiệt độ
```js
const fahrenheit = 30 * 9 / 5 + 32; // 86
```

# Xử lý chuỗi | string text chuỗi chữ
## Đếm từ | count words đếm từ
```js
const count = 'Hà Nội mùa thu'.trim().split(/\s+/).filter(Boolean).length; // 4
```
## Đếm số lần xuất hiện | count occurrences đếm xuất hiện
```js
const count = 'phở bò, phở gà'.split('phở').length - 1; // 2
```
## Đảo ngược chuỗi | reverse đảo ngược
```js
const text = [...'abc'].reverse().join(''); // cba
```
## Viết hoa chữ đầu mỗi từ | title case capitalize words viết hoa từng từ tên
```js
const text = 'nguyễn văn an'.replace(/(^|\s)\p{L}/gu, letter => letter.toUpperCase()); // Nguyễn Văn An
```
## Chữ cái đầu của tên | initials avatar chữ đầu tên viết tắt
```js
const words = 'Nguyễn Văn An'.split(' ');
const initials = (words[0][0] + words[words.length - 1][0]).toUpperCase(); // NA
```
## Thành camelCase | camelcase biến tên
```js
const text = 'user-first-name'.replace(/[-_ ]+(\w)/g, (_, letter) => letter.toUpperCase()); // userFirstName
```
## Thành kebab-case | kebab case class css gạch nối
```js
const text = 'userFirstName'.replace(/[A-Z]/g, letter => '-' + letter.toLowerCase()); // user-first-name
```
## Thành snake_case | snake case database gạch dưới
```js
const text = 'userFirstName'.replace(/[A-Z]/g, letter => '_' + letter.toLowerCase()); // user_first_name
```
## Lấy các số trong chuỗi | extract numbers digits lấy số
```js
const numbers = 'Bàn 5, tầng 12'.match(/\d+/g)?.map(Number) ?? []; // 5,12
```
## Che email | mask hide email che giấu
```js
const text = 'nguyenan@example.com'.replace(/^(.{2}).*(?=@)/, '$1***'); // ng***@example.com
```
## Che số điện thoại | mask hide phone che số
```js
const text = '0912345678'.replace(/^(\d{3})\d+(\d{3})$/, '$1****$2'); // 091****678
```
## Viết số điện thoại dễ đọc | format phone định dạng số điện thoại
```js
const text = '0912345678'.replace(/^(\d{4})(\d{3})(\d{3})$/, '$1 $2 $3'); // 0912 345 678
```
## Đuôi file | file extension đuôi tên file
```js
const name = 'anh.phở.jpg';
const extension = name.slice(name.lastIndexOf('.') + 1); // jpg
```
## Tách thành từng dòng | split lines newline xuống dòng
```js
const lines = 'một\nhai\r\nba'.split(/\r?\n/); // một,hai,ba
```
## Lặp lại chuỗi | repeat lặp chuỗi
```js
const text = '-'.repeat(5); // -----
```
## So sánh không phân biệt hoa thường | compare ignore case so sánh
```js
const isSame = 'Hà Nội'.toLowerCase() === 'HÀ NỘI'.toLowerCase(); // true
```
## Mã hóa cho địa chỉ web | encode decode uri component url mã hóa
```js
const encoded = encodeURIComponent('phở bò'); // ph%E1%BB%9F%20b%C3%B2
const decoded = decodeURIComponent(encoded); // phở bò
```
## Base64 | base64 encode decode mã hóa
Base64 không phải mã hóa bảo mật, ai cũng đọc lại được.
```js
const encoded = btoa(String.fromCharCode(...new TextEncoder().encode('Phở'))); // UGjhu58=
const decoded = new TextDecoder().decode(Uint8Array.from(atob(encoded), letter => letter.charCodeAt(0))); // Phở
```
## Băm SHA-256 | hash sha256 digest băm
Không dùng để lưu mật khẩu; mật khẩu cần bcrypt hoặc argon2.
```js
const bytes = await crypto.subtle.digest('SHA-256', new TextEncoder().encode('abc'));
const hash = [...new Uint8Array(bytes)].map(byte => byte.toString(16).padStart(2, '0')).join('');
```
## Chống chèn HTML | escape html xss an toàn ký tự đặc biệt
```js
const text = '<b>An & Bình</b>'.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;'); // &lt;b&gt;An &amp; Bình&lt;/b&gt;
```
## Chuỗi nhiều dòng | multiline template nhiều dòng
```js
const text = `Dòng một
Dòng hai`;
```
## Thêm s hoặc es theo số lượng | plural count tiếng anh số nhiều
```js
const items = ['a', 'b', 'c'];
const text = `${items.length} item${items.length === 1 ? '' : 's'}`; // 3 items
```
## Nối danh sách bằng dấu phẩy và chữ "và" | list format and nối danh sách
```js
const text = new Intl.ListFormat('vi').format(['phở', 'bún', 'chả']); // phở, bún và chả
```

# Regex | regex regexp pattern biểu thức mẫu
## Kiểm tra khớp mẫu | test match kiểm tra khớp
```js
const isMatch = /^\d+$/.test('12345'); // true
```
## Lấy mọi kết quả | matchAll global tất cả
```js
const tags = [...'Ăn #phở ở #HàNội'.matchAll(/#([\p{L}\d_]+)/gu)].map(match => match[1]); // phở,HàNội
```
## Đặt tên cho nhóm | named groups nhóm tên
```js
const match = /(?<day>\d{2})\/(?<month>\d{2})/.exec('30/12');
const month = match?.groups?.month; // 12
```
## Thay bằng hàm | replace function callback thay thế
```js
const text = 'giá 10 và 20'.replace(/\d+/g, number => String(Number(number) * 2)); // giá 20 và 40
```
## Địa chỉ web | url link website kiểm tra liên kết
```js
const isUrl = URL.canParse('https://example.com'); // true
```
## Tên đăng nhập | username tên đăng nhập
3 đến 20 ký tự: chữ không dấu, số, gạch dưới.
```js
const isUsername = /^\w{3,20}$/.test('an_nguyen'); // true
```
## Mã màu | hex color màu
```js
const isColor = /^#(?:[\da-f]{3}|[\da-f]{6})$/i.test('#ff8800'); // true
```
## Căn cước công dân | cccd id card căn cước
```js
const isCitizenId = /^\d{12}$/.test('001099012345'); // true
```
## Chỉ có chữ và khoảng trắng | letters only name họ tên chỉ chữ
```js
const isName = /^[\p{L}\s]+$/u.test('Nguyễn Văn An'); // true
```
## Số tiền có dấu chấm | money number thousand số tiền
```js
const isMoney = /^\d{1,3}(?:\.\d{3})*$/.test('1.250.000'); // true
```
## Đưa chữ người dùng gõ vào regex | escape regexp user input ký tự đặc biệt
```js
const keyword = 'c++';
const pattern = new RegExp(keyword.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'), 'gi');
```
