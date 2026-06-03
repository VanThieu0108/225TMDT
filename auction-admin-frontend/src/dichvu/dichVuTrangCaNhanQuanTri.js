import api from "./api";

const layDuLieu = (phanHoi) => phanHoi.data.duLieu;

export const layHoSoAdmin = async () => {
  const phanHoi = await api.get("/admin/profile");
  return layDuLieu(phanHoi);
};

export const capNhatHoSoAdmin = async (payload) => {
  const phanHoi = await api.put("/admin/profile", payload);
  return layDuLieu(phanHoi);
};

export const doiMatKhauAdmin = async (payload) => {
  const phanHoi = await api.put("/admin/profile/change-password", payload);
  return layDuLieu(phanHoi);
};
