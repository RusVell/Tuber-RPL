package com.example.schedy.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import com.example.schedy.entity.Mahasiswa;
import com.example.schedy.entity.Users;
import com.example.schedy.repository.MahasiswaRepository;
import com.example.schedy.repository.UsersRepository;
import com.example.schedy.service.DataCSVService;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
public class ImportCsvDatabaseTest {
    @Autowired
    private DataCSVService csvService;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private MahasiswaRepository mahasiswaRepository;

    @Autowired
    private EntityManager entityManager; // Operasi CRUD pada DB

    @Test
    void importcsvmenyimpanmahasiswa() {
        String npm = "77777777";
        assertFalse(usersRepository.existsByUsername(npm));
        assertFalse(mahasiswaRepository.existsById(npm));

        // 2. Buat file CSV tiruan.
        String isiCsv = "nama,NPM/NIDN,role\n"
                + "Andi Test," + npm + ",MAHASISWA\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "mahasiswa.csv",
                "text/csv",
                isiCsv.getBytes(StandardCharsets.UTF_8));
        // 4. Kirim perubahan ke database, lalu kosongkan cache entity.
        csvService.importAkun(file);
        entityManager.flush(); // mengirim ke database yang masi ditunda  tapi bs rollback
        entityManager.clear(); //melepas semua entity dari persistence context jpa

        // 5. Ambil kembali akun dari database.
        Users user = usersRepository.findByUsername(npm);

        assertNotNull(user);
        assertEquals("Andi Test", user.getNama());
        assertEquals(npm, user.getUsername());
        assertEquals("MAHASISWA", user.getRole());

        // 6. Periksa data mahasiswa dan hubungannya dengan akun.
        Mahasiswa mahasiswa = mahasiswaRepository
                .findById(npm)
                .orElseThrow();

        assertNotNull(mahasiswa.getUser());
        assertEquals(user.getIdUser(), mahasiswa.getUser().getIdUser());
    }
}
