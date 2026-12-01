package com.example.schedy.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.schedy.entity.Kelas;
import com.example.schedy.entity.Users;
import com.example.schedy.repository.KelasRepository;
import com.example.schedy.repository.KelompokMahasiswaRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class DosenControllerTest {
    @Mock private KelasRepository kelasRepository;
    @Mock private KelompokMahasiswaRepository kelompokMahasiswaRepository;
    @InjectMocks private DosenController controller;

    private MockHttpSession session;
    private RedirectAttributesModelMap redirect;

    @BeforeEach
    void setUp() {
        Users dosen = new Users();
        dosen.setRole("DOSEN");
        session = new MockHttpSession();
        session.setAttribute("loggedUser", dosen);
        redirect = new RedirectAttributesModelMap();
    }

    @ParameterizedTest
    @CsvSource(value = {"1,2", "2,1", "4,3", "2,7", "7,7", "NULL,3", "2,NULL"}, nullValues = "NULL")
    void menolakBatasAnggotaTidakValidTanpaMenyimpan(Integer min, Integer max) {
        String hasil = controller.buatKelompok(1, "Tim A", min, max, session, redirect);

        assertEquals("redirect:/dosen/dashboard", hasil);
        assertTrue(redirect.getFlashAttributes().containsKey("error"));
        assertFalse(redirect.getFlashAttributes().containsKey("berhasil"));
        verifyNoInteractions(kelasRepository, kelompokMahasiswaRepository);
    }

    @ParameterizedTest
    @CsvSource({"2,2", "2,6", "3,5", "6,6"})
    void menyimpanBatasAnggotaValidTermasukBatasYangSama(Integer min, Integer max) {
        Kelas kelas = new Kelas();
        kelas.setIdKelas(1);
        when(kelasRepository.findById(1)).thenReturn(Optional.of(kelas));

        String hasil = controller.buatKelompok(1, "Tim A", min, max, session, redirect);

        assertEquals("redirect:/dosen/dashboard", hasil);
        verify(kelompokMahasiswaRepository).save(argThat(kelompok ->
                kelompok.getKelas() == kelas
                        && "Tim A".equals(kelompok.getNamaKelompok())
                        && min.equals(kelompok.getMinKelompok())
                        && max.equals(kelompok.getMaxKelompok())));
        assertEquals("Kelompok berhasil ditambahkan", redirect.getFlashAttributes().get("berhasil"));
        assertFalse(redirect.getFlashAttributes().containsKey("error"));
    }
}
