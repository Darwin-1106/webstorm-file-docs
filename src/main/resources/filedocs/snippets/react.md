# React hook | react hook use
## Đưa con trỏ vào ô nhập | useRef focus input con trỏ
Cần `import { useEffect, useRef } from 'react';`
```tsx
const inputRef = useRef<HTMLInputElement>(null);
useEffect(() => inputRef.current?.focus(), []);
```
## Nhớ kết quả tính nặng | useMemo cache tính toán nhớ
Cần `import { useMemo } from 'react';`
```jsx
const total = useMemo(() => items.reduce((sum, item) => sum + item.price, 0), [items]);
```
## Nhớ hàm | useCallback memo hàm
Cần `import { useCallback } from 'react';`
```tsx
const handleSelect = useCallback((id: number) => console.log(id), []);
```
## State phức tạp | useReducer reducer action dispatch
Cần `import { useReducer } from 'react';`
```tsx
type Action = { type: 'add' } | { type: 'reset' };

function reducer(count: number, action: Action) {
  switch (action.type) {
    case 'add': return count + 1;
    case 'reset': return 0;
  }
}

function Counter() {
  const [count, dispatch] = useReducer(reducer, 0);
  return <button onClick={() => dispatch({ type: 'add' })}>{count}</button>;
}
```
## Dùng chung dữ liệu | useContext createContext provider dùng chung toàn cục
Cần `import { createContext, useContext, useState, type ReactNode } from 'react';`
```tsx
const ThemeContext = createContext<{ theme: string; setTheme: (theme: string) => void } | null>(null);

export function ThemeProvider({ children }: { children: ReactNode }) {
  const [theme, setTheme] = useState('light');
  return <ThemeContext.Provider value={{ theme, setTheme }}>{children}</ThemeContext.Provider>;
}

export function useTheme() {
  const context = useContext(ThemeContext);
  if (!context) throw new Error('useTheme phải nằm trong ThemeProvider');
  return context;
}
```
## State lưu vào localStorage | uselocalstorage save state lưu nhớ
Cần `import { useEffect, useState } from 'react';`
```tsx
function useLocalStorage<T>(key: string, initial: T) {
  const [value, setValue] = useState<T>(() => JSON.parse(localStorage.getItem(key) ?? 'null') ?? initial);
  useEffect(() => localStorage.setItem(key, JSON.stringify(value)), [key, value]);
  return [value, setValue] as const;
}
```
## Giá trị chờ gõ xong | usedebounce debounce tìm kiếm trễ
Cần `import { useEffect, useState } from 'react';`
```tsx
function useDebounce<T>(value: T, delay = 300) {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);
  return debounced;
}
```
## Hook tải dữ liệu | usefetch custom hook api tải dữ liệu
Cần `import { useEffect, useState } from 'react';`
```tsx
function useFetch<T>(url: string) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState('');
  useEffect(() => {
    const controller = new AbortController();
    fetch(url, { signal: controller.signal })
      .then(response => response.ok ? response.json() : Promise.reject(new Error(`Lỗi ${response.status}`)))
      .then(setData)
      .catch(error => error.name !== 'AbortError' && setError(error.message));
    return () => controller.abort();
  }, [url]);
  return { data, error, isLoading: !data && !error };
}
```
## Bật tắt | toggle boolean mở đóng
Cần `import { useState } from 'react';`
```jsx
const [isOpen, setIsOpen] = useState(false);
const toggle = () => setIsOpen(open => !open);
```
## Nghe sự kiện của window | useeffect addeventlistener cleanup resize scroll
Cần `import { useEffect } from 'react';`
```jsx
useEffect(() => {
  const onScroll = () => console.log(window.scrollY);
  window.addEventListener('scroll', onScroll);
  return () => window.removeEventListener('scroll', onScroll);
}, []);
```
## Chạy lặp lại mỗi giây | useeffect setinterval timer đồng hồ
Cần `import { useEffect, useState } from 'react';`
```jsx
const [now, setNow] = useState(() => new Date());
useEffect(() => {
  const timer = setInterval(() => setNow(new Date()), 1000);
  return () => clearInterval(timer);
}, []);
```
## Đóng khi bấm ra ngoài | click outside bấm ngoài
Cần `import { useEffect, useRef } from 'react';`. Gắn `ref={menuRef}` vào khung menu.
```tsx
const menuRef = useRef<HTMLDivElement>(null);
useEffect(() => {
  const onClick = (event: MouseEvent) => {
    if (!menuRef.current?.contains(event.target as Node)) setIsOpen(false);
  };
  document.addEventListener('mousedown', onClick);
  return () => document.removeEventListener('mousedown', onClick);
}, []);
```
## Id cho label và input | useid label for
Cần `import { useId } from 'react';`
```jsx
function EmailField() {
  const id = useId();
  return <><label htmlFor={id}>Email</label><input id={id} type="email" name="email" /></>;
}
```
## Giữ giao diện mượt khi lọc nhiều | usedeferredvalue usetransition mượt lag
Cần `import { useDeferredValue } from 'react';`
```jsx
const deferredKeyword = useDeferredValue(keyword);
```
## Màn hình nhỏ hay lớn | media query hook responsive mobile
Cần `import { useSyncExternalStore } from 'react';`
```tsx
function useMediaQuery(query: string) {
  return useSyncExternalStore(
    notify => {
      const list = matchMedia(query);
      list.addEventListener('change', notify);
      return () => list.removeEventListener('change', notify);
    },
    () => matchMedia(query).matches,
    () => false,
  );
}
```
## Đổi tiêu đề trang | document title tiêu đề
Cần `import { useEffect } from 'react';`
```jsx
useEffect(() => {
  document.title = 'Thực đơn';
}, []);
```

# React giao diện | react ui component giao diện
## Component bọc nội dung | children reactnode wrapper layout bọc
Cần `import type { ReactNode } from 'react';`
```tsx
function Card({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="card">
      <h2>{title}</h2>
      {children}
    </section>
  );
}
```
## Nút nhận mọi thuộc tính của button | button props componentprops spread nút
Cần `import type { ComponentProps } from 'react';`
```tsx
function Button({ className = '', ...props }: ComponentProps<'button'>) {
  return <button type="button" className={`button ${className}`} {...props} />;
}
```
## Class theo điều kiện | classname conditional class điều kiện
```jsx
<button className={isActive ? 'tab active' : 'tab'}>Món chính</button>
```
## Hộp thoại | modal dialog popup hộp thoại
Cần `import { useEffect, useRef, type ReactNode } from 'react';`
```tsx
function Modal({ isOpen, onClose, children }: { isOpen: boolean; onClose: () => void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    if (isOpen) ref.current?.showModal();
    else ref.current?.close();
  }, [isOpen]);
  return <dialog ref={ref} onClose={onClose}>{children}<button onClick={onClose}>Đóng</button></dialog>;
}
```
## Tab | tabs chuyển tab
Cần `import { useState } from 'react';`
```jsx
const TABS = ['Mô tả', 'Đánh giá'];

function Tabs() {
  const [active, setActive] = useState(0);
  return (
    <>
      <div role="tablist">
        {TABS.map((tab, index) => (
          <button key={tab} role="tab" aria-selected={index === active} onClick={() => setActive(index)}>{tab}</button>
        ))}
      </div>
      <div role="tabpanel">{TABS[active]}</div>
    </>
  );
}
```
## Mở và đóng nội dung | accordion collapse faq mở đóng
Cần `import { useState } from 'react';`
```tsx
function Accordion({ title, text }: { title: string; text: string }) {
  const [isOpen, setIsOpen] = useState(false);
  return (
    <div>
      <button aria-expanded={isOpen} onClick={() => setIsOpen(!isOpen)}>{title}</button>
      {isOpen && <p>{text}</p>}
    </div>
  );
}
```
## Phân trang | pagination page trang
```tsx
function Pagination({ page, pageCount, onChange }: { page: number; pageCount: number; onChange: (page: number) => void }) {
  return (
    <nav aria-label="Phân trang">
      <button disabled={page <= 1} onClick={() => onChange(page - 1)}>Trước</button>
      <span>{page} / {pageCount}</span>
      <button disabled={page >= pageCount} onClick={() => onChange(page + 1)}>Sau</button>
    </nav>
  );
}
```
## Danh sách có ô tìm kiếm | search filter list lọc tìm kiếm
Cần `import { useState } from 'react';`
```tsx
function DishList({ dishes }: { dishes: { id: number; name: string }[] }) {
  const [keyword, setKeyword] = useState('');
  const found = dishes.filter(dish => dish.name.toLowerCase().includes(keyword.trim().toLowerCase()));
  return (
    <>
      <input type="search" value={keyword} onChange={event => setKeyword(event.target.value)} aria-label="Tìm món" />
      <ul>{found.map(dish => <li key={dish.id}>{dish.name}</li>)}</ul>
      {found.length === 0 && <p>Không tìm thấy món nào.</p>}
    </>
  );
}
```
## Danh sách việc cần làm | todo add remove danh sách việc
Cần `import { useState, type FormEvent } from 'react';`
```tsx
function TodoList() {
  const [todos, setTodos] = useState<{ id: string; text: string; isDone: boolean }[]>([]);
  function add(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const text = String(new FormData(event.currentTarget).get('text')).trim();
    if (text) setTodos([...todos, { id: crypto.randomUUID(), text, isDone: false }]);
    event.currentTarget.reset();
  }
  return (
    <>
      <form onSubmit={add}><input name="text" aria-label="Việc mới" /><button>Thêm</button></form>
      <ul>
        {todos.map(todo => (
          <li key={todo.id}>
            <input type="checkbox" checked={todo.isDone} onChange={() => setTodos(todos.map(item => item.id === todo.id ? { ...item, isDone: !item.isDone } : item))} />
            {todo.text}
            <button onClick={() => setTodos(todos.filter(item => item.id !== todo.id))}>Xóa</button>
          </li>
        ))}
      </ul>
    </>
  );
}
```
## Tăng giảm số lượng | quantity counter cart số lượng giỏ hàng
```tsx
function Quantity({ value, onChange }: { value: number; onChange: (value: number) => void }) {
  return (
    <div>
      <button aria-label="Giảm" disabled={value <= 1} onClick={() => onChange(value - 1)}>−</button>
      <output>{value}</output>
      <button aria-label="Tăng" onClick={() => onChange(value + 1)}>+</button>
    </div>
  );
}
```
## Danh sách chọn | select option dropdown chọn
Cần `const [city, setCity] = useState('hn');`
```jsx
<select value={city} onChange={event => setCity(event.target.value)}>
  <option value="hn">Hà Nội</option>
  <option value="hcm">TP. Hồ Chí Minh</option>
</select>
```
## Ô tick | checkbox checked ô tick
Cần `const [isAgreed, setIsAgreed] = useState(false);`
```jsx
<label>
  <input type="checkbox" checked={isAgreed} onChange={event => setIsAgreed(event.target.checked)} /> Tôi đồng ý
</label>
```
## Chọn một | radio group chọn một
Cần `const [size, setSize] = useState('Nhỏ');`
```jsx
{['Nhỏ', 'Lớn'].map(option => (
  <label key={option}>
    <input type="radio" name="size" value={option} checked={size === option} onChange={() => setSize(option)} /> {option}
  </label>
))}
```
## Ô mật khẩu có nút hiện | password show hide toggle mật khẩu
Cần `import { useState } from 'react';`
```jsx
function PasswordInput() {
  const [isVisible, setIsVisible] = useState(false);
  return (
    <div>
      <input name="password" type={isVisible ? 'text' : 'password'} aria-label="Mật khẩu" />
      <button type="button" onClick={() => setIsVisible(!isVisible)}>{isVisible ? 'Ẩn' : 'Hiện'}</button>
    </div>
  );
}
```
## Ô nhập có đếm ký tự | textarea character count đếm ký tự
Cần `import { useState } from 'react';`
```tsx
function NoteInput({ max = 200 }: { max?: number }) {
  const [note, setNote] = useState('');
  return (
    <>
      <textarea value={note} maxLength={max} onChange={event => setNote(event.target.value)} aria-label="Ghi chú" />
      <small>{note.length}/{max}</small>
    </>
  );
}
```
## Form có kiểm tra lỗi | form validation errors kiểm tra lỗi biểu mẫu
Cần `import { useState, type FormEvent } from 'react';`
```tsx
function LoginForm() {
  const [errors, setErrors] = useState<{ email?: string; password?: string }>({});
  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const { email, password } = Object.fromEntries(new FormData(event.currentTarget)) as Record<string, string>;
    const found = {
      email: email.includes('@') ? undefined : 'Email không hợp lệ',
      password: password.length >= 8 ? undefined : 'Mật khẩu cần ít nhất 8 ký tự',
    };
    setErrors(found);
    if (!found.email && !found.password) console.log('Gửi', email);
  }
  return (
    <form onSubmit={handleSubmit} noValidate>
      <input name="email" type="email" aria-label="Email" />
      {errors.email && <p role="alert">{errors.email}</p>}
      <input name="password" type="password" aria-label="Mật khẩu" />
      {errors.password && <p role="alert">{errors.password}</p>}
      <button>Đăng nhập</button>
    </form>
  );
}
```
## Chọn sao đánh giá | star rating đánh giá sao
```tsx
function StarRating({ value, onChange }: { value: number; onChange: (value: number) => void }) {
  return (
    <div role="radiogroup" aria-label="Đánh giá">
      {[1, 2, 3, 4, 5].map(star => (
        <button key={star} type="button" role="radio" aria-checked={star === value} aria-label={`${star} sao`} onClick={() => onChange(star)}>
          {star <= value ? '★' : '☆'}
        </button>
      ))}
    </div>
  );
}
```
## Nút sao chép | copy button clipboard sao chép
Cần `import { useState } from 'react';`
```tsx
function CopyButton({ text }: { text: string }) {
  const [isCopied, setIsCopied] = useState(false);
  async function copy() {
    await navigator.clipboard.writeText(text);
    setIsCopied(true);
    setTimeout(() => setIsCopied(false), 1500);
  }
  return <button onClick={copy}>{isCopied ? 'Đã chép' : 'Sao chép'}</button>;
}
```
## Xem trước ảnh trước khi tải lên | image preview upload file ảnh xem trước
Cần `import { useState } from 'react';`
```jsx
function ImagePicker() {
  const [preview, setPreview] = useState('');
  return (
    <>
      <input type="file" accept="image/*" onChange={event => {
        const file = event.target.files?.[0];
        if (file) setPreview(URL.createObjectURL(file));
      }} />
      {preview && <img src={preview} alt="Ảnh đã chọn" width={200} />}
    </>
  );
}
```
## Tự tải thêm khi cuộn | infinite scroll load more tải thêm
Cần `import { useEffect, useRef } from 'react';`
```tsx
function LoadMore({ onVisible }: { onVisible: () => void }) {
  const ref = useRef<HTMLDivElement>(null);
  useEffect(() => {
    const observer = new IntersectionObserver(([entry]) => entry.isIntersecting && onVisible());
    if (ref.current) observer.observe(ref.current);
    return () => observer.disconnect();
  }, [onVisible]);
  return <div ref={ref}>Đang tải thêm…</div>;
}
```
## Bảng bấm để sắp xếp | table sort bảng sắp xếp
Cần `import { useState } from 'react';`
```tsx
type Dish = { id: number; name: string; price: number };

function DishTable({ dishes }: { dishes: Dish[] }) {
  const [key, setKey] = useState<'name' | 'price'>('name');
  const sorted = [...dishes].sort((a, b) => key === 'price' ? a.price - b.price : a.name.localeCompare(b.name, 'vi'));
  return (
    <table>
      <thead>
        <tr>
          <th><button onClick={() => setKey('name')}>Món</button></th>
          <th><button onClick={() => setKey('price')}>Giá</button></th>
        </tr>
      </thead>
      <tbody>{sorted.map(dish => <tr key={dish.id}><td>{dish.name}</td><td>{dish.price}</td></tr>)}</tbody>
    </table>
  );
}
```
## Tải component khi cần | lazy suspense dynamic import tải khi cần
Cần `import { lazy, Suspense } from 'react';`
```jsx
const Chart = lazy(() => import('./Chart'));

function Report() {
  return <Suspense fallback={<p>Đang tải…</p>}><Chart /></Suspense>;
}
```
## Vẽ ra ngoài component | createportal portal toast
Cần `import { createPortal } from 'react-dom';`
```tsx
function Toast({ message }: { message: string }) {
  return createPortal(<div role="status" className="toast">{message}</div>, document.body);
}
```
## Bắt lỗi giao diện | error boundary componentdidcatch lỗi
Cần `import { Component, type ReactNode } from 'react';`
```tsx
class ErrorBoundary extends Component<{ children: ReactNode }, { hasError: boolean }> {
  state = { hasError: false };

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  render() {
    return this.state.hasError ? <p role="alert">Có lỗi xảy ra.</p> : this.props.children;
  }
}
```
## Không vẽ lại khi props không đổi | memo performance tối ưu
Cần `import { memo } from 'react';`
```tsx
const DishItem = memo(function DishItem({ name }: { name: string }) {
  return <li>{name}</li>;
});
```
## Kiểu của các sự kiện | event type changeevent mouseevent formevent kiểu sự kiện
Cần `import type { ChangeEvent, FormEvent, MouseEvent } from 'react';`
```tsx
const handleChange = (event: ChangeEvent<HTMLInputElement>) => console.log(event.target.value);
const handleClick = (event: MouseEvent<HTMLButtonElement>) => console.log(event.currentTarget.name);
const handleSubmit = (event: FormEvent<HTMLFormElement>) => event.preventDefault();
```
## Khởi động ứng dụng | createroot main render khởi động
```tsx
import { createRoot } from 'react-dom/client';

createRoot(document.getElementById('root')!).render(<h1>Xin chào</h1>);
```

# Next.js | nextjs next app router
## Trang | page server component trang
```tsx
export default async function Page() {
  const response = await fetch('https://example.com/api/dishes');
  const dishes: { id: number; name: string }[] = await response.json();
  return <ul>{dishes.map(dish => <li key={dish.id}>{dish.name}</li>)}</ul>;
}
```
## Khung chung | layout html body khung
```tsx
import type { ReactNode } from 'react';

export default function RootLayout({ children }: { children: ReactNode }) {
  return <html lang="vi"><body>{children}</body></html>;
}
```
## Trang theo id | dynamic route params id trang động
Đặt ở `app/dishes/[id]/page.tsx`. Từ Next.js 15, `params` là Promise.
```tsx
export default async function Page({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return <h1>Món số {id}</h1>;
}
```
## Tham số trên địa chỉ | searchparams query tham số
```tsx
export default async function Page({ searchParams }: { searchParams: Promise<{ q?: string }> }) {
  const { q = '' } = await searchParams;
  return <p>Tìm: {q}</p>;
}
```
## Liên kết và ảnh | link image next/link next/image liên kết ảnh
```jsx
import Image from 'next/image';
import Link from 'next/link';

export function DishCard() {
  return <Link href="/dishes/1"><Image src="/pho.jpg" alt="Phở" width={600} height={400} /></Link>;
}
```
## Tiêu đề và mô tả trang | metadata seo title description
```tsx
import type { Metadata } from 'next';

export const metadata: Metadata = {
  title: 'Món ngon Hà Nội',
  description: 'Gợi ý món ăn và quán ngon',
};
```
## API trong Next.js | route handler get post api
Đặt ở `app/api/dishes/route.ts`.
```ts
export async function GET() {
  return Response.json([{ id: 1, name: 'Phở' }]);
}

export async function POST(request: Request) {
  const { name } = await request.json();
  if (!name) return Response.json({ message: 'Thiếu tên' }, { status: 400 });
  return Response.json({ id: 2, name }, { status: 201 });
}
```
## Màn hình chờ | loading suspense chờ
Đặt ở `loading.tsx` cạnh `page.tsx`.
```jsx
export default function Loading() {
  return <p>Đang tải…</p>;
}
```
## Màn hình lỗi | error reset lỗi
Đặt ở `error.tsx` cạnh `page.tsx`.
```tsx
'use client';

export default function ErrorPage({ error, reset }: { error: Error; reset: () => void }) {
  return <div role="alert"><p>{error.message}</p><button onClick={reset}>Thử lại</button></div>;
}
```
## Không tìm thấy | notfound 404 không tìm thấy
```tsx
import { notFound } from 'next/navigation';

export default async function Page({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  if (!/^\d+$/.test(id)) notFound();
  return <h1>{id}</h1>;
}
```
## Chuyển trang bằng code | userouter push redirect chuyển trang
```jsx
'use client';

import { useRouter } from 'next/navigation';

export function BackButton() {
  const router = useRouter();
  return <button onClick={() => router.push('/')}>Về trang chủ</button>;
}
```
## Gửi form bằng server action | server action use server form gửi
```tsx
import { revalidatePath } from 'next/cache';

async function createDish(data: FormData) {
  'use server';
  console.log(data.get('name')); // lưu vào database ở đây
  revalidatePath('/dishes');
}

export default function Page() {
  return <form action={createDish}><input name="name" required /><button>Lưu</button></form>;
}
```
## Đọc cookie | cookies headers đăng nhập
```js
import { cookies } from 'next/headers';

export async function getSession() {
  return (await cookies()).get('session')?.value;
}
```

# React Router | react router route link
## Khai báo các trang | routes browserrouter khai báo trang
```jsx
import { BrowserRouter, Route, Routes } from 'react-router';

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<h1>Trang chủ</h1>} />
        <Route path="*" element={<h1>Không tìm thấy</h1>} />
      </Routes>
    </BrowserRouter>
  );
}
```
## Liên kết giữa các trang | navlink link active liên kết
```tsx
import { NavLink } from 'react-router';

export const Menu = () => <NavLink to="/mon-an" className={({ isActive }: { isActive: boolean }) => isActive ? 'active' : ''}>Món ăn</NavLink>;
```
## Lấy id trên địa chỉ | useparams id tham số
```jsx
import { useParams } from 'react-router';

export function DishPage() {
  const { id } = useParams();
  return <h1>Món số {id}</h1>;
}
```
## Chuyển trang bằng code | usenavigate navigate chuyển trang
```jsx
import { useNavigate } from 'react-router';

export function LoginButton() {
  const navigate = useNavigate();
  return <button onClick={() => navigate('/login')}>Đăng nhập</button>;
}
```
## Chỉ cho người đã đăng nhập | protected route private đăng nhập bảo vệ
```tsx
import { Navigate, Outlet } from 'react-router';

export function RequireLogin({ user }: { user: object | null }) {
  return user ? <Outlet /> : <Navigate to="/login" replace />;
}
```
