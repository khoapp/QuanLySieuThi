package com.example.quanlysieuthi.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class HangHoaResponse {

    private String loaiHang;
    private String maHang;
    private String tenHang;
    private int soLuongTon;
    private double donGia;
    private double tienVAT;
    private String danhGia;

    private LocalDate ngaySanXuat;
    private LocalDate ngayHetHan;
    private String nhaCungCap;

    private Integer thoiGianBaoHanh;
    private Double congSuat;

    private String nhaSanXuat;
    private LocalDate ngayNhapKho;
}
