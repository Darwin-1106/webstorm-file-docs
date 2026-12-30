# Phần tử trên trang | dom element html phần tử
## Tìm một phần tử | querySelector getElementById select tìm phần tử
```js
const button = document.querySelector('#save');
```
## Tìm nhiều phần tử và duyệt | querySelectorAll loop nhiều phần tử
```js
for (const item of document.querySelectorAll('.item')) {
  item.classList.add('ready');
}
```
## Tạo phần tử mới | createElement append tạo thêm
```js
const item = document.createElement('li');
item.textContent = 'Phở';
item.className = 'item';
document.querySelector('ul')?.append(item);
```
## Tạo danh sách từ mảng | render list array map tạo danh sách
`textContent` an toàn hơn `innerHTML` khi dữ liệu do người dùng nhập.
```js
const names = ['Phở', 'Bún chả'];
const items = names.map(name => {
  const item = document.createElement('li');
  item.textContent = name;
  return item;
});
document.querySelector('ul')?.replaceChildren(...items);
```
## Xóa phần tử | remove delete element xóa
```js
document.querySelector('.item')?.remove();
```
## Thêm, bỏ, đổi class | classList add remove toggle contains class
```js
const menu = document.querySelector('.menu');
menu?.classList.add('open');
menu?.classList.remove('open');
const isOpen = menu?.classList.toggle('open');
```
## Đổi kiểu dáng bằng JavaScript | style css color đổi kiểu màu
```ts
const box = document.querySelector<HTMLElement>('.box');
if (box) {
  box.style.color = 'red';
  box.style.setProperty('--space', '8px');
}
```
## Đọc và đặt thuộc tính | attribute setAttribute getAttribute thuộc tính
```js
const link = document.querySelector('a');
link?.setAttribute('target', '_blank');
const href = link?.getAttribute('href');
```
## Đọc data-* | dataset data attribute dữ liệu
```ts
const card = document.querySelector<HTMLElement>('[data-id]');
const id = card?.dataset.id;
```
## Ẩn và hiện | hide show hidden ẩn hiện
```ts
const panel = document.querySelector<HTMLElement>('.panel');
if (panel) panel.hidden = !panel.hidden;
```
## Tìm phần tử cha | closest parent cha
```js
const row = document.querySelector('.delete')?.closest('tr');
```
## Kích thước và vị trí | getBoundingClientRect size position width height kích thước vị trí
```js
const box = document.querySelector('.box')?.getBoundingClientRect();
console.log(box?.width, box?.top);
```
## Bật tắt nút | disabled button vô hiệu hóa nút
```js
const button = document.querySelector('button');
if (button) button.disabled = true;
```
## Chạy khi trang sẵn sàng | domcontentloaded ready load sẵn sàng
```js
document.addEventListener('DOMContentLoaded', () => {
  console.log('Trang đã sẵn sàng');
});
```
## Đưa phần tử vào tầm nhìn | scrollIntoView scroll cuộn đến
```js
document.querySelector('#comments')?.scrollIntoView({ behavior: 'smooth' });
```
## Chép từ thẻ template | template cloneNode sao chép mẫu
```js
const template = document.querySelector('template');
if (template) document.body.append(template.content.cloneNode(true));
```

# Sự kiện | event listener sự kiện
## Khi người dùng gõ | input event typing gõ ô nhập
```ts
document.querySelector('input')?.addEventListener('input', event => {
  console.log((event.target as HTMLInputElement).value);
});
```
## Khi đổi lựa chọn | change select option đổi lựa chọn
```ts
document.querySelector('select')?.addEventListener('change', event => {
  console.log((event.target as HTMLSelectElement).value);
});
```
## Một listener cho cả danh sách | event delegation nhiều nút danh sách
Chạy được cả với phần tử thêm vào sau.
```ts
document.querySelector('ul')?.addEventListener('click', event => {
  const button = (event.target as Element).closest('button[data-id]');
  if (button) console.log(button.getAttribute('data-id'));
});
```
## Chỉ nghe một lần | once một lần
```js
document.addEventListener('click', () => console.log('Lần đầu'), { once: true });
```
## Bỏ nghe sự kiện | removeEventListener gỡ bỏ sự kiện
```js
const onResize = () => console.log(window.innerWidth);
window.addEventListener('resize', onResize);
window.removeEventListener('resize', onResize);
```
## Chặn hành động mặc định | preventDefault stopPropagation chặn
```js
document.querySelector('a')?.addEventListener('click', event => {
  event.preventDefault();
});
```
## Khi đưa chuột vào | hover mouseenter mouseleave rê chuột
```js
const card = document.querySelector('.card');
card?.addEventListener('mouseenter', () => card.classList.add('hover'));
card?.addEventListener('mouseleave', () => card.classList.remove('hover'));
```
## Phím tắt Ctrl+S | shortcut ctrl key phím tắt
```js
document.addEventListener('keydown', event => {
  if ((event.ctrlKey || event.metaKey) && event.key === 's') {
    event.preventDefault();
    console.log('Lưu');
  }
});
```
## Đóng khi bấm ra ngoài | click outside close bấm ngoài đóng menu
```ts
const menu = document.querySelector('.menu');
document.addEventListener('click', event => {
  if (menu && !menu.contains(event.target as Node)) menu.classList.remove('open');
});
```
## Khi cuộn trang | scroll event cuộn vị trí
```js
window.addEventListener('scroll', () => {
  document.body.classList.toggle('scrolled', window.scrollY > 100);
}, { passive: true });
```
## Sự kiện tự tạo | custom event dispatch sự kiện riêng
```ts
document.addEventListener('cart:add', event => console.log((event as CustomEvent).detail));
document.dispatchEvent(new CustomEvent('cart:add', { detail: { id: 1 } }));
```
## Kéo và thả file | drag drop file kéo thả
```ts
const zone = document.querySelector<HTMLElement>('.dropzone');
zone?.addEventListener('dragover', event => event.preventDefault());
zone?.addEventListener('drop', event => {
  event.preventDefault();
  console.log(event.dataTransfer?.files);
});
```
## Dán ảnh từ clipboard | paste image clipboard dán ảnh
```js
document.addEventListener('paste', event => {
  const image = [...(event.clipboardData?.files ?? [])].find(file => file.type.startsWith('image/'));
  if (image) console.log(image.name, image.size);
});
```

# Đọc giá trị form | form value input giá trị biểu mẫu
## Giá trị ô nhập | input value text giá trị
```js
const value = document.querySelector('input')?.value.trim() ?? '';
```
## Ô tick có được chọn | checkbox checked ô tick chọn
```ts
const isChecked = document.querySelector<HTMLInputElement>('input[type=checkbox]')?.checked ?? false;
```
## Các ô tick đã chọn | multiple checkbox checked nhiều ô
```ts
const checked = document.querySelectorAll<HTMLInputElement>('input[name=topping]:checked');
const values = [...checked].map(input => input.value);
```
## Lựa chọn radio | radio checked chọn một
```ts
const size = document.querySelector<HTMLInputElement>('input[name=size]:checked')?.value;
```
## Số từ ô nhập | number input valueAsNumber số
```ts
const quantity = document.querySelector<HTMLInputElement>('input[type=number]')?.valueAsNumber;
```
## Xóa trắng form | reset form xóa trắng
```js
document.querySelector('form')?.reset();
```
## Báo lỗi trên ô nhập | setCustomValidity validation error báo lỗi ô
```js
const input = document.querySelector('input');
if (input) {
  input.setCustomValidity(input.value ? '' : 'Vui lòng nhập tên');
  input.reportValidity();
}
```
## Xem trước ảnh đã chọn | preview image file upload xem trước ảnh
```ts
const input = document.querySelector<HTMLInputElement>('input[type=file]');
input?.addEventListener('change', () => {
  const file = input.files?.[0];
  const image = document.querySelector('img');
  if (file && image) image.src = URL.createObjectURL(file);
});
```
## Đọc nội dung file chữ | read file text json đọc file
```ts
const input = document.querySelector<HTMLInputElement>('input[type=file]');
const text = await input?.files?.[0]?.text();
```
## Kiểm tra loại và dung lượng ảnh | validate file size type kiểm tra ảnh
```ts
function checkImage(file: File) {
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) return 'Chỉ nhận ảnh JPG, PNG, WebP';
  if (file.size > 5 * 1024 * 1024) return 'Ảnh tối đa 5 MB';
  return null;
}
```
## Thu nhỏ ảnh trước khi tải lên | resize compress image canvas nén ảnh
```ts
async function resizeImage(file: File, maxWidth = 1200) {
  const bitmap = await createImageBitmap(file);
  const scale = Math.min(1, maxWidth / bitmap.width);
  const canvas = document.createElement('canvas');
  canvas.width = Math.round(bitmap.width * scale);
  canvas.height = Math.round(bitmap.height * scale);
  canvas.getContext('2d')?.drawImage(bitmap, 0, 0, canvas.width, canvas.height);
  return new Promise<Blob | null>(resolve => canvas.toBlob(resolve, 'image/webp', 0.8));
}
```

# Lưu trữ và địa chỉ | storage cookie url lưu địa chỉ
## Lưu đến khi đóng tab | sessionStorage lưu tạm
```js
sessionStorage.setItem('step', '2');
const step = sessionStorage.getItem('step');
```
## Đặt cookie | set cookie đặt
Cookie đăng nhập nên do server đặt với `HttpOnly`, để script không đọc được.
```js
document.cookie = `theme=dark; path=/; max-age=${60 * 60 * 24 * 30}; samesite=lax`;
```
## Đọc cookie | get read cookie đọc
```js
const theme = document.cookie.split('; ').find(row => row.startsWith('theme='))?.split('=')[1];
```
## Đọc tham số trên địa chỉ | query params get url searchparams đọc
```js
const params = new URLSearchParams(location.search);
const page = Number(params.get('page') ?? 1);
```
## Đổi tham số mà không tải lại | update url pushstate replacestate đổi địa chỉ
```js
const url = new URL(location.href);
url.searchParams.set('page', '2');
history.replaceState(null, '', url);
```
## Các phần của một địa chỉ | parse url host path hostname tách địa chỉ
```js
const url = new URL('https://example.com:8080/mon-an?id=1#anh');
const path = url.pathname; // /mon-an
const host = url.host; // example.com:8080
```

# Tính năng trình duyệt | browser api web trình duyệt
## Đang có mạng không | online offline network mạng
```js
window.addEventListener('offline', () => console.log('Mất mạng'));
window.addEventListener('online', () => console.log('Có mạng lại'));
const isOnline = navigator.onLine;
```
## Người dùng thích giao diện tối | dark mode prefers color scheme giao diện tối
```js
const isDark = matchMedia('(prefers-color-scheme: dark)').matches;
```
## Màn hình nhỏ | mobile screen matchmedia responsive điện thoại
```js
const isMobile = matchMedia('(max-width: 768px)').matches;
```
## Ngôn ngữ của trình duyệt | language locale ngôn ngữ
```js
const language = navigator.language;
```
## Toàn màn hình | fullscreen toàn màn hình
```js
if (document.fullscreenElement) await document.exitFullscreen();
else await document.documentElement.requestFullscreen();
```
## In trang | print in giấy pdf
```js
window.print();
```
## Thông báo của hệ điều hành | notification push desktop thông báo
```js
if (await Notification.requestPermission() === 'granted') {
  new Notification('Đơn hàng mới', { body: 'Bàn 5 vừa gọi món' });
}
```
## Chia sẻ | share navigator chia sẻ
```js
if (navigator.share) await navigator.share({ title: document.title, url: location.href });
```
## Đọc thành tiếng | speech synthesis text to speech đọc giọng nói
```js
const speech = new SpeechSynthesisUtterance('Xin chào');
speech.lang = 'vi-VN';
speechSynthesis.speak(speech);
```
## Phát âm thanh | audio play sound nhạc âm thanh
Trình duyệt chỉ cho phát sau khi người dùng đã bấm vào trang.
```js
const audio = new Audio('/sounds/ding.mp3');
audio.volume = 0.5;
await audio.play();
```
## Mở camera | camera getusermedia video webcam máy ảnh
```js
const stream = await navigator.mediaDevices.getUserMedia({ video: true });
const video = document.querySelector('video');
if (video) {
  video.srcObject = stream;
  await video.play();
}
```
## Rung điện thoại | vibrate rung
```js
navigator.vibrate?.(200);
```
## Phần tử vừa vào tầm nhìn | intersection observer lazy animation xuất hiện khi cuộn
```js
const observer = new IntersectionObserver(entries => {
  for (const entry of entries) if (entry.isIntersecting) entry.target.classList.add('visible');
});
document.querySelectorAll('.fade').forEach(element => observer.observe(element));
```
## Khi phần tử đổi kích thước | resize observer kích thước
```js
const observer = new ResizeObserver(([entry]) => console.log(entry.contentRect.width));
observer.observe(document.body);
```
## Khi nội dung trang thay đổi | mutation observer thay đổi
```js
const observer = new MutationObserver(changes => console.log(changes.length));
observer.observe(document.body, { childList: true, subtree: true });
```
## Khi người dùng đổi tab | visibilitychange tab hidden rời tab
```js
document.addEventListener('visibilitychange', () => {
  console.log(document.hidden ? 'Đã rời tab' : 'Đã quay lại');
});
```
## Hỏi trước khi rời trang | beforeunload leave unsaved rời trang chưa lưu
```js
window.addEventListener('beforeunload', event => {
  event.preventDefault();
});
```
## WebSocket | websocket realtime chat thời gian thực
```js
const socket = new WebSocket('wss://example.com/chat');
socket.addEventListener('open', () => socket.send(JSON.stringify({ text: 'Xin chào' })));
socket.addEventListener('message', event => console.log(JSON.parse(event.data)));
socket.addEventListener('close', () => console.log('Mất kết nối'));
```
## Nhận dữ liệu liên tục từ server | eventsource sse stream server sent events
```js
const source = new EventSource('/api/events');
source.addEventListener('message', event => console.log(event.data));
```
## Báo giữa các tab | broadcast channel tabs nhiều tab
```js
const channel = new BroadcastChannel('cart');
channel.addEventListener('message', event => console.log(event.data));
channel.postMessage({ count: 3 });
```
## Animation bằng JavaScript | animate animation hiệu ứng
```js
document.querySelector('.box')?.animate(
  [{ opacity: 0, transform: 'translateY(8px)' }, { opacity: 1, transform: 'none' }],
  { duration: 300, easing: 'ease-out' },
);
```
## Vẽ trên canvas | canvas draw 2d vẽ
```js
const canvas = document.createElement('canvas');
const context = canvas.getContext('2d');
if (context) {
  context.fillStyle = 'tomato';
  context.fillRect(10, 10, 100, 50);
}
```
## Xuất bảng ra CSV | export csv excel xuất file
Thêm `\uFEFF` để Excel đọc đúng tiếng Việt.
```js
const rows = [['Món', 'Giá'], ['Phở', 50000]];
const csv = rows.map(row => row.map(cell => `"${String(cell).replaceAll('"', '""')}"`).join(',')).join('\n');
const link = document.createElement('a');
link.href = URL.createObjectURL(new Blob(['\uFEFF' + csv], { type: 'text/csv' }));
link.download = 'mon-an.csv';
link.click();
```
## Giữ màn hình luôn sáng | wake lock screen sáng màn hình
```js
const lock = await navigator.wakeLock.request('screen');
await lock.release();
```
