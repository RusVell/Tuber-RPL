package com.example.schedy.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;

import com.example.schedy.controller.DosenController;
import com.example.schedy.entity.Dosen;
import com.example.schedy.entity.JadwalMengawasUjianGuru;
import com.example.schedy.entity.Kelas;
import com.example.schedy.entity.SlotPresentasi;
import com.example.schedy.entity.Users;
import com.example.schedy.repository.DosenRepository;
import com.example.schedy.repository.JadwalMengawasUjianGuruRepository;
import com.example.schedy.repository.KelasRepository;
import com.example.schedy.repository.SlotPresentasiRepository;

@ExtendWith(MockitoExtension.class)
public class BuatSlotPresentasiServiceTest {
    @Mock
    private KelasRepository kelasRepo;
    @Mock
    private SlotPresentasiRepository slotPresentasiRepository;
    @Mock 
    private DosenRepository dosenRepo;
    @Mock
    private JadwalMengawasUjianGuruRepository jadwalMengawasUjianGuruRepository;

    @InjectMocks
    private DosenController dosenController;

    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        Users dosen = new Users();
        dosen.setRole("DOSEN");
        session.setAttribute("loggedUser", dosen);
    }

    @Test 
    void tambahSlotPresentasiSukses(){
        Kelas kelas = new Kelas();
        kelas.setIdKelas(1);
        
        when(kelasRepo.findById(1)).thenReturn(Optional.of(kelas));

        Users user = new Users();
        user.setIdUser(8);
        user.setRole("DOSEN");
        session.setAttribute("loggedUser", user);

        Dosen dosen = new Dosen();
        dosen.setUser(user);

        when(dosenRepo.findByUser_IdUser(8)).thenReturn(dosen);

        String hasil = dosenController.buatSlot(1, "Lab Informatika ", LocalDate.of(2026, 11, 30), LocalTime.of(11, 0), LocalTime.of(12, 0), 60, session);

        verify(slotPresentasiRepository).save(any(SlotPresentasi.class));
        verify(jadwalMengawasUjianGuruRepository).save(any(JadwalMengawasUjianGuru.class));

        assertEquals("redirect:/dosen/penetapanJadwal", hasil);
    }
}