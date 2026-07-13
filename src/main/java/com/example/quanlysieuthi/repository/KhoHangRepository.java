package com.example.quanlysieuthi.repository;

import com.example.quanlysieuthi.model.HangDienMay;
import com.example.quanlysieuthi.model.HangHoa;
import com.example.quanlysieuthi.model.HangSanhSu;
import com.example.quanlysieuthi.model.HangThucPham;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class KhoHangRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private static final String BASE_SELECT = "SELECT\n" +
            "    LOAI_HANG,\n" +
            "    MA_HANG,\n" +
            "    TEN_HANG,\n" +
            "    SO_LUONG_TON,\n" +
            "    DON_GIA,\n" +
            "    NGAY_SAN_XUAT,\n" +
            "    NGAY_HET_HAN,\n" +
            "    NHA_CUNG_CAP,\n" +
            "    THOI_GIAN_BAO_HANH,\n" +
            "    CONG_SUAT,\n" +
            "    NHA_SAN_XUAT,\n" +
            "    NGAY_NHAP_KHO\n" +
            "FROM KHO_HANG";

    private static final String INSERT_SQL = "INSERT INTO KHO_HANG (\n" +
            "    LOAI_HANG,\n" +
            "    MA_HANG,\n" +
            "    TEN_HANG,\n" +
            "    SO_LUONG_TON,\n" +
            "    DON_GIA,\n" +
            "    NGAY_SAN_XUAT,\n" +
            "    NGAY_HET_HAN,\n" +
            "    NHA_CUNG_CAP,\n" +
            "    THOI_GIAN_BAO_HANH,\n" +
            "    CONG_SUAT,\n" +
            "    NHA_SAN_XUAT,\n" +
            "    NGAY_NHAP_KHO\n" +
            ") VALUES (\n" +
            "    :loaiHang,\n" +
            "    :maHang,\n" +
            "    :tenHang,\n" +
            "    :soLuongTon,\n" +
            "    :donGia,\n" +
            "    :ngaySanXuat,\n" +
            "    :ngayHetHan,\n" +
            "    :nhaCungCap,\n" +
            "    :thoiGianBaoHanh,\n" +
            "    :congSuat,\n" +
            "    :nhaSanXuat,\n" +
            "    :ngayNhapKho\n" +
            ")";

    private static final String UPDATE_SQL = "UPDATE KHO_HANG SET\n" +
            "    LOAI_HANG = :loaiHang,\n" +
            "    TEN_HANG = :tenHang,\n" +
            "    SO_LUONG_TON = :soLuongTon,\n" +
            "    DON_GIA = :donGia,\n" +
            "    NGAY_SAN_XUAT = :ngaySanXuat,\n" +
            "    NGAY_HET_HAN = :ngayHetHan,\n" +
            "    NHA_CUNG_CAP = :nhaCungCap,\n" +
            "    THOI_GIAN_BAO_HANH = :thoiGianBaoHanh,\n" +
            "    CONG_SUAT = :congSuat,\n" +
            "    NHA_SAN_XUAT = :nhaSanXuat,\n" +
            "    NGAY_NHAP_KHO = :ngayNhapKho\n" +
            "WHERE UPPER(TRIM(MA_HANG)) = :maHang";

    public boolean existsByMaHang(String maHang) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM KHO_HANG WHERE UPPER(TRIM(MA_HANG)) = :maHang",
                new MapSqlParameterSource("maHang", normalize(maHang)),
                Integer.class
        );
        return count != null && count > 0;
    }

    public void save(HangHoa hangHoa) {
        jdbcTemplate.update(INSERT_SQL, toParams(hangHoa));
    }

    public void update(HangHoa hangHoa) {
        jdbcTemplate.update(UPDATE_SQL, toParams(hangHoa));
    }

    public boolean deleteByMaHang(String maHang) {
        int affected = jdbcTemplate.update(
                "DELETE FROM KHO_HANG WHERE UPPER(TRIM(MA_HANG)) = :maHang",
                new MapSqlParameterSource("maHang", normalize(maHang))
        );
        return affected > 0;
    }

    public List<HangHoa> findAll() {
        return jdbcTemplate.query(BASE_SELECT + " ORDER BY ID", this::mapRow);
    }

    public Optional<HangHoa> findByMaHang(String maHang) {
        List<HangHoa> result = jdbcTemplate.query(
                BASE_SELECT + " WHERE UPPER(TRIM(MA_HANG)) = :maHang",
                new MapSqlParameterSource("maHang", normalize(maHang)),
                this::mapRow
        );
        return result.stream().findFirst();
    }

    public List<HangHoa> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String normalized = "%" + keyword.trim().toUpperCase(Locale.ROOT) + "%";
        return jdbcTemplate.query(
                BASE_SELECT + " WHERE UPPER(MA_HANG) LIKE :keyword" +
                        " OR UPPER(TEN_HANG) LIKE :keyword" +
                        " ORDER BY ID",
                new MapSqlParameterSource("keyword", normalized),
                this::mapRow
        );
    }

    public List<HangHoa> findByNgayNhapKho(LocalDate ngayNhapKho) {
        if (ngayNhapKho == null) {
            return findAll();
        }
        return jdbcTemplate.query(
                BASE_SELECT + " WHERE NGAY_NHAP_KHO = :ngayNhapKho ORDER BY ID",
                new MapSqlParameterSource("ngayNhapKho", Date.valueOf(ngayNhapKho)),
                this::mapRow
        );
    }

    public int count() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM KHO_HANG", new MapSqlParameterSource(), Integer.class);
        return count == null ? 0 : count;
    }

    private MapSqlParameterSource toParams(HangHoa hangHoa) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("loaiHang", hangHoa.getLoaiHang(), Types.VARCHAR)
                .addValue("maHang", hangHoa.getMaHang(), Types.VARCHAR)
                .addValue("tenHang", hangHoa.getTenHang(), Types.VARCHAR)
                .addValue("soLuongTon", hangHoa.getSoLuongTon(), Types.INTEGER)
                .addValue("donGia", hangHoa.getDonGia(), Types.DOUBLE)
                .addValue("ngaySanXuat", null, Types.DATE)
                .addValue("ngayHetHan", null, Types.DATE)
                .addValue("nhaCungCap", null, Types.VARCHAR)
                .addValue("thoiGianBaoHanh", null, Types.INTEGER)
                .addValue("congSuat", null, Types.DOUBLE)
                .addValue("nhaSanXuat", null, Types.VARCHAR)
                .addValue("ngayNhapKho", null, Types.DATE);

        if (hangHoa instanceof HangThucPham) {
            HangThucPham tp = (HangThucPham) hangHoa;
            params.addValue("ngaySanXuat", toSqlDate(tp.getNgaySanXuat()), Types.DATE)
                    .addValue("ngayHetHan", toSqlDate(tp.getNgayHetHan()), Types.DATE)
                    .addValue("nhaCungCap", tp.getNhaCungCap(), Types.VARCHAR);
        } else if (hangHoa instanceof HangDienMay) {
            HangDienMay dm = (HangDienMay) hangHoa;
            params.addValue("thoiGianBaoHanh", dm.getThoiGianBaoHanh(), Types.INTEGER)
                    .addValue("congSuat", dm.getCongSuat(), Types.DOUBLE);
        } else if (hangHoa instanceof HangSanhSu) {
            HangSanhSu ss = (HangSanhSu) hangHoa;
            params.addValue("nhaSanXuat", ss.getNhaSanXuat(), Types.VARCHAR)
                    .addValue("ngayNhapKho", toSqlDate(ss.getNgayNhapKho()), Types.DATE);
        }

        return params;
    }

    private HangHoa mapRow(ResultSet rs, int rowNum) throws SQLException {
        String loaiHang = rs.getString("LOAI_HANG");
        String maHang = rs.getString("MA_HANG");
        String tenHang = rs.getString("TEN_HANG");
        int soLuongTon = rs.getInt("SO_LUONG_TON");
        double donGia = rs.getDouble("DON_GIA");

        if ("THUC_PHAM".equalsIgnoreCase(loaiHang)) {
            return new HangThucPham(
                    maHang,
                    tenHang,
                    soLuongTon,
                    donGia,
                    toLocalDate(rs.getDate("NGAY_SAN_XUAT")),
                    toLocalDate(rs.getDate("NGAY_HET_HAN")),
                    rs.getString("NHA_CUNG_CAP")
            );
        }

        if ("DIEN_MAY".equalsIgnoreCase(loaiHang)) {
            Number thoiGianBaoHanh = (Number) rs.getObject("THOI_GIAN_BAO_HANH");
            Number congSuat = (Number) rs.getObject("CONG_SUAT");
            return new HangDienMay(
                    maHang,
                    tenHang,
                    soLuongTon,
                    donGia,
                    thoiGianBaoHanh == null ? 0 : thoiGianBaoHanh.intValue(),
                    congSuat == null ? 0.0 : congSuat.doubleValue()
            );
        }

        if ("SANH_SU".equalsIgnoreCase(loaiHang)) {
            return new HangSanhSu(
                    maHang,
                    tenHang,
                    soLuongTon,
                    donGia,
                    rs.getString("NHA_SAN_XUAT"),
                    toLocalDate(rs.getDate("NGAY_NHAP_KHO"))
            );
        }

        throw new SQLException("Loai hang khong hop le: " + loaiHang);
    }

    private LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    private String normalize(String maHang) {
        return maHang == null ? "" : maHang.trim().toUpperCase(Locale.ROOT);
    }
}
