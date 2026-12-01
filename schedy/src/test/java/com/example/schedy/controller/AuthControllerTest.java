package com.example.schedy.controller;

import com.example.schedy.entity.Users;
import com.example.schedy.repository.UsersRepository;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private HttpSession session;

    @InjectMocks
    private AuthController authController;

    @Test
    void loginMahasiswaBerhasil_harusRedirectKeDashboardMahasiswa() {
        // 1. Siapkan data palsu (mock) user mahasiswa
        Users mhs = new Users();
        mhs.setUsername("6182301029");
        mhs.setNama("Cavell Gunawan");
        mhs.setRole("MAHASISWA");
        mhs.setPasswordHash(new BCryptPasswordEncoder().encode("123"));

        when(usersRepository.findByUsername("6182301029")).thenReturn(mhs);

        Model model = new ConcurrentModel();

        // 2. Jalankan method yang mau dites
        String hasil = authController.processLogin("6182301029", "123", model, session);

        // 3. Cek hasilnya sesuai harapan atau tidak
        assertEquals("redirect:/mahasiswa", hasil);
        verify(session).setAttribute("loggedUser", mhs);
    }

    @Test
    void loginPasswordSalah_harusKembaliKeLoginDanMunculError() {
        Users mhs = new Users();
        mhs.setUsername("6182301029");
        mhs.setRole("MAHASISWA");
        mhs.setPasswordHash(new BCryptPasswordEncoder().encode("123"));

        when(usersRepository.findByUsername("6182301029")).thenReturn(mhs);

        Model model = new ConcurrentModel();

        String hasil = authController.processLogin("6182301029", "salah", model, session);

        assertEquals("login", hasil);
        assertTrue(model.containsAttribute("error"));
        verify(session, never()).setAttribute("loggedUser", mhs);
    }

    @Test
    void logout_harusHapusSessionDanRedirectKeLogin() {
        String hasil = authController.logout(session);

        assertEquals("redirect:/login", hasil);
        verify(session).invalidate();
    }
}

