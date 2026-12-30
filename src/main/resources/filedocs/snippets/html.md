# HTML trang | html page trang khung
## Khung trang HTML | html5 doctype boilerplate khung trang
```html
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Tiêu đề</title>
  <link rel="stylesheet" href="style.css">
  <script type="module" src="main.js"></script>
</head>
<body>
  <h1>Xin chào</h1>
</body>
</html>
```
## Bố cục trang | header main footer nav semantic bố cục
```html
<header>Logo</header>
<nav aria-label="Menu chính">Menu</nav>
<main>
  <article>Nội dung</article>
  <aside>Bên lề</aside>
</main>
<footer>© 2026</footer>
```
## Thanh menu | nav menu navigation ul li điều hướng
```html
<nav aria-label="Menu chính">
  <ul>
    <li><a href="/" aria-current="page">Trang chủ</a></li>
    <li><a href="/mon-an">Món ăn</a></li>
    <li><a href="/lien-he">Liên hệ</a></li>
  </ul>
</nav>
```
## Bảng | table thead tbody bảng
```html
<table>
  <caption>Thực đơn</caption>
  <thead>
    <tr><th scope="col">Món</th><th scope="col">Giá</th></tr>
  </thead>
  <tbody>
    <tr><td>Phở</td><td>50.000 ₫</td></tr>
  </tbody>
</table>
```
## Danh sách | ul ol li list danh sách
```html
<ul>
  <li>Phở</li>
  <li>Bún chả</li>
</ul>
```
## Ảnh | img image alt lazy ảnh
```html
<img src="pho.jpg" alt="Tô phở bò" width="600" height="400" loading="lazy">
```
## Ảnh theo kích thước màn hình | picture srcset responsive image ảnh
```html
<picture>
  <source media="(max-width: 600px)" srcset="pho-small.webp">
  <img src="pho-large.webp" alt="Tô phở bò" width="1200" height="800">
</picture>
```
## Ảnh có chú thích | figure figcaption chú thích ảnh
```html
<figure>
  <img src="pho.jpg" alt="Tô phở bò">
  <figcaption>Phở bò Hà Nội</figcaption>
</figure>
```
## Video | video mp4 phim
```html
<video src="intro.mp4" poster="intro.jpg" controls muted playsinline width="640"></video>
```
## Âm thanh | audio mp3 nhạc
```html
<audio src="song.mp3" controls></audio>
```
## Nhúng YouTube | iframe youtube embed video nhúng
```html
<iframe src="https://www.youtube-nocookie.com/embed/VIDEO_ID" title="Video giới thiệu" width="560" height="315" allowfullscreen loading="lazy"></iframe>
```
## Liên kết | link a href mở tab mới gọi điện email
```html
<a href="https://example.com" target="_blank" rel="noopener">Mở tab mới</a>
<a href="tel:0912345678">Gọi điện</a>
<a href="mailto:an@example.com">Gửi email</a>
```
## Mở và đóng nội dung | details summary accordion faq mở đóng câu hỏi
```html
<details>
  <summary>Có giao hàng không?</summary>
  <p>Có, trong nội thành Hà Nội.</p>
</details>
```
## Thẻ cho mạng xã hội và Google | meta seo og description open graph facebook
```html
<meta name="description" content="Món ngon Hà Nội">
<meta property="og:title" content="Món ngon Hà Nội">
<meta property="og:image" content="https://example.com/anh.jpg">
<meta property="og:url" content="https://example.com">
```
## Biểu tượng trên tab | favicon icon biểu tượng
```html
<link rel="icon" href="/favicon.svg" type="image/svg+xml">
```
## Icon SVG | svg icon biểu tượng
```html
<svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
  <path d="M5 12l5 5L20 7"/>
</svg>
```
## Thanh tiến độ | progress meter tiến độ phần trăm
```html
<progress value="60" max="100">60%</progress>
```
## Menu bật ra không cần JavaScript | popover menu dropdown bật ra
```html
<button popovertarget="menu">Mở menu</button>
<div id="menu" popover>Nội dung menu</div>
```

# HTML form | html form input biểu mẫu
## Form đăng nhập | login form đăng nhập
```html
<form action="/login" method="post">
  <label>Email <input type="email" name="email" autocomplete="email" required></label>
  <label>Mật khẩu <input type="password" name="password" autocomplete="current-password" required></label>
  <button>Đăng nhập</button>
</form>
```
## Form đăng ký | register signup form đăng ký
```html
<form action="/register" method="post">
  <label>Họ tên <input name="name" autocomplete="name" required></label>
  <label>Email <input type="email" name="email" autocomplete="email" required></label>
  <label>Mật khẩu <input type="password" name="password" autocomplete="new-password" minlength="8" required></label>
  <button>Tạo tài khoản</button>
</form>
```
## Ô nhập chữ | input text placeholder ô chữ
```html
<label for="name">Tên</label>
<input id="name" name="name" type="text" placeholder="Nguyễn Văn An" maxlength="50">
```
## Ô nhập số | input number min max số
```html
<input type="number" name="quantity" min="1" max="99" step="1" value="1">
```
## Ô chọn ngày | input date ngày lịch
```html
<input type="date" name="day" min="2026-01-01">
```
## Ô chọn giờ | input time datetime giờ
```html
<input type="time" name="time">
<input type="datetime-local" name="booking">
```
## Danh sách chọn | select option dropdown chọn
```html
<label for="city">Thành phố</label>
<select id="city" name="city" required>
  <option value="">Chọn thành phố</option>
  <option value="hn">Hà Nội</option>
  <option value="hcm">TP. Hồ Chí Minh</option>
</select>
```
## Chọn một | radio button chọn một
```html
<fieldset>
  <legend>Cỡ</legend>
  <label><input type="radio" name="size" value="s" checked> Nhỏ</label>
  <label><input type="radio" name="size" value="l"> Lớn</label>
</fieldset>
```
## Ô tick | checkbox đồng ý ô tick
```html
<label><input type="checkbox" name="agree" required> Tôi đồng ý với điều khoản</label>
```
## Ô nhập nhiều dòng | textarea nhiều dòng ghi chú
```html
<label for="note">Ghi chú</label>
<textarea id="note" name="note" rows="4" maxlength="500"></textarea>
```
## Chọn file ảnh | input file image upload ảnh
```html
<input type="file" name="photos" accept="image/*" multiple>
```
## Ô tìm kiếm | search input tìm kiếm
```html
<search>
  <form action="/tim-kiem">
    <input type="search" name="q" placeholder="Tìm món ăn" aria-label="Tìm món ăn">
    <button>Tìm</button>
  </form>
</search>
```
## Gợi ý khi gõ | datalist autocomplete gợi ý
```html
<input name="dish" list="dishes">
<datalist id="dishes">
  <option value="Phở">
  <option value="Bún chả">
</datalist>
```
## Thanh kéo và chọn màu | range slider color thanh kéo màu
```html
<input type="range" name="volume" min="0" max="100" value="50">
<input type="color" name="color" value="#ff6600">
```
## Ô số điện thoại | input tel pattern phone điện thoại
```html
<input type="tel" name="phone" autocomplete="tel" pattern="0[0-9]{9}" title="10 số, bắt đầu bằng 0">
```
