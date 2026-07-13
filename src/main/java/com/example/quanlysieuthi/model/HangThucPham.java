package com.example.quanlysieuthi.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class HangThucPham extends HangHoa {

    private LocalDate ngaySanXuat;
    private LocalDate ngayHetHan;
    private String nhaCungCap;

    public HangThucPham(String maHang, String tenHang, int soLuongTon, double donGia,
                        LocalDate ngaySanXuat, LocalDate ngayHetHan, String nhaCungCap) {
        super(maHang, tenHang, soLuongTon, donGia);
        this.ngaySanXuat = ngaySanXuat;
        this.ngayHetHan = ngayHetHan;
        this.nhaCungCap = nhaCungCap;
    }

    @Override
    public double tinhTienVAT() {
        return getDonGia() * 0.05;
    }

    @Override
    public String danhGiaBanBuon() {
        if (ngayHetHan != null && getSoLuongTon() > 0 && LocalDate.now().isAfter(ngayHetHan)) {
            return "Khó bán";
        }
        return "Không đánh giá";
    }

    @Override
    public String getLoaiHang() {
        return "THUC_PHAM";
    }
}
