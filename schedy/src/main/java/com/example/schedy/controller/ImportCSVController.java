package com.example.schedy.controller;

import java.time.DateTimeException;
import java.util.Locale;
import java.util.Set;

import com.example.schedy.entity.Users;
import com.example.schedy.repository.SemesterRepository;
import com.example.schedy.service.DataCSVService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ImportCSVController {
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final Set<String> TYPES = Set.of(
            "mahasiswa", "mata-kuliah", "jadwal-kuliah", "jadwal-ujian", "jadwal-mengawas");

    private final DataCSVService csvService;
    private final SemesterRepository semesters;

    public ImportCSVController(DataCSVService csvService, SemesterRepository semesters) {
        this.csvService = csvService;
        this.semesters = semesters;
    }

    public record ImportResult(boolean success, String message) {
    }

    @PostMapping("/admin/import-csv")
    public ResponseEntity<ImportResult> importCsv(HttpSession session,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) Integer idSemester) {
        // Pastikan pengguna sudah login sebagai admin.
        if (!(session.getAttribute("loggedUser") instanceof Users user)) {
            return failure(HttpStatus.UNAUTHORIZED, "Sesi berakhir. Silakan login kembali.");
        }
        if (!"ADMIN".equals(user.getRole())) {
            return failure(HttpStatus.FORBIDDEN, "Hanya admin yang dapat mengimpor CSV.");
        }
        // Periksa jenis data dan file yang diunggah.
        if (type == null || !TYPES.contains(type)) {
            return failure(HttpStatus.BAD_REQUEST, "Jenis data CSV tidak valid.");
        }
        if (file == null || file.isEmpty()) {
            return failure(HttpStatus.BAD_REQUEST, "Pilih file CSV berisi data.");
        }

        String namaFile = file.getOriginalFilename();
        if (namaFile == null || !namaFile.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            return failure(HttpStatus.BAD_REQUEST, "File harus berformat CSV.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            return fileTooLarge();
        }
        // Mata kuliah, jadwal kuliah, dan jadwal ujian membutuhkan semester.
        boolean perluSemester = !"mahasiswa".equals(type) && !"jadwal-mengawas".equals(type);
        if (perluSemester && (idSemester == null || !semesters.existsById(idSemester))) {
            return failure(HttpStatus.BAD_REQUEST, "Pilih semester yang valid terlebih dahulu.");
        }

        try {
            // Panggil service sesuai jenis data CSV.
            switch (type) {
                case "mahasiswa" -> csvService.importAkun(file);
                case "mata-kuliah" -> csvService.importmatkul(file, idSemester);
                case "jadwal-kuliah" -> csvService.importJadwalKuliah(file, idSemester);
                case "jadwal-ujian" -> csvService.importjadwalujian(file, idSemester);
                case "jadwal-mengawas" -> csvService.importjadwalujianguru(file, idSemester);
                default -> throw new IllegalArgumentException("Jenis data CSV tidak valid.");
            }
            return ResponseEntity.ok(new ImportResult(true, "Impor CSV berhasil."));
        } catch (DateTimeException e) {
            return failure(HttpStatus.BAD_REQUEST,
                    "Format tanggal atau jam tidak valid. Gunakan tanggal YYYY-MM-DD dan jam HH:mm.");
        } catch (IllegalArgumentException e) {
            return failure(HttpStatus.BAD_REQUEST, "Impor CSV gagal: " + e.getMessage());
        } catch (RuntimeException e) {
            return failure(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Impor CSV gagal. Periksa isi file dan data yang sudah tersimpan.");
        }
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ImportResult> fileTooLarge() {
        return failure(HttpStatus.PAYLOAD_TOO_LARGE, "Ukuran file CSV maksimum 10 MB.");
    }

    private ResponseEntity<ImportResult> failure(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ImportResult(false, message));
    }
}
