package com.example.quanlysieuthi.service;

import com.example.quanlysieuthi.dto.HangHoaRequest;
import com.example.quanlysieuthi.dto.HangHoaResponse;
import com.example.quanlysieuthi.exception.BusinessException;
import com.example.quanlysieuthi.model.HangDienMay;
import com.example.quanlysieuthi.model.HangHoa;
import com.example.quanlysieuthi.model.HangSanhSu;
import com.example.quanlysieuthi.model.HangThucPham;
import com.example.quanlysieuthi.repository.KhoHangRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class KhoHangService {

    private final KhoHangRepository khoHangRepository;

    @Transactional
    public HangHoaResponse themHangHoa(HangHoaRequest req) {
        validateLoLoaiHang(req);
        if (khoHangRepository.existsByMaHang(req.getMaHang())) {
            throw new BusinessException("Mã hàng '" + req.getMaHang() + "' đã tồn tại trong kho!");
        }
        HangHoa hangHoa = taoHangHoa(req);
        khoHangRepository.save(hangHoa);
        return toResponse(hangHoa);
    }

    @Transactional
    public HangHoaResponse capNhatHangHoa(String maHang, HangHoaRequest req) {
        HangHoa hangHoaCu = khoHangRepository.findByMaHang(maHang)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hàng hóa có mã '" + maHang + "'"));

        validateLoLoaiHang(req);
        if (!hangHoaCu.getLoaiHang().equalsIgnoreCase(req.getLoaiHang())) {
            throw new BusinessException("Không thể đổi loại hàng khi cập nhật. Hãy xóa và tạo lại nếu cần.");
        }
        if (!hangHoaCu.getMaHang().equalsIgnoreCase(req.getMaHang())
                && khoHangRepository.existsByMaHang(req.getMaHang())) {
            throw new BusinessException("Mã hàng '" + req.getMaHang() + "' đã tồn tại trong kho!");
        }

        HangHoa hangHoaMoi = taoHangHoa(req);

        if (!hangHoaCu.getMaHang().equalsIgnoreCase(req.getMaHang())) {
            khoHangRepository.deleteByMaHang(maHang);
            khoHangRepository.save(hangHoaMoi);
        } else {
            khoHangRepository.update(hangHoaMoi);
        }
        return toResponse(hangHoaMoi);
    }

    @Transactional
    public void xoaHangHoa(String maHang) {
        if (!khoHangRepository.deleteByMaHang(maHang)) {
            throw new BusinessException("Không tìm thấy hàng hóa có mã '" + maHang + "'");
        }
    }

    public List<HangHoaResponse> layDanhSach() {
        return khoHangRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public HangHoaResponse layChiTiet(String maHang) {
        HangHoa hangHoa = khoHangRepository.findByMaHang(maHang)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hàng hóa có mã '" + maHang + "'"));
        return toResponse(hangHoa);
    }

    public List<HangHoaResponse> timKiem(String keyword, LocalDate ngayNhapKho) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        List<HangHoa> source;
        if (hasKeyword) {
            source = khoHangRepository.search(keyword);
        } else if (ngayNhapKho != null) {
            source = khoHangRepository.findByNgayNhapKho(ngayNhapKho);
        } else {
            source = khoHangRepository.findAll();
        }

        Stream<HangHoa> stream = source.stream();
        if (ngayNhapKho != null) {
            stream = stream.filter(h -> {
                if (h instanceof HangSanhSu) {
                    return ngayNhapKho.equals(((HangSanhSu) h).getNgayNhapKho());
                }
                return true;
            });
        }
        return stream
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private void validateLoLoaiHang(HangHoaRequest req) {
        if (req.getLoaiHang() == null || req.getLoaiHang().isBlank()) {
            throw new BusinessException("Loại hàng không được để trống");
        }
    }

    private HangHoa taoHangHoa(HangHoaRequest req) {
        String loaiHang = req.getLoaiHang().toUpperCase();
        switch (loaiHang) {
            case "THUC_PHAM":
                return taoHangThucPham(req);
            case "DIEN_MAY":
                return taoHangDienMay(req);
            case "SANH_SU":
                return taoHangSanhSu(req);
            default:
                throw new BusinessException("Loại hàng không hợp lệ: " + req.getLoaiHang());
        }
    }

    private HangThucPham taoHangThucPham(HangHoaRequest req) {
        if (req.getNgaySanXuat() == null) throw new BusinessException("Ngày sản xuất không được để trống");
        if (req.getNgayHetHan() == null) throw new BusinessException("Ngày hết hạn không được để trống");
        if (req.getNhaCungCap() == null || req.getNhaCungCap().isBlank()) {
            throw new BusinessException("Nhà cung cấp không được để trống");
        }
        if (req.getNgayHetHan().isBefore(req.getNgaySanXuat())) {
            throw new BusinessException("Ngày hết hạn phải >= ngày sản xuất");
        }

        return new HangThucPham(
                req.getMaHang(), req.getTenHang(), req.getSoLuongTon(), req.getDonGia(),
                req.getNgaySanXuat(), req.getNgayHetHan(), req.getNhaCungCap()
        );
    }

    private HangDienMay taoHangDienMay(HangHoaRequest req) {
        if (req.getThoiGianBaoHanh() == null || req.getThoiGianBaoHanh() <= 0) {
            throw new BusinessException("Thời gian bảo hành phải > 0 tháng");
        }
        if (req.getCongSuat() == null || req.getCongSuat() <= 0) {
            throw new BusinessException("Công suất phải > 0 KW");
        }

        return new HangDienMay(
                req.getMaHang(), req.getTenHang(), req.getSoLuongTon(), req.getDonGia(),
                req.getThoiGianBaoHanh(), req.getCongSuat()
        );
    }

    private HangSanhSu taoHangSanhSu(HangHoaRequest req) {
        if (req.getNhaSanXuat() == null || req.getNhaSanXuat().isBlank()) {
            throw new BusinessException("Nhà sản xuất không được để trống");
        }
        if (req.getNgayNhapKho() == null) {
            throw new BusinessException("Ngày nhập kho không được để trống");
        }

        return new HangSanhSu(
                req.getMaHang(), req.getTenHang(), req.getSoLuongTon(), req.getDonGia(),
                req.getNhaSanXuat(), req.getNgayNhapKho()
        );
    }

    private HangHoaResponse toResponse(HangHoa h) {
        HangHoaResponse.HangHoaResponseBuilder builder = HangHoaResponse.builder()
                .loaiHang(h.getLoaiHang())
                .maHang(h.getMaHang())
                .tenHang(h.getTenHang())
                .soLuongTon(h.getSoLuongTon())
                .donGia(h.getDonGia())
                .tienVAT(h.tinhTienVAT())
                .danhGia(h.danhGiaBanBuon());

        if (h instanceof HangThucPham) {
            HangThucPham tp = (HangThucPham) h;
            builder.ngaySanXuat(tp.getNgaySanXuat())
                    .ngayHetHan(tp.getNgayHetHan())
                    .nhaCungCap(tp.getNhaCungCap());
        } else if (h instanceof HangDienMay) {
            HangDienMay dm = (HangDienMay) h;
            builder.thoiGianBaoHanh(dm.getThoiGianBaoHanh())
                    .congSuat(dm.getCongSuat());
        } else if (h instanceof HangSanhSu) {
            HangSanhSu ss = (HangSanhSu) h;
            builder.nhaSanXuat(ss.getNhaSanXuat())
                    .ngayNhapKho(ss.getNgayNhapKho());
        }

        return builder.build();
    }
}
