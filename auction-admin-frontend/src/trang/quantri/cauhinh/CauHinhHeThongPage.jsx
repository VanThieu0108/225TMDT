import { useEffect, useMemo, useState } from "react";
import {
  anDanhMucHeThong,
  anNoiDungTinh,
  capNhatCauHinhHeThong,
  capNhatDanhMucHeThong,
  capNhatNoiDungTinh,
  hienDanhMucHeThong,
  hienNoiDungTinh,
  layCauHinhHeThong,
  layDanhMucHeThong,
  layNoiDungTinh,
  themDanhMucHeThong,
  themNoiDungTinh,
} from "../../../dichvu/dichVuCauHinhHeThongQuanTri";
import "../../../kieudang/cauHinhHeThong.css";

const danhMucRong = { tenDanhMuc: "", moTa: "", trangThai: "HoatDong" };
const noiDungRong = { khoaNoiDung: "", tieuDe: "", loaiNoiDung: "Chính sách", noiDung: "", trangThai: "HoatDong" };

const cauHinhDauGia = [
  ["BuocGiaMacDinh", "Bước giá mặc định", "Số tiền tăng tối thiểu khi tạo phiên đấu giá."],
  ["CuaSoChongSnipingGiay", "Cửa sổ chống sniping", "Nếu có bid trong số giây cuối, hệ thống tự gia hạn."],
  ["ThoiGianGiaHanGiay", "Thời gian gia hạn", "Số giây cộng thêm sau mỗi lần chống sniping."],
  ["SoLanGiaHanToiDa", "Số lần gia hạn tối đa", "Giới hạn chống kéo dài phiên vô hạn."],
];

const cauHinhTaiChinh = [
  ["PhiSanPhanTram", "Phí nền tảng", "Phần trăm phí sàn nếu áp dụng."],
  ["TyLeDatCoc", "Tỷ lệ đặt cọc", "Nghiệp vụ hiện tại: 30%."],
  ["TyLeBoiThuong", "Tỷ lệ bồi thường", "Nghiệp vụ hiện tại: 20%."],
  ["TyLePhiQuanLy", "Tỷ lệ phí quản lý", "Nghiệp vụ hiện tại: 10%."],
];

const cauHinhDonHang = [
  ["ThoiHanThanhToanGio", "Thời hạn thanh toán", "Số giờ người thắng phải thanh toán."],
  ["ThoiHanKhieuNaiNgay", "Thời hạn khiếu nại", "Số ngày người mua có thể khiếu nại."],
];

const cauHinhThongBao = [
  ["BatThongBaoEmail", "Bật Email Notification", "boolean"],
  ["EmailGuiHeThong", "Email gửi hệ thống", "text"],
  ["TenNguoiGuiEmail", "Tên người gửi Email", "text"],
  ["BatThongBaoHeThong", "Bật thông báo trong hệ thống", "boolean"],
  ["BatThongBaoPush", "Bật Push Notification", "boolean"],
  ["BatThongBaoKhiCoBidMoi", "Thông báo khi có bid mới", "boolean"],
  ["BatThongBaoKhiThangDauGia", "Thông báo khi thắng đấu giá", "boolean"],
  ["BatThongBaoKhiDonHangCapNhat", "Thông báo khi đơn hàng cập nhật", "boolean"],
  ["BatThongBaoKhiTranhChapCapNhat", "Thông báo khi tranh chấp cập nhật", "boolean"],
  ["GuiNguoiMuaTraGiaThanhCong", "Gửi cho người mua khi trả giá thành công", "boolean"],
  ["GuiNguoiMuaBiVuotGia", "Gửi cho người mua khi bị vượt giá", "boolean"],
  ["GuiNguoiMuaThangDauGia", "Gửi cho người mua khi thắng đấu giá", "boolean"],
  ["GuiNguoiMuaDonHangCapNhat", "Gửi cho người mua khi đơn hàng cập nhật", "boolean"],
  ["GuiNguoiMuaTranhChapXuLy", "Gửi cho người mua khi tranh chấp được xử lý", "boolean"],
  ["GuiNguoiBanSanPhamDuyetTuChoi", "Gửi cho người bán khi sản phẩm duyệt/từ chối", "boolean"],
  ["GuiNguoiBanCoBid", "Gửi cho người bán khi có người bid", "boolean"],
  ["GuiNguoiBanDonHangMoi", "Gửi cho người bán khi có đơn hàng mới", "boolean"],
  ["GuiNguoiBanCoTranhChap", "Gửi cho người bán khi có tranh chấp", "boolean"],
  ["MauEmailDuyetSanPham", "Mẫu email duyệt sản phẩm", "textarea"],
  ["MauEmailTuChoiSanPham", "Mẫu email từ chối sản phẩm", "textarea"],
  ["MauEmailThangDauGia", "Mẫu email thắng đấu giá", "textarea"],
  ["MauEmailDonHang", "Mẫu email đơn hàng", "textarea"],
  ["MauEmailTranhChap", "Mẫu email tranh chấp", "textarea"],
];

const noiDungMacDinh = [
  ["ChinhSachDauGia", "Chính sách đấu giá", "Chính sách"],
  ["QuyDinhDatCoc", "Quy định đặt cọc", "Quy định"],
  ["QuyDinhXuLyTranhChap", "Quy định xử lý tranh chấp", "Quy định"],
  ["ChinhSachHoanTien", "Chính sách hoàn tiền", "Chính sách"],
  ["DieuKhoanSuDung", "Điều khoản sử dụng", "Điều khoản"],
  ["ChinhSachBaoMat", "Chính sách bảo mật", "Chính sách"],
  ["HuongDanNguoiBan", "Hướng dẫn người bán", "Hướng dẫn"],
  ["HuongDanNguoiMua", "Hướng dẫn người mua", "Hướng dẫn"],
];

const nhanTrangThai = (trangThai) => ({
  HoatDong: "Hoạt động",
  An: "Ẩn",
  DaXoa: "Đã xóa",
  TamAn: "Ẩn",
  DaAn: "Ẩn",
}[trangThai] || trangThai || "-");

const layThongBaoLoi = (err, fallback) => err.response?.data?.thongBao || fallback;
const coSanPham = (item) => Number(item.soSanPham || 0) > 0;
const laTyLe = (khoa) => ["TyLeDatCoc", "TyLeBoiThuong", "TyLePhiQuanLy"].includes(khoa);
const laBoolean = (value) => ["true", "1", "bat", "bật", "co", "có"].includes(String(value || "").toLowerCase());

const hienGiaTri = (khoa, giaTri) => {
  if (giaTri === undefined || giaTri === null || giaTri === "") return "-";
  if (laTyLe(khoa)) return `${Math.round(Number(giaTri) * 100)}%`;
  if (khoa === "PhiSanPhanTram") return `${giaTri}%`;
  return giaTri;
};

function CauHinhHeThongPage() {
  const [tab, setTab] = useState("chung");
  const [cauHinh, setCauHinh] = useState([]);
  const [danhMuc, setDanhMuc] = useState([]);
  const [noiDungTinh, setNoiDungTinh] = useState([]);
  const [forms, setForms] = useState({});
  const [categoryForm, setCategoryForm] = useState(danhMucRong);
  const [editingCategoryId, setEditingCategoryId] = useState(null);
  const [categoryFilter, setCategoryFilter] = useState({ keyword: "", trangThai: "" });
  const [contentForm, setContentForm] = useState(noiDungRong);
  const [editingContentId, setEditingContentId] = useState(null);
  const [previewContent, setPreviewContent] = useState(null);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [processing, setProcessing] = useState(false);
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let huy = false;
    setLoading(true);
    setError("");
    Promise.all([layCauHinhHeThong(), layDanhMucHeThong(), layNoiDungTinh()])
      .then(([cauHinhResult, danhMucResult, noiDungResult]) => {
        if (huy) return;
        const cauHinhData = cauHinhResult || [];
        setCauHinh(cauHinhData);
        setDanhMuc(danhMucResult || []);
        setNoiDungTinh(noiDungResult || []);
        setForms(Object.fromEntries(cauHinhData.map((item) => [
          item.maCauHinh,
          { giaTri: item.giaTri || "", moTa: item.moTa || "" },
        ])));
      })
      .catch((err) => {
        if (!huy) setError(layThongBaoLoi(err, "Không thể tải cấu hình hệ thống."));
      })
      .finally(() => {
        if (!huy) setLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [reloadKey]);

  const cauHinhTheoKhoa = useMemo(() => new Map(cauHinh.map((item) => [item.khoa, item])), [cauHinh]);
  const taiLai = () => setReloadKey((value) => value + 1);

  const capNhatForm = (id, field, value) => {
    setForms((current) => ({ ...current, [id]: { ...(current[id] || {}), [field]: value } }));
  };

  const validateCauHinh = (item) => {
    const giaTri = String(forms[item.maCauHinh]?.giaTri ?? "").trim();
    if (!giaTri) return "Giá trị cấu hình không được để trống.";
    if (["BuocGiaMacDinh", "CuaSoChongSnipingGiay", "ThoiGianGiaHanGiay", "SoLanGiaHanToiDa", "ThoiHanThanhToanGio", "ThoiHanKhieuNaiNgay"].includes(item.khoa)) {
      if (Number.isNaN(Number(giaTri)) || Number(giaTri) <= 0) return "Giá trị cấu hình phải là số lớn hơn 0.";
    }
    if (item.khoa === "PhiSanPhanTram" && (Number.isNaN(Number(giaTri)) || Number(giaTri) < 0 || Number(giaTri) > 100)) {
      return "Phí nền tảng phải nằm trong khoảng 0 đến 100.";
    }
    if (item.khoa === "TyLeDatCoc" && Number(giaTri) !== 0.3) return "Tỷ lệ đặt cọc phải là 0.30 tương ứng 30%.";
    if (item.khoa === "TyLeBoiThuong" && Number(giaTri) !== 0.2) return "Tỷ lệ bồi thường phải là 0.20 tương ứng 20%.";
    if (item.khoa === "TyLePhiQuanLy" && Number(giaTri) !== 0.1) return "Tỷ lệ phí quản lý phải là 0.10 tương ứng 10%.";
    return "";
  };

  const luuCauHinh = async (item) => {
    const loi = validateCauHinh(item);
    if (loi) {
      setError(loi);
      return;
    }
    if (!window.confirm(`Xác nhận cập nhật cấu hình ${item.khoa}?`)) return;
    setProcessing(true);
    setMessage("");
    setError("");
    try {
      const result = await capNhatCauHinhHeThong(item.maCauHinh, forms[item.maCauHinh]);
      setMessage(result?.thongBao || "Đã cập nhật cấu hình.");
      taiLai();
    } catch (err) {
      setError(layThongBaoLoi(err, "Cập nhật cấu hình thất bại."));
    } finally {
      setProcessing(false);
    }
  };

  const renderConfigGroup = (title, description, keys) => (
    <section className="config-panel">
      <div className="config-section-title">
        <div>
          <h2>{title}</h2>
          <p>{description}</p>
        </div>
      </div>
      <div className="config-fields">
        {keys.map(([khoa, label, hint]) => {
          const item = cauHinhTheoKhoa.get(khoa);
          if (!item) {
            return (
              <article className="config-field is-missing" key={khoa}>
                <div>
                  <strong>{label}</strong>
                  <small>{khoa}</small>
                </div>
                <p>Chưa có cấu hình trong bảng CauHinhHeThong.</p>
              </article>
            );
          }
          return (
            <article className="config-field" key={khoa}>
              <div>
                <strong>{label}</strong>
                <small>{khoa} · {hint}</small>
              </div>
              <input
                value={forms[item.maCauHinh]?.giaTri || ""}
                onChange={(event) => capNhatForm(item.maCauHinh, "giaTri", event.target.value)}
              />
              <input
                value={forms[item.maCauHinh]?.moTa || ""}
                onChange={(event) => capNhatForm(item.maCauHinh, "moTa", event.target.value)}
                placeholder="Mô tả"
              />
              <button type="button" disabled={processing} onClick={() => luuCauHinh(item)}>Lưu</button>
            </article>
          );
        })}
      </div>
    </section>
  );

  const cauHinhNoiBat = [
    ["PhiSanPhanTram", "Phí nền tảng"],
    ["TyLeDatCoc", "Tỷ lệ đặt cọc"],
    ["TyLeBoiThuong", "Tỷ lệ bồi thường"],
    ["TyLePhiQuanLy", "Phí quản lý"],
    ["CuaSoChongSnipingGiay", "Anti-sniping"],
    ["ThoiHanThanhToanGio", "Thời hạn thanh toán"],
  ];

  const luuDanhMuc = async (event) => {
    event.preventDefault();
    if (!categoryForm.tenDanhMuc.trim()) {
      setError("Tên danh mục không được để trống.");
      return;
    }
    const trungTen = danhMuc.some((item) => item.maDanhMuc !== editingCategoryId
      && item.trangThai === "HoatDong"
      && item.tenDanhMuc.trim().toLowerCase() === categoryForm.tenDanhMuc.trim().toLowerCase());
    if (trungTen && categoryForm.trangThai === "HoatDong") {
      setError("Tên danh mục đang hoạt động đã tồn tại.");
      return;
    }
    if (!window.confirm(editingCategoryId ? "Xác nhận cập nhật danh mục?" : "Xác nhận thêm danh mục?")) return;
    setProcessing(true);
    setError("");
    try {
      const payload = { ...categoryForm, tenDanhMuc: categoryForm.tenDanhMuc.trim() };
      const result = editingCategoryId
        ? await capNhatDanhMucHeThong(editingCategoryId, payload)
        : await themDanhMucHeThong(payload);
      setMessage(result?.thongBao || "Đã lưu danh mục.");
      setEditingCategoryId(null);
      setCategoryForm(danhMucRong);
      taiLai();
    } catch (err) {
      setError(layThongBaoLoi(err, "Không thể lưu danh mục."));
    } finally {
      setProcessing(false);
    }
  };

  const chonSuaDanhMuc = (item) => {
    setEditingCategoryId(item.maDanhMuc);
    setCategoryForm({ tenDanhMuc: item.tenDanhMuc || "", moTa: item.moTa || "", trangThai: item.trangThai || "HoatDong" });
  };

  const doiTrangThaiDanhMuc = async (item, an) => {
    if (!window.confirm(`${an ? "Ẩn" : "Hiện"} danh mục "${item.tenDanhMuc}"?`)) return;
    setProcessing(true);
    setError("");
    try {
      const result = an ? await anDanhMucHeThong(item.maDanhMuc) : await hienDanhMucHeThong(item.maDanhMuc);
      setMessage(result?.thongBao || "Đã cập nhật danh mục.");
      taiLai();
    } catch (err) {
      setError(layThongBaoLoi(err, coSanPham(item) ? "Danh mục đang được sử dụng, chỉ có thể ẩn." : "Không thể cập nhật danh mục."));
    } finally {
      setProcessing(false);
    }
  };

  const danhMucDaLoc = danhMuc.filter((item) => {
    const dungTen = !categoryFilter.keyword || item.tenDanhMuc.toLowerCase().includes(categoryFilter.keyword.toLowerCase());
    const dungTrangThai = !categoryFilter.trangThai || item.trangThai === categoryFilter.trangThai;
    return dungTen && dungTrangThai;
  });

  const chonMauNoiDung = (event) => {
    const mau = noiDungMacDinh.find(([khoa]) => khoa === event.target.value);
    if (!mau) return;
    setContentForm((current) => ({ ...current, khoaNoiDung: mau[0], tieuDe: mau[1], loaiNoiDung: mau[2] }));
  };

  const luuNoiDung = async (event) => {
    event.preventDefault();
    if (!contentForm.khoaNoiDung.trim() || !contentForm.tieuDe.trim() || !contentForm.noiDung.trim()) {
      setError("Nội dung tĩnh phải có khóa, tiêu đề và nội dung.");
      return;
    }
    setProcessing(true);
    setError("");
    try {
      const result = editingContentId
        ? await capNhatNoiDungTinh(editingContentId, contentForm)
        : await themNoiDungTinh(contentForm);
      setMessage(result?.thongBao || "Đã lưu nội dung tĩnh.");
      setEditingContentId(null);
      setContentForm(noiDungRong);
      taiLai();
    } catch (err) {
      setError(layThongBaoLoi(err, "Không thể lưu nội dung tĩnh."));
    } finally {
      setProcessing(false);
    }
  };

  const chonSuaNoiDung = (item) => {
    setEditingContentId(item.maNoiDung);
    setContentForm({
      khoaNoiDung: item.khoaNoiDung || "",
      tieuDe: item.tieuDe || "",
      loaiNoiDung: item.loaiNoiDung || "Chính sách",
      noiDung: item.noiDung || "",
      trangThai: item.trangThai || "HoatDong",
    });
  };

  const doiTrangThaiNoiDung = async (item, an) => {
    if (!window.confirm(`${an ? "Ẩn" : "Hiện"} nội dung "${item.tieuDe}"?`)) return;
    setProcessing(true);
    setError("");
    try {
      const result = an ? await anNoiDungTinh(item.maNoiDung) : await hienNoiDungTinh(item.maNoiDung);
      setMessage(result?.thongBao || "Đã cập nhật nội dung tĩnh.");
      taiLai();
    } catch (err) {
      setError(layThongBaoLoi(err, "Không thể cập nhật nội dung tĩnh."));
    } finally {
      setProcessing(false);
    }
  };

  return (
    <main className="config-page">
      <header className="config-header">
        <div>
          <span>ADMIN CONFIG</span>
          <h1>Cấu hình hệ thống</h1>
          <p>Quản lý tham số vận hành, thông báo, danh mục sản phẩm và nội dung tĩnh của hệ thống đấu giá.</p>
        </div>
        <button type="button" onClick={taiLai}>Làm mới</button>
      </header>

      {message && <div className="config-message"><span>{message}</span><button type="button" onClick={() => setMessage("")}>Đóng</button></div>}
      {error && <div className="config-error"><span>{error}</span><button type="button" onClick={() => setError("")}>Đóng</button></div>}

      <section className="config-stats">
        {cauHinhNoiBat.map(([khoa, label]) => {
          const item = cauHinhTheoKhoa.get(khoa);
          return (
            <article key={khoa}>
              <span>{label}</span>
              <strong>{loading ? "..." : hienGiaTri(khoa, item?.giaTri)}</strong>
              <small>{khoa}</small>
            </article>
          );
        })}
      </section>

      <nav className="config-tabs">
        {[
          ["chung", "Cấu hình chung"],
          ["thongbao", "Thông báo"],
          ["danhmuc", "Danh mục sản phẩm"],
          ["noidung", "Nội dung tĩnh"],
        ].map(([key, label]) => (
          <button key={key} type="button" className={tab === key ? "active" : ""} onClick={() => setTab(key)}>{label}</button>
        ))}
      </nav>

      {loading && <div className="config-card config-empty">Đang tải dữ liệu cấu hình...</div>}

      {!loading && tab === "chung" && (
        <>
          {renderConfigGroup("Cấu hình đấu giá", "Thiết lập bước giá và chống sniping cho phiên đấu giá.", cauHinhDauGia)}
          {renderConfigGroup("Cấu hình tài chính", "Giữ đúng nghiệp vụ đặt cọc 30%, bồi thường 20%, phí quản lý 10%.", cauHinhTaiChinh)}
          {renderConfigGroup("Cấu hình đơn hàng/tranh chấp", "Quy định thời hạn thanh toán và khiếu nại.", cauHinhDonHang)}
          <section className="config-card">
            <div className="config-section-title">
              <div>
                <h2>Danh sách cấu hình chi tiết</h2>
                <p>Có thể chỉnh giá trị và mô tả từng khóa cấu hình.</p>
              </div>
            </div>
            <div className="config-table-wrap">
              <table className="config-table">
                <thead><tr><th>Mã</th><th>Khóa cấu hình</th><th>Giá trị</th><th>Mô tả</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
                <tbody>{cauHinh.map((item) => (
                  <tr key={item.maCauHinh}>
                    <td>#{item.maCauHinh}</td>
                    <td><strong>{item.khoa}</strong><small>{hienGiaTri(item.khoa, item.giaTri)}</small></td>
                    <td><input value={forms[item.maCauHinh]?.giaTri || ""} onChange={(event) => capNhatForm(item.maCauHinh, "giaTri", event.target.value)} /></td>
                    <td><input value={forms[item.maCauHinh]?.moTa || ""} onChange={(event) => capNhatForm(item.maCauHinh, "moTa", event.target.value)} /></td>
                    <td><span className="config-badge">{nhanTrangThai(item.trangThai)}</span></td>
                    <td><button type="button" disabled={processing} onClick={() => luuCauHinh(item)}>Lưu</button></td>
                  </tr>
                ))}</tbody>
              </table>
            </div>
          </section>
        </>
      )}

      {!loading && tab === "thongbao" && (
        <section className="config-card">
          <div className="config-section-title">
            <div>
              <h2>Thông báo hệ thống</h2>
              <p>Cấu hình này dùng để chuẩn bị cho chức năng gửi thông báo.</p>
            </div>
          </div>
          <div className="config-fields">
            {cauHinhThongBao.map(([khoa, label, type]) => {
              const item = cauHinhTheoKhoa.get(khoa);
              if (!item) return <article className="config-field is-missing" key={khoa}><div><strong>{label}</strong><small>{khoa}</small></div><p>Chưa có cấu hình trong SQL.</p></article>;
              return (
                <article className={type === "textarea" ? "config-field config-field--wide" : "config-field"} key={khoa}>
                  <div><strong>{label}</strong><small>{khoa}</small></div>
                  {type === "boolean" ? (
                    <label className="config-switch"><input type="checkbox" checked={laBoolean(forms[item.maCauHinh]?.giaTri)} onChange={(event) => capNhatForm(item.maCauHinh, "giaTri", event.target.checked ? "true" : "false")} /><span /></label>
                  ) : type === "textarea" ? (
                    <textarea rows={4} value={forms[item.maCauHinh]?.giaTri || ""} onChange={(event) => capNhatForm(item.maCauHinh, "giaTri", event.target.value)} />
                  ) : (
                    <input value={forms[item.maCauHinh]?.giaTri || ""} onChange={(event) => capNhatForm(item.maCauHinh, "giaTri", event.target.value)} />
                  )}
                  <input value={forms[item.maCauHinh]?.moTa || ""} onChange={(event) => capNhatForm(item.maCauHinh, "moTa", event.target.value)} placeholder="Mô tả" />
                  <button type="button" disabled={processing} onClick={() => luuCauHinh(item)}>Lưu</button>
                </article>
              );
            })}
          </div>
        </section>
      )}

      {!loading && tab === "danhmuc" && (
        <section className="config-grid">
          <article className="config-card">
            <div className="config-section-title"><div><h2>{editingCategoryId ? "Sửa danh mục" : "Thêm danh mục"}</h2><p>Tên danh mục bắt buộc, trạng thái mặc định là Hoạt động.</p></div></div>
            <form className="config-category-form" onSubmit={luuDanhMuc}>
              <label>Tên danh mục<input value={categoryForm.tenDanhMuc} onChange={(event) => setCategoryForm((current) => ({ ...current, tenDanhMuc: event.target.value }))} /></label>
              <label>Trạng thái<select value={categoryForm.trangThai} onChange={(event) => setCategoryForm((current) => ({ ...current, trangThai: event.target.value }))}><option value="HoatDong">Hoạt động</option><option value="An">Ẩn</option><option value="DaXoa">Đã xóa</option></select></label>
              <label className="config-category-form__wide">Mô tả<textarea rows={3} value={categoryForm.moTa} onChange={(event) => setCategoryForm((current) => ({ ...current, moTa: event.target.value }))} /></label>
              <div className="config-actions"><button type="submit" disabled={processing}>{editingCategoryId ? "Cập nhật danh mục" : "Thêm danh mục"}</button>{editingCategoryId && <button type="button" onClick={() => { setEditingCategoryId(null); setCategoryForm(danhMucRong); }}>Hủy sửa</button>}</div>
            </form>
          </article>
          <article className="config-card">
            <div className="config-section-title"><div><h2>Danh sách danh mục</h2><p>Tổng {danhMucDaLoc.length.toLocaleString("vi-VN")} danh mục.</p></div></div>
            <div className="config-filters">
              <input placeholder="Tìm theo tên danh mục" value={categoryFilter.keyword} onChange={(event) => setCategoryFilter((current) => ({ ...current, keyword: event.target.value }))} />
              <select value={categoryFilter.trangThai} onChange={(event) => setCategoryFilter((current) => ({ ...current, trangThai: event.target.value }))}><option value="">Tất cả trạng thái</option><option value="HoatDong">Hoạt động</option><option value="An">Ẩn</option><option value="DaXoa">Đã xóa</option></select>
            </div>
            <div className="config-category-list">
              {danhMucDaLoc.map((item) => (
                <article key={item.maDanhMuc} className={item.trangThai !== "HoatDong" ? "is-muted" : ""}>
                  <div><strong>{item.tenDanhMuc}</strong><span>{item.moTa || "Không có mô tả"}</span><small>{nhanTrangThai(item.trangThai)} · {coSanPham(item) ? `Đang dùng ${item.soSanPham} sản phẩm` : "Chưa có sản phẩm"} · Tạo: {item.ngayTao ? new Date(item.ngayTao).toLocaleDateString("vi-VN") : "-"}</small></div>
                  <div><button type="button" onClick={() => chonSuaDanhMuc(item)} disabled={processing || item.trangThai === "DaXoa"}>Sửa</button>{item.trangThai === "HoatDong" ? <button type="button" onClick={() => doiTrangThaiDanhMuc(item, true)} disabled={processing}>Ẩn</button> : <button type="button" onClick={() => doiTrangThaiDanhMuc(item, false)} disabled={processing || item.trangThai === "DaXoa"}>Hiện</button>}</div>
                </article>
              ))}
              {danhMucDaLoc.length === 0 && <div className="config-empty">Không có danh mục phù hợp.</div>}
            </div>
          </article>
        </section>
      )}

      {!loading && tab === "noidung" && (
        <section className="config-grid config-grid--content">
          <article className="config-card">
            <div className="config-section-title"><div><h2>{editingContentId ? "Sửa nội dung tĩnh" : "Thêm nội dung tĩnh"}</h2><p>Textarea thường, có thể nâng cấp rich text editor sau.</p></div></div>
            <form className="config-category-form" onSubmit={luuNoiDung}>
              <label>Mẫu nhanh<select value="" onChange={chonMauNoiDung}><option value="">Chọn mẫu nội dung</option>{noiDungMacDinh.map(([khoa, tieuDe]) => <option value={khoa} key={khoa}>{tieuDe}</option>)}</select></label>
              <label>Trạng thái<select value={contentForm.trangThai} onChange={(event) => setContentForm((current) => ({ ...current, trangThai: event.target.value }))}><option value="HoatDong">Hoạt động</option><option value="An">Ẩn</option><option value="DaXoa">Đã xóa</option></select></label>
              <label>Khóa nội dung<input value={contentForm.khoaNoiDung} onChange={(event) => setContentForm((current) => ({ ...current, khoaNoiDung: event.target.value }))} /></label>
              <label>Loại nội dung<input value={contentForm.loaiNoiDung} onChange={(event) => setContentForm((current) => ({ ...current, loaiNoiDung: event.target.value }))} /></label>
              <label className="config-category-form__wide">Tiêu đề<input value={contentForm.tieuDe} onChange={(event) => setContentForm((current) => ({ ...current, tieuDe: event.target.value }))} /></label>
              <label className="config-category-form__wide">Nội dung<textarea rows={9} value={contentForm.noiDung} onChange={(event) => setContentForm((current) => ({ ...current, noiDung: event.target.value }))} /></label>
              <div className="config-actions"><button type="submit" disabled={processing}>{editingContentId ? "Cập nhật nội dung" : "Thêm nội dung"}</button>{editingContentId && <button type="button" onClick={() => { setEditingContentId(null); setContentForm(noiDungRong); }}>Hủy sửa</button>}</div>
            </form>
          </article>
          <article className="config-card">
            <div className="config-section-title"><div><h2>Danh sách nội dung tĩnh</h2><p>Quản lý chính sách, quy định, điều khoản và hướng dẫn.</p></div></div>
            <div className="config-category-list">
              {noiDungTinh.map((item) => (
                <article key={item.maNoiDung} className={item.trangThai !== "HoatDong" ? "is-muted" : ""}>
                  <div><strong>{item.tieuDe}</strong><span>{item.khoaNoiDung} · {item.loaiNoiDung}</span><small>{nhanTrangThai(item.trangThai)} · Cập nhật: {item.ngayCapNhat ? new Date(item.ngayCapNhat).toLocaleString("vi-VN") : "-"}</small></div>
                  <div><button type="button" onClick={() => setPreviewContent(item)}>Xem trước</button><button type="button" onClick={() => chonSuaNoiDung(item)}>Sửa</button>{item.trangThai === "HoatDong" ? <button type="button" onClick={() => doiTrangThaiNoiDung(item, true)}>Ẩn</button> : <button type="button" onClick={() => doiTrangThaiNoiDung(item, false)}>Hiện</button>}</div>
                </article>
              ))}
              {noiDungTinh.length === 0 && <div className="config-empty">Chưa có nội dung tĩnh. Nếu chưa có bảng NoiDungTinh, hãy chạy script SQL được cung cấp.</div>}
            </div>
          </article>
        </section>
      )}

      {previewContent && (
        <div className="config-modal" role="dialog" aria-modal="true">
          <article>
            <header><div><span>{previewContent.loaiNoiDung}</span><h2>{previewContent.tieuDe}</h2></div><button type="button" onClick={() => setPreviewContent(null)}>Đóng</button></header>
            <pre>{previewContent.noiDung}</pre>
          </article>
        </div>
      )}
    </main>
  );
}

export default CauHinhHeThongPage;
