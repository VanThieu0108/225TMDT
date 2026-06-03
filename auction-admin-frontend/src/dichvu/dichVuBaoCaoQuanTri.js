import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layTongQuanBaoCao = async () => {
  const phanHoi = await api.get("/admin/reports/overview");
  return layDuLieu(phanHoi);
};

export const layBaoCaoDoanhThu = async (params) => {
  const phanHoi = await api.get("/admin/reports/revenue", { params });
  return layDuLieu(phanHoi);
};

export const layBaoCaoDauGia = async (params) => {
  const phanHoi = await api.get("/admin/reports/auctions", { params });
  return layDuLieu(phanHoi);
};

export const layBaoCaoNguoiDung = async (params) => {
  const phanHoi = await api.get("/admin/reports/users", { params });
  return layDuLieu(phanHoi);
};

export const layBaoCaoTranhChap = async (params) => {
  const phanHoi = await api.get("/admin/reports/disputes", { params });
  return layDuLieu(phanHoi);
};

export const exportBaoCaoCsv = async (params) => {
  const phanHoi = await api.get("/admin/reports/export", {
    params,
    responseType: "blob",
  });
  return phanHoi.data;
};
