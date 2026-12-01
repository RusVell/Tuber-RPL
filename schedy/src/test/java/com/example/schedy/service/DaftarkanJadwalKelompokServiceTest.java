package com.example.schedy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.example.schedy.controller.DosenController;
import com.example.schedy.entity.Kelas;
import com.example.schedy.entity.KelompokMahasiswa;
import com.example.schedy.entity.SlotPresentasi;
import com.example.schedy.entity.Users;
import com.example.schedy.repository.JadwalPresentasiMahasiswaRepository;
import com.example.schedy.repository.KelompokMahasiswaRepository;
import com.example.schedy.repository.SlotPresentasiRepository;

@ExtendWith(MockitoExtension.class)
public class DaftarkanJadwalKelompokServiceTest {
    @Mock KelompokMahasiswaRepository kelompokMahasiswaRepository;
    @Mock SlotPresentasiRepository slotPResePresentasiRepository;
    @Mock JadwalPresentasiMahasiswaRepository jadwalPresentasiMahasiswaRepository;

    @InjectMocks 
    private DosenController dosenController;

    private MockHttpSession session;

    private RedirectAttributesModelMap redirect;


    @BeforeEach 
    void setUp(){
        session = new MockHttpSession();
        Users dosen = new Users();
        dosen.setRole("DOSEN");
        session.setAttribute("loggedUser", dosen);
        redirect = new RedirectAttributesModelMap();
    }


    //Jika tidak ada kelompok yang didaftarkan lebih dari 1 slot presentasi
    @Test 
    void daftarkanSlotSukses(){
        Kelas kelas = new Kelas();
        kelas.setIdKelas(1);

        KelompokMahasiswa kelompok1 = new KelompokMahasiswa();
        kelompok1.setIdKelompok(1);
        KelompokMahasiswa kelompok2 = new KelompokMahasiswa();
        kelompok2.setIdKelompok(2);

        SlotPresentasi slotPresentasi1 = new SlotPresentasi();
        slotPresentasi1.setKelas(kelas);
        SlotPresentasi slotPresentasi2 = new SlotPresentasi();
        slotPresentasi2.setKelas(kelas);

        when(kelompokMahasiswaRepository.findById(1)).thenReturn(Optional.of(kelompok1));
        when(kelompokMahasiswaRepository.findById(2)).thenReturn(Optional.of(kelompok2));
        when(slotPResePresentasiRepository.findById(1)).thenReturn(Optional.of(slotPresentasi1));
        when(slotPResePresentasiRepository.findById(2)).thenReturn(Optional.of(slotPresentasi2));

        List<Integer> listIdKelompok = List.of(1, 2);
        List<Integer> listIdSlot = List.of(1, 2);

        String hasil = dosenController.daftarkanKelompok(listIdKelompok, listIdSlot, session, redirect);

        verify(jadwalPresentasiMahasiswaRepository, times(2)).save(any());
        assertEquals("redirect:/dosen/penetapanJadwal", hasil);
        assertEquals("1", redirect.getAttribute("filterIdKelas"));
    }
}