package com.example.quanlysieuthi.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class HangHoaRequest {

    @NotBlank(message = "Loại hàng không được để trống")
    private String loaiHang;

    @NotBlank(message = "Mã hàng không được để trống")
    private String maHang;

    @NotBlank(message = "Tên hàng không được để trống")
    private String tenHang;

    @Min(value = 0, message = "Số lượng tồn phải >= 0")
    private int soLuongTon;

    @Positive(message = "Đơn giá phải > 0")
    private double donGia;

    private LocalDate ngaySanXuat;
    private LocalDate ngayHetHan;
    private String nhaCungCap;
    private Integer thoiGianBaoHanh;
    private Double congSuat;
    private String nhaSanXuat;
    private LocalDate ngayNhapKho;
}
