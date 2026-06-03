import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import AuctionService from '../services/AuctionService';

const CreateAuctionPage = () => {
  const navigate = useNavigate();

  // Các State quản lý dữ liệu nhập vào form
  const [formData, setFormData] = useState({
    title: '',
    category: 'Đồng hồ xa xỉ', // Cập nhật lại value để map với DB (Tên danh mục)
    condition: '',
    description: '',
    startingPrice: '',
    reservePrice: '',
    duration: '3',
    artist: ''
  });

  const [uploadedImages, setUploadedImages] = useState([]);
  const [loading, setLoading] = useState(false);

  // Hàm cập nhật state khi người dùng gõ
  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  // Giả lập chức năng Upload Ảnh (Tối đa 4 ảnh)
  const handleUploadSimulator = () => {
    if (uploadedImages.length >= 4) {
      toast.error('Chỉ được tải lên tối đa 4 ảnh!');
      return;
    }

    const mockImageLinks = [
      "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600&q=80",
      "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=600&q=80",
      "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=600&q=80",
      "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=600&q=80"
    ];

    const pickedImg = mockImageLinks[uploadedImages.length];
    setUploadedImages(prev => [...prev, pickedImg]);
  };

  // Xử lý gửi Form
  const handleSubmit = async (e) => {
    e.preventDefault();

    // Nếu chưa up ảnh, cảnh báo (Tạm thời bỏ qua nếu Backend chưa thiết kế cột lưu ảnh list)
    if (uploadedImages.length === 0) {
      // toast.error('Vui lòng tải lên ít nhất 1 hình ảnh sản phẩm.');
      // return;
    }

    setLoading(true);

    try {
      // Map Dữ liệu từ form sang DTO Backend yêu cầu
      const payload = {
        tenSanPham: formData.title,
        tenDanhMuc: formData.category,
        tinhTrang: formData.condition,
        moTa: formData.description,
        giaKhoiDiem: parseFloat(formData.startingPrice),
        giaMuaDut: formData.reservePrice ? parseFloat(formData.reservePrice) : null,
        thoiGianDauGiaNgay: parseInt(formData.duration),
        thuongHieu: formData.artist
      };

      // GỌI API
      const response = await AuctionService.createAuction(payload);

      toast.success(response.data.thongBao || 'Tạo đấu giá thành công! Đang chờ duyệt.');
      navigate('/queue'); // Đẩy người dùng về Hàng đợi đấu giá để họ thấy sp của mình
    } catch (error) {
      console.error("Lỗi tạo đấu giá:", error);
      const errorMsg = error.response?.data?.thongBao || 'Có lỗi xảy ra, vui lòng thử lại!';
      toast.error(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <h2 className="section-title" style={{ marginBottom: '0.5rem' }}>Đăng Phòng Đấu Giá Mới</h2>
      <p className="section-subtitle">Điền thông tin tài sản của bạn để ban quản trị kiểm duyệt và đưa lên sàn đấu giá tự động.</p>

      {/* FORM CONTAINER */}
      <div className="glass-card glass-card-accent" style={{ maxWidth: '800px', margin: '0 auto' }}>
        <form onSubmit={handleSubmit}>

          <div className="form-group">
            <label>Tên sản phẩm/tác phẩm đấu giá</label>
            <input
              type="text"
              name="title"
              className="form-control"
              placeholder="Ví dụ: Rolex Submariner Date 126610LN Gold"
              value={formData.title}
              onChange={handleInputChange}
              required
            />
          </div>

          <div className="form-grid-2">
            <div className="form-group">
              <label>Danh mục tài sản</label>
              <select
                name="category"
                className="form-control"
                value={formData.category}
                onChange={handleInputChange}
                required
              >
                {/* Value phải khớp với dữ liệu có sẵn trong DB Bảng DanhMuc */}
                <option value="Đồng hồ xa xỉ">Đồng hồ xa xỉ</option>
                <option value="Giày Sneaker">Giày Sneaker</option>
                <option value="Mỹ thuật số">Mỹ thuật số</option>
                <option value="Đồ sưu tầm">Đồ sưu tầm</option>
                <option value="Siêu xe thể thao">Siêu xe thể thao</option>
              </select>
            </div>
            <div className="form-group">
              <label>Tình trạng vật phẩm</label>
              <input
                type="text"
                name="condition"
                className="form-control"
                placeholder="Ví dụ: Nguyên đai linh kiện (99%)"
                value={formData.condition}
                onChange={handleInputChange}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label>Mô tả chi tiết sản phẩm</label>
            <textarea
              name="description"
              className="form-control"
              placeholder="Viết vài dòng mô tả tình trạng, lịch sử, các chứng thư xác minh..."
              value={formData.description}
              onChange={handleInputChange}
              required
            ></textarea>
          </div>

          <div className="form-grid-2">
            <div className="form-group">
              <label>Giá khởi điểm ($)</label>
              <input
                type="number"
                name="startingPrice"
                className="form-control"
                placeholder="1000"
                min="1"
                value={formData.startingPrice}
                onChange={handleInputChange}
                required
              />
            </div>
            <div className="form-group">
              <label>Giá mua đứt kỳ vọng (Tuỳ chọn - $)</label>
              <input
                type="number"
                name="reservePrice"
                className="form-control"
                placeholder="3000"
                min="1"
                value={formData.reservePrice}
                onChange={handleInputChange}
              />
            </div>
          </div>

          <div className="form-grid-2">
            <div className="form-group">
              <label>Thời gian đấu giá (Ngày)</label>
              <select
                name="duration"
                className="form-control"
                value={formData.duration}
                onChange={handleInputChange}
              >
                <option value="1">1 ngày (Live nhanh)</option>
                <option value="3">3 ngày (Khuyên dùng)</option>
                <option value="5">5 ngày</option>
                <option value="7">7 ngày</option>
              </select>
            </div>
            <div className="form-group">
              <label>Nghệ sĩ / Thương hiệu chế tác</label>
              <input
                type="text"
                name="artist"
                className="form-control"
                placeholder="Ví dụ: Rolex / Audemars Piguet"
                value={formData.artist}
                onChange={handleInputChange}
                required
              />
            </div>
          </div>

          {/* VÙNG UPLOAD ẢNH MÔ PHỎNG */}
          <div className="form-group">
            <label>Hình ảnh tài sản đấu giá (Upload tối đa 4 ảnh)</label>
            <div className="upload-zone" onClick={handleUploadSimulator}>
              <svg viewBox="0 0 24 24">
                <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                <circle cx="8.5" cy="8.5" r="1.5"></circle>
                <polyline points="21 15 16 10 5 21"></polyline>
              </svg>
              <h4>Kéo thả hình ảnh vào đây hoặc nhấp để chọn</h4>
              <p>Hỗ trợ định dạng JPG, PNG, WebP kích cỡ lớn hơn 1000px</p>
            </div>

            {uploadedImages.length > 0 && (
              <div className="uploaded-previews">
                {uploadedImages.map((img, idx) => (
                  <img key={idx} src={img} alt={`Preview ${idx}`} className="upload-thumb" />
                ))}
              </div>
            )}
          </div>

          <div style={{ display: 'flex', gap: '1rem', justifyContent: 'flex-end', marginTop: '2rem' }}>
            <button type="button" className="btn btn-outline" onClick={() => navigate(-1)} disabled={loading}>Hủy bỏ</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Đang xử lý...' : 'Gửi Đăng Duyệt'}
            </button>
          </div>

        </form>
      </div>
    </div>
  );
};

export default CreateAuctionPage;