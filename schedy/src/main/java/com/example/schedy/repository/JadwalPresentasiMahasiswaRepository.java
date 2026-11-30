package com.example.schedy.repository;

import com.example.schedy.entity.JadwalPresentasiMahasiswa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JadwalPresentasiMahasiswaRepository extends JpaRepository<JadwalPresentasiMahasiswa, Integer> {

    List<JadwalPresentasiMahasiswa> findByKelompok_IdKelompokIn(List<Integer> idKelompok);

    Optional<JadwalPresentasiMahasiswa> findByKelompok_IdKelompok(Integer idKelompok);

    Optional<JadwalPresentasiMahasiswa> findBySlot_IdSlot(Integer idSlot);
    
    List<JadwalPresentasiMahasiswa> findBySlot_IdSlotIn(List<Integer> idSlot);
}

