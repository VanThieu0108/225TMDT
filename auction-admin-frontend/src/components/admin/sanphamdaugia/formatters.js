const API_ORIGIN = "http://localhost:8080";

export const dinhDangTien = (value, fallback = "Chưa thiết lập") => {
  if (value === null || value === undefined || value === "") return fallback;
  const number = Number(value);
  if (!Number.isFinite(number)) return fallback;
  return number.toLocaleString("vi-VN");
};

export const dinhDangNgayGio = (value, fallback = "Chưa thiết lập") => {
  if (!value) return fallback;
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return fallback;
  return new Intl.DateTimeFormat("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  }).format(date);
};

export const taoLopTrangThai = (value) => `status-pill status-pill--${String(value || "macdinh").toLowerCase()}`;

const NHAN_TRANG_THAI = {
  Pending: "Chờ duyệt",
  Upcoming: "Sắp diễn ra",
  Active: "Đang diễn ra",
  Ended: "Đã kết thúc",
  Rejected: "Bị từ chối",
  Cancelled: "Đã hủy",
  ChoDuyet: "Chờ duyệt",
  SapDienRa: "Sắp diễn ra",
  DangDienRa: "Đang diễn ra",
  DaKetThuc: "Đã kết thúc",
  TuChoi: "Bị từ chối",
  DaHuy: "Đã hủy",
  ThatBai: "Thất bại",
  DaDuyet: "Đã duyệt",
  HoatDong: "Hoạt động",
  TamAn: "Tạm ẩn",
  HopLe: "Đủ điều kiện",
  KhongHopLe: "Thiếu đặt cọc 30%",
  ChuaKiemTra: "Không yêu cầu hoặc chưa kiểm tra",
};

export const nhanTrangThai = (value) => NHAN_TRANG_THAI[value] || value || "-";

export const nhanTrangThaiDatCoc = (value) => {
  if (value === true) return "Đủ điều kiện";
  if (value === false) return "Thiếu đặt cọc 30%";
  return "Không yêu cầu hoặc chưa kiểm tra";
};

export const lopTrangThaiDatCoc = (value) => {
  if (value === true) return taoLopTrangThai("HopLe");
  if (value === false) return taoLopTrangThai("KhongHopLe");
  return taoLopTrangThai("ChuaKiemTra");
};

export const dinhDangTyLe = (value) => {
  const number = Number(value);
  if (!Number.isFinite(number)) return "30%";
  return `${(number * 100).toLocaleString("vi-VN", { maximumFractionDigits: 2 })}%`;
};

export const sangInputDatetime = (value) => {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  const offset = date.getTimezoneOffset() * 60000;
  return new Date(date.getTime() - offset).toISOString().slice(0, 16);
};

export const tuInputDatetime = (value) => (value ? `${value}:00` : null);

export const resolveImageUrl = (path) => {
  if (!path || !String(path).trim()) return "";
  const clean = String(path).trim();
  if (clean.startsWith("http://") || clean.startsWith("https://")) return clean;
  if (clean.startsWith("/")) return `${API_ORIGIN}${clean}`;
  return `${API_ORIGIN}/${clean}`;
};

export const khongCoPhien = (item) => !item?.maPhienDauGia;
