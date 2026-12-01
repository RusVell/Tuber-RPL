package com.example.schedy.controller;

import jakarta.servlet.http.HttpSession;
import com.example.schedy.entity.Users;
import com.example.schedy.repository.SemesterRepository;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SemesterController {
    private final SemesterRepository semesterRepository;

    public SemesterController(SemesterRepository semesterRepository) {
        this.semesterRepository = semesterRepository;
    }

    // Ganti semester dari dropdown di topbar.
    @PostMapping("/semester/pilih")
    public String pilihSemester(@RequestParam(value = "idSemester", required = false) Integer idSemester,
                                HttpSession session) {
        // 1. Periksa apakah pengguna sudah login.
        Object penggunaSession = session.getAttribute("loggedUser");
        if (!(penggunaSession instanceof Users)) {
            return "redirect:/login";
        }
        Users user = (Users) penggunaSession;

        // 2. Tentukan halaman utama sesuai role pengguna.
        String halamanUtama = "/login";
        if ("ADMIN".equals(user.getRole())) {
            halamanUtama = "/admin";
        } else if ("MAHASISWA".equals(user.getRole())) {
            halamanUtama = "/mahasiswa";
        } else if ("DOSEN".equals(user.getRole())) {
            halamanUtama = "/dosen/dashboard";
        }

        // 3. Jika semester tidak valid, kembali ke halaman utama.
        if (idSemester == null || !semesterRepository.existsById(idSemester)) {
            return "redirect:" + halamanUtama;
        }
        session.setAttribute("idSemester", idSemester);

        // 4. Setelah mengganti semester, buka halaman utama.
        return "redirect:" + halamanUtama;
    }
}

