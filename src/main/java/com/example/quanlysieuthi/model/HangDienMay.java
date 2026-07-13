package com.example.quanlysieuthi.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HangDienMay extends HangHoa {

    private int thoiGianBaoHanh;
    private double congSuat;

    public HangDienMay(String maHang, String tenHang, int soLuongTon, double donGia,
                       int thoiGianBaoHanh, double congSuat) {
        super(maHang, tenHang, soLuongTon, donGia);
        this.thoiGianBaoHanh = thoiGianBaoHanh;
        this.congSuat = congSuat;
    }

    @Override
    public double tinhTienVAT() {
        return getDonGia() * 0.10;
    }

    @Override
    public String danhGiaBanBuon() {
        if (getSoLuongTon() < 3) {
            return "Bán được";
        }
        return "Không đánh giá";
    }

    @Override
    public String getLoaiHang() {
        return "DIEN_MAY";
    }
}
