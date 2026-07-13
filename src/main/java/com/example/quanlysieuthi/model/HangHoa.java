package com.example.quanlysieuthi.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class HangHoa {

    private String maHang;
    private String tenHang;
    private int soLuongTon;
    private double donGia;

    protected HangHoa(String maHang, String tenHang, int soLuongTon, double donGia) {
        this.maHang = maHang;
        this.tenHang = tenHang;
        this.soLuongTon = soLuongTon;
        this.donGia = donGia;
    }

    public abstract double tinhTienVAT();

    public abstract String danhGiaBanBuon();

    public abstract String getLoaiHang();
}
