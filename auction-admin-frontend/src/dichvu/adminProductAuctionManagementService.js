import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layBoLocSanPhamDauGia = async () => {
  const phanHoi = await api.get("/admin/products-auctions/filters");
  return layDuLieu(phanHoi);
};

export const layDanhSachSanPhamDauGia = async (params) => {
  const phanHoi = await api.get("/admin/products-auctions", { params });
  return layDuLieu(phanHoi);
};

export const laySanPhamChoDuyet = async () => {
  const phanHoi = await api.get("/admin/products-auctions/pending");
  return layDuLieu(phanHoi);
};

export const layChiTietSanPhamDauGia = async (id) => {
  const phanHoi = await api.get(`/admin/products-auctions/${id}`);
  return layDuLieu(phanHoi);
};

export const layLichSuBidSanPham = async (id) => {
  const phanHoi = await api.get(`/admin/products-auctions/${id}/bids`);
  return layDuLieu(phanHoi);
};

export const layDieuKienDatCoc = async (auctionId) => {
  const phanHoi = await api.get(`/admin/products-auctions/${auctionId}/deposit-eligibility`);
  return layDuLieu(phanHoi);
};

export const duyetPhienDauGia = async (auctionId) => {
  const phanHoi = await api.post(`/admin/products-auctions/${auctionId}/approve`);
  return layDuLieu(phanHoi);
};

export const tuChoiPhienDauGia = async (auctionId, lyDo) => {
  const phanHoi = await api.post(`/admin/products-auctions/${auctionId}/reject`, { lyDo });
  return layDuLieu(phanHoi);
};

export const capNhatSanPham = async (productId, data) => {
  const phanHoi = await api.put(`/admin/products/${productId}`, data);
  return layDuLieu(phanHoi);
};

export const capNhatPhienDauGia = async (auctionId, data) => {
  const phanHoi = await api.put(`/admin/products-auctions/${auctionId}`, data);
  return layDuLieu(phanHoi);
};

export const huyPhienDauGia = async (auctionId, lyDo) => {
  const phanHoi = await api.post(`/admin/products-auctions/${auctionId}/cancel`, { lyDo });
  return layDuLieu(phanHoi);
};

export const layBaoCaoViPham = async () => {
  const phanHoi = await api.get("/admin/products-auctions/violations");
  return layDuLieu(phanHoi);
};
