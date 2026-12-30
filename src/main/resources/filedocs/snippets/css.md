# CSS bố cục | css layout style bố cục
## Căn giữa cả ngang và dọc | center middle flex grid căn giữa
```css
.box {
  display: grid;
  place-items: center;
}
```
## Hàng ngang | flex row horizontal hàng ngang
```css
.row {
  display: flex;
  align-items: center;
  gap: 12px;
}
```
## Hai đầu trái phải | flex space between navbar trái phải hai đầu
```css
.bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
```
## Tự xuống dòng | flex wrap xuống dòng
```css
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
```
## Lưới tự chia cột | grid auto fit columns cards lưới thẻ cột
```css
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
}
```
## Hai cột: thanh bên và nội dung | sidebar two columns thanh bên hai cột
```css
.page {
  display: grid;
  grid-template-columns: 260px 1fr;
  gap: 24px;
}
```
## Khung giữa trang | container max width khung giữa
```css
.container {
  width: min(100% - 32px, 1200px);
  margin-inline: auto;
}
```
## Header dính trên cùng | sticky header top dính cố định
```css
.header {
  position: sticky;
  top: 0;
  z-index: 10;
  background: white;
}
```
## Footer luôn ở đáy | footer bottom full height chân trang
```css
body {
  min-height: 100dvh;
  display: grid;
  grid-template-rows: auto 1fr auto;
}
```
## Nút nổi góc phải | fixed button corner nổi góc
```css
.float-button {
  position: fixed;
  right: 20px;
  bottom: 20px;
}
```
## Chữ đè lên ảnh | overlay absolute position đè lên ảnh
```css
.photo {
  position: relative;
}

.photo .caption {
  position: absolute;
  inset: auto 0 0;
  padding: 12px;
  color: white;
  background: linear-gradient(transparent, rgb(0 0 0 / 0.7));
}
```
## Lớp phủ kín màn hình | overlay full screen backdrop lớp phủ
```css
.overlay {
  position: fixed;
  inset: 0;
  background: rgb(0 0 0 / 0.5);
}
```
## Giữ tỉ lệ khung | aspect ratio tỉ lệ 16/9 vuông
```css
.video {
  width: 100%;
  aspect-ratio: 16 / 9;
}
```
## Đẩy phần tử sang phải | margin left auto push right sang phải
```css
.last {
  margin-left: auto;
}
```
## Bố cục kiểu Pinterest | masonry columns ảnh pinterest
```css
.gallery {
  columns: 3 240px;
  column-gap: 16px;
}

.gallery > * {
  break-inside: avoid;
  margin-bottom: 16px;
}
```
## Cuộn ngang | horizontal scroll snap carousel cuộn ngang
```css
.slider {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  scroll-snap-type: x mandatory;
}

.slider > * {
  flex: 0 0 80%;
  scroll-snap-align: start;
}
```

# CSS thành phần | css component style thành phần giao diện
## Nút bấm | button btn nút
```css
.button {
  padding: 10px 18px;
  border: 0;
  border-radius: 8px;
  background: #d9480f;
  color: white;
  font: inherit;
  cursor: pointer;
}

.button:hover {
  background: #c2410c;
}

.button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
```
## Thẻ | card shadow thẻ
```css
.card {
  padding: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  background: white;
  box-shadow: 0 2px 8px rgb(0 0 0 / 0.06);
}
```
## Ô nhập | input focus ô nhập
```css
.input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font: inherit;
}

.input:focus-visible {
  outline: 2px solid #2563eb;
  outline-offset: 1px;
}
```
## Ô nhập bị lỗi | invalid error input lỗi
```css
.input:user-invalid {
  border-color: #dc2626;
}
```
## Nhãn nhỏ | badge tag pill nhãn
```css
.badge {
  padding: 2px 10px;
  border-radius: 999px;
  background: #dcfce7;
  color: #166534;
  font-size: 0.8rem;
}
```
## Ảnh tròn | avatar circle ảnh tròn đại diện
```css
.avatar {
  width: 48px;
  aspect-ratio: 1;
  border-radius: 50%;
  object-fit: cover;
}
```
## Chú thích khi rê chuột | tooltip hover chú thích
```css
.tooltip {
  position: relative;
}

.tooltip:hover::after {
  content: attr(data-tip);
  position: absolute;
  bottom: calc(100% + 6px);
  left: 50%;
  translate: -50% 0;
  padding: 4px 10px;
  border-radius: 6px;
  background: #111827;
  color: white;
  white-space: nowrap;
}
```
## Hộp thoại | modal dialog backdrop hộp thoại
```css
dialog {
  width: min(480px, 90vw);
  padding: 24px;
  border: 0;
  border-radius: 12px;
}

dialog::backdrop {
  background: rgb(0 0 0 / 0.5);
}
```
## Công tắc bật tắt | switch toggle checkbox công tắc
```css
.switch {
  appearance: none;
  width: 44px;
  height: 24px;
  border-radius: 999px;
  background: #d1d5db;
  transition: background 0.2s;
}

.switch::before {
  content: '';
  display: block;
  width: 20px;
  height: 20px;
  margin: 2px;
  border-radius: 50%;
  background: white;
  transition: translate 0.2s;
}

.switch:checked {
  background: #16a34a;
}

.switch:checked::before {
  translate: 20px 0;
}
```
## Bảng dễ đọc | table zebra striped bảng sọc
```css
table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 10px 12px;
  border-bottom: 1px solid #e5e7eb;
  text-align: left;
}

tbody tr:nth-child(even) {
  background: #f9fafb;
}
```
## Vòng xoay chờ tải | spinner loading rotate xoay chờ
```css
.spinner {
  width: 28px;
  height: 28px;
  border: 3px solid #e5e7eb;
  border-top-color: #d9480f;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    rotate: 360deg;
  }
}
```
## Khung xám chờ tải | skeleton loading placeholder khung chờ
```css
.skeleton {
  border-radius: 8px;
  background: linear-gradient(90deg, #eee 25%, #f8f8f8 50%, #eee 75%) 0 0 / 200% 100%;
  animation: shimmer 1.4s infinite;
}

@keyframes shimmer {
  to {
    background-position: -200% 0;
  }
}
```
## Đường kẻ có chữ ở giữa | divider line text hoặc đường kẻ
```css
.divider {
  display: flex;
  align-items: center;
  gap: 12px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e5e7eb;
}
```

# CSS trang trí | css effect style trang trí hiệu ứng
## Bóng đổ | box shadow bóng
```css
.shadow {
  box-shadow: 0 8px 24px rgb(0 0 0 / 0.12);
}
```
## Bo góc | border radius bo góc tròn
```css
.rounded {
  border-radius: 12px;
}
```
## Nền chuyển màu | gradient background chuyển màu
```css
.gradient {
  background: linear-gradient(135deg, #f97316, #db2777);
}
```
## Chữ chuyển màu | gradient text chữ màu
```css
.gradient-text {
  background: linear-gradient(90deg, #f97316, #db2777);
  background-clip: text;
  color: transparent;
}
```
## Ảnh nền phủ kín | background image cover ảnh nền
```css
.hero {
  background: url('hero.jpg') center / cover no-repeat;
}
```
## Kính mờ | glass blur backdrop filter kính mờ
```css
.glass {
  background: rgb(255 255 255 / 0.2);
  backdrop-filter: blur(12px);
}
```
## Ảnh không bị méo | object fit cover ảnh méo
```css
.photo {
  width: 100%;
  height: 240px;
  object-fit: cover;
}
```
## Phóng to khi rê chuột | hover zoom scale phóng to
```css
.zoom {
  transition: scale 0.2s;
}

.zoom:hover {
  scale: 1.05;
}
```
## Chuyển động mượt | transition smooth mượt
```css
.smooth {
  transition: background-color 0.2s, color 0.2s;
}
```
## Hiện dần | fade in animation hiện dần xuất hiện
```css
.fade-in {
  animation: fade-in 0.4s ease-out;
}

@keyframes fade-in {
  from {
    opacity: 0;
    translate: 0 8px;
  }
}
```
## Nhấp nháy nhẹ | pulse blink animation nhấp nháy
```css
.pulse {
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  50% {
    opacity: 0.4;
  }
}
```
## Rung khi sai | shake error animation rung
```css
.shake {
  animation: shake 0.3s;
}

@keyframes shake {
  25% {
    translate: -4px 0;
  }
  75% {
    translate: 4px 0;
  }
}
```
## Gạch chân chạy khi rê chuột | underline hover link gạch chân
```css
.link {
  background: linear-gradient(currentColor, currentColor) 0 100% / 0 1px no-repeat;
  transition: background-size 0.25s;
}

.link:hover {
  background-size: 100% 1px;
}
```
## Thanh cuộn | scrollbar thanh cuộn
```css
.scroll {
  scrollbar-width: thin;
  scrollbar-color: #9ca3af transparent;
}
```
## Tam giác | triangle arrow clip path tam giác mũi tên
```css
.triangle {
  width: 20px;
  height: 12px;
  background: #111827;
  clip-path: polygon(50% 0, 100% 100%, 0 100%);
}
```
## Ảnh trắng đen | filter grayscale brightness trắng đen làm tối
```css
.gray {
  filter: grayscale(1);
}
```

# CSS chữ | css text font chữ
## Cắt một dòng thêm dấu ba chấm | ellipsis truncate one line cắt chữ
```css
.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
```
## Cắt sau vài dòng | line clamp multi line cắt nhiều dòng
```css
.clamp {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
  overflow: hidden;
}
```
## Cỡ chữ theo màn hình | clamp fluid font size responsive cỡ chữ
```css
h1 {
  font-size: clamp(1.75rem, 5vw, 3rem);
}
```
## Font chữ | font family webfont phông chữ
```css
@font-face {
  font-family: 'Be Vietnam Pro';
  src: url('be-vietnam-pro.woff2') format('woff2');
  font-display: swap;
}

body {
  font-family: 'Be Vietnam Pro', system-ui, sans-serif;
  line-height: 1.6;
}
```
## Ngắt từ dài | word break overflow wrap ngắt từ
```css
.text {
  overflow-wrap: anywhere;
}
```
## Tiêu đề xuống dòng cân đối | text wrap balance tiêu đề
```css
h1,
h2 {
  text-wrap: balance;
}
```
## Bỏ gạch chân của link | text decoration none link gạch chân
```css
a {
  color: inherit;
  text-decoration: none;
}
```
## Bỏ dấu chấm của danh sách | list style none dấu chấm
```css
ul {
  list-style: none;
  padding: 0;
  margin: 0;
}
```

# CSS theo màn hình | css responsive media query màn hình
## Điện thoại | mobile media query max width điện thoại
```css
@media (max-width: 640px) {
  .grid {
    grid-template-columns: 1fr;
  }
}
```
## Máy tính bảng trở lên | tablet desktop min width máy tính
```css
@media (min-width: 768px) {
  .menu {
    display: flex;
  }
}
```
## Giao diện tối | dark mode color scheme giao diện tối
```css
:root {
  color-scheme: light dark;
  --background: light-dark(#ffffff, #111827);
  --text: light-dark(#111827, #f9fafb);
}

body {
  background: var(--background);
  color: var(--text);
}
```
## Biến CSS | css variable custom property biến
```css
:root {
  --primary: #d9480f;
  --radius: 8px;
}

.button {
  border-radius: var(--radius);
  background: var(--primary);
}
```
## Theo kích thước khung chứa | container query khung chứa
```css
.list {
  container-type: inline-size;
}

@container (min-width: 480px) {
  .card {
    display: flex;
  }
}
```
## Người dùng muốn ít chuyển động | reduced motion accessibility chuyển động
```css
@media (prefers-reduced-motion: reduce) {
  * {
    animation: none !important;
    transition: none !important;
  }
}
```
## Khi in trang | print in giấy
```css
@media print {
  nav,
  footer {
    display: none;
  }
}
```
## Đặt lại kiểu mặc định | reset normalize box sizing mặc định
```css
*,
*::before,
*::after {
  box-sizing: border-box;
}

body {
  margin: 0;
}

img {
  display: block;
  max-width: 100%;
}
```
## Chữ chỉ dành cho trình đọc màn hình | sr only visually hidden accessibility
```css
.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip-path: inset(50%);
  white-space: nowrap;
}
```
