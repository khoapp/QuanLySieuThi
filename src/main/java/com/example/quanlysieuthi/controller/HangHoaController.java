package com.example.quanlysieuthi.controller;

import com.example.quanlysieuthi.dto.HangHoaRequest;
import com.example.quanlysieuthi.dto.HangHoaResponse;
import com.example.quanlysieuthi.service.KhoHangService;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/hanghoa")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HangHoaController {

    private final KhoHangService khoHangService;

    @PostMapping
    public ResponseEntity<HangHoaResponse> themHangHoa(@RequestBody @Valid HangHoaRequest request) {
        HangHoaResponse response = khoHangService.themHangHoa(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<HangHoaResponse>> layDanhSach() {
        return ResponseEntity.ok(khoHangService.layDanhSach());
    }

    @GetMapping("/{maHang}")
    public ResponseEntity<HangHoaResponse> layChiTiet(@PathVariable String maHang) {
        return ResponseEntity.ok(khoHangService.layChiTiet(maHang));
    }

    @GetMapping("/search")
    public ResponseEntity<List<HangHoaResponse>> timKiem(@RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false)
                                                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                                                         LocalDate ngayNhapKho) {
        return ResponseEntity.ok(khoHangService.timKiem(keyword, ngayNhapKho));
    }

    @PutMapping("/{maHang}")
    public ResponseEntity<HangHoaResponse> capNhatHangHoa(@PathVariable String maHang,
                                                          @RequestBody @Valid HangHoaRequest request) {
        return ResponseEntity.ok(khoHangService.capNhatHangHoa(maHang, request));
    }

    @DeleteMapping("/{maHang}")
    public ResponseEntity<Void> xoaHangHoa(@PathVariable String maHang) {
        khoHangService.xoaHangHoa(maHang);
        return ResponseEntity.noContent().build();
    }
}
