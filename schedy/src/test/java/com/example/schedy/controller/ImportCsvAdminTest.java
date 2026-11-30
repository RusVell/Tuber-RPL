package com.example.schedy.controller;

import static org.mockito.Mockito.verify;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cglib.core.Local;
import org.springframework.mock.web.MockMultipartFile;

import com.example.schedy.service.AkademicDataService;
import com.example.schedy.service.AkademicDataService.AkunForm;
import com.example.schedy.service.AkademicDataService.KuliahForm;
import com.example.schedy.service.AkademicDataService.MatkulForm;
import com.example.schedy.service.AkademicDataService.PengawasForm;
import com.example.schedy.service.AkademicDataService.UjianForm;
import com.example.schedy.service.DataCSVService;
//tes aplikasi membaca isi file csv dengan benar dan meneruskan ke service
@ExtendWith(MockitoExtension.class)
public class ImportCsvAdminTest {
    
    @Mock 
    private AkademicDataService akademicDataService;

    @InjectMocks  private  DataCSVService  csvService;
    // Membuat file CSV tiruan dari teks.Simulasi HTTP data form
    private MockMultipartFile buatCsv(String isi) {
        return new MockMultipartFile(
                "file", //name file pada tag html
                "data.csv", // nama file yang akan terbaca jika kode asli memanggil file.getoriginalfilename
                "text/csv", // identitas jenis file
                isi.getBytes(StandardCharsets.UTF_8) // mengubah csv menjadi susunan bytes dengan pengodean UTF-8
        );
    }
    
    //pengetesan tambah akun dosen dan mahasiswa
    @Test 
    void menambahAkunDosenDanMahasiswaLewatCSV(){
        String isikolom="nama,NPM/NIDN,role\n"
                        +"Budi,623401,DOSEN\n"
                        +"Andi,6182401099,MAHASISWA\n";

            csvService.importAkun(buatCsv(isikolom));

            //karena method di service void maka menggunakan verify untuk  memastikan apakah objek tiruan nya benar Budi andi sesuai isikolom
            verify(akademicDataService).tambahAkun(new AkunForm("Budi", "623401", "DOSEN"));
             verify(akademicDataService).tambahAkun(new AkunForm("Andi", "6182401099", "MAHASISWA"));
    }

    @Test
    void menambahmatakuliah(){
        String isikolom="kode_matkul,nama_matkul,sks,nama_kelas,nip_dosen\n"
                        +"AIF23301,Rekayasa Perangkat Lunak,4,B,618221\n"
                        +"AIF23302,Basis Data,3,A,618221\n";
        csvService.importmatkul(buatCsv(isikolom),1);   // import csv di semester id 1

        verify(akademicDataService).tambahMatkul(new MatkulForm("AIF23301", "Rekayasa Perangkat Lunak", 4, "B", "618221"), 1);
          verify(akademicDataService).tambahMatkul(new MatkulForm("AIF23302", "Basis Data", 3, "A", "618221"), 1);

    }

    @Test 
    void menambahjadwalkuliah(){
        String isikolom="kode_matkul,nama_kelas,hari,jam_mulai,jam_selesai,ruangan\n"
                        +"AIF23302,A,SENIN,8:00,10:00,R101\n"
                        +"AIF23302,A,RABU,13:00,14:00,Lab Kom\n";
        csvService.importJadwalKuliah(buatCsv(isikolom), 1);

        verify(akademicDataService).tambahKuliah(new KuliahForm("AIF23302", "A", "SENIN", LocalTime.parse("08:00"), LocalTime.parse("10:00"), "R101"), 1);
         verify(akademicDataService).tambahKuliah(new KuliahForm("AIF23302", "A", "RABU", LocalTime.parse("13:00"), LocalTime.parse("14:00"), "Lab Kom"), 1);
    }

    @Test
    void menambahjadwalujian(){
        String isikolom="kode_matkul,nama_kelas,jenis_ujian,tanggal,jam_mulai,jam_selesai,ruangan\n"
                        +"AIF23302,A,UTS,2026-10-19,08:00,10:00,R101\n"
                        +"AIF23302,A,UAS,2026-12-14,08:00,10:00,R101\n";
        csvService.importjadwalujian(buatCsv(isikolom), 1);

        verify(akademicDataService).tambahJadwalUjian(new UjianForm("AIF23302", "A", "UTS", LocalDate.parse("2026-10-19"),LocalTime.parse("08:00"), LocalTime.parse("10:00"), "R101"), 1);
        verify(akademicDataService).tambahJadwalUjian(new UjianForm("AIF23302","A","UAS",LocalDate.parse("2026-12-14"),LocalTime.parse("08:00"),LocalTime.parse("10:00"),"R101"), 1);
    }

    @Test 
    void menambahjadwalgurungawas(){
        String isikolom="nip_dosen,tanggal,jam_mulai,jam_selesai\n"
                        +"618223,2026-12-26,8:00,9:00\n"
                        +"618224,2026-12-25,8:00,9:00";
        csvService.importjadwalujianguru(buatCsv(isikolom), 1);

        verify(akademicDataService).tambahJadwalmengawas(new PengawasForm("618223",LocalDate.parse("2026-12-26"),LocalTime.parse("08:00"),LocalTime.parse("09:00")));
        verify(akademicDataService).tambahJadwalmengawas(new PengawasForm("618224",LocalDate.parse("2026-12-25"),LocalTime.parse("08:00"),LocalTime.parse("09:00")));
    }
}
