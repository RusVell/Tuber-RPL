package com.example.schedy.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.example.schedy.controller.DosenController;
import com.example.schedy.entity.Kelas;
import com.example.schedy.entity.KelompokMahasiswa;
import com.example.schedy.entity.Users;
import com.example.schedy.repository.AnggotaKelompokRepository;
import com.example.schedy.repository.KelasRepository;
import com.example.schedy.repository.KelompokMahasiswaRepository;


@ExtendWith(MockitoExtension.class)
public class BuatKelompokServiceTest {
    @Mock private KelasRepository kelasRepo;
    @Mock private KelompokMahasiswaRepository kelomopokMahasiswaRepo;

    @InjectMocks 
    private DosenController dosenController;

    private MockHttpSession session;
    private ExtendedModelMap model;
    private RedirectAttributesModelMap redirect;

    @BeforeEach 
    void setUp(){
        session = new MockHttpSession();
        redirect = new RedirectAttributesModelMap();
        model = new ExtendedModelMap();
        Users dosen = new Users();
        dosen.setRole("DOSEN");
        session.setAttribute("loggedUser", dosen);
    }

    @Test
    void tambahKelompokSukses(){
        Kelas kelas = new Kelas();
        kelas.setIdKelas(1);

        when(kelasRepo.findById(1)).thenReturn(Optional.of(kelas));
        
        String hasil = dosenController.buatKelompok(1, "Kelompok 3 - CDE", 2, 5, session, redirect);

        verify(kelomopokMahasiswaRepo).save(any(KelompokMahasiswa.class));
        
        assertEquals("redirect:/dosen/dashboard", hasil);
    }    
}
