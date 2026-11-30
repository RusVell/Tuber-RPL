const kolomCsv = {
    mahasiswa: 'nama,NPM/NIDN,role',
    'mata-kuliah': 'kode_matkul,nama_matkul,sks,nama_kelas,nip_dosen',
    'jadwal-kuliah': 'kode_matkul,nama_kelas,hari,jam_mulai,jam_selesai,ruangan',
    'jadwal-ujian': 'kode_matkul,nama_kelas,jenis_ujian,tanggal,jam_mulai,jam_selesai,ruangan',
    'jadwal-mengawas': 'nip_dosen,tanggal,jam_mulai,jam_selesai'
};

const form = document.getElementById('csv-upload-form');
const inputFile = document.getElementById('csv-file');
const tombolJenis = document.querySelectorAll('.import-tabs .tab');
const tombolSubmit = document.getElementById('submit-upload');
const tombolHapus = document.getElementById('remove-file');
const areaUpload = document.getElementById('upload-zone');
const pesan = document.getElementById('upload-status');
const semester = document.getElementById('semester-aktif');
const linkTemplate = document.getElementById('download-template');
const semesterNonaktif = semester.disabled;
let jenis = 'mahasiswa';
let sedangUpload = false;

function tampilkanPesan(teks, error) {
    pesan.textContent = teks;
    pesan.classList.toggle('error', error);
}

function perluSemester() {
    return jenis !== 'mahasiswa' && jenis !== 'jadwal-mengawas';
}

function perbaruiTombol() {
    tombolSubmit.disabled = sedangUpload || inputFile.files.length === 0
        || (perluSemester() && form.elements.idSemester.value === '');
}

// File tetap disimpan pada input HTML sehingga ikut terkirim lewat FormData.
function tampilkanFile() {
    const file = inputFile.files[0];
    document.querySelector('.upload-empty').hidden = false;
    document.querySelector('.upload-selected').hidden = true;
    areaUpload.classList.remove('has-file');

    if (file) {
        document.querySelector('.upload-empty').hidden = true;
        document.querySelector('.upload-selected').hidden = false;
        document.getElementById('file-name').textContent = file.name;
        document.getElementById('file-size').textContent = (file.size / 1024).toFixed(1) + ' KB';
        areaUpload.classList.add('has-file');
    }
    perbaruiTombol();
}

function pilihJenis(tombol) {
    jenis = tombol.dataset.type;
    form.elements.type.value = jenis;
    for (const item of tombolJenis) {
        item.classList.toggle('active', item === tombol);
        item.setAttribute('aria-pressed', item === tombol);
    }

    inputFile.value = '';
    tampilkanFile();
    tampilkanPesan('', false);
    document.getElementById('upload-title').textContent = 'Unggah CSV ' + tombol.textContent.trim();
    document.getElementById('upload-help').textContent = 'Kolom CSV: ' + kolomCsv[jenis];
    linkTemplate.href = linkTemplate.dataset.folder + jenis + '.csv';
    linkTemplate.download = 'template-' + jenis + '.csv';

    // Pertahankan pilihan jenis CSV ketika semester diganti.
    const returnTo = document.querySelector('input[name="returnTo"]');
    returnTo.value = returnTo.value.split('?')[0] + '?type=' + jenis;
}

function aturUpload(aktif) {
    sedangUpload = aktif;
    for (const tombol of tombolJenis) {
        tombol.disabled = aktif;
    }
    semester.disabled = aktif || semesterNonaktif;
    tombolHapus.disabled = aktif;
    form.setAttribute('aria-busy', aktif);
    perbaruiTombol();
}

for (const tombol of tombolJenis) {
    tombol.addEventListener('click', function () {
        pilihJenis(tombol);
    });
}

areaUpload.addEventListener('click', function () {
    if (!sedangUpload) {
        inputFile.click();
    }
});

areaUpload.addEventListener('keydown', function (event) {
    if (event.target === areaUpload && (event.key === 'Enter' || event.key === ' ')) {
        event.preventDefault();
        areaUpload.click();
    }
});

inputFile.addEventListener('change', function () {
    tampilkanPesan('', false);
    const file = inputFile.files[0];
    if (file && (!file.name.toLowerCase().endsWith('.csv')
            || file.size === 0 || file.size > 10 * 1024 * 1024)) {
        inputFile.value = '';
        tampilkanPesan('Pilih file CSV berisi data dengan ukuran maksimum 10 MB.', true);
    }
    tampilkanFile();
});

tombolHapus.addEventListener('click', function (event) {
    event.stopPropagation();
    inputFile.value = '';
    tampilkanFile();
    tampilkanPesan('', false);
});

// Backend mengembalikan JSON berisi success dan message.
form.addEventListener('submit', async function (event) {
    event.preventDefault();
    if (sedangUpload || inputFile.files.length === 0) {
        return;
    }
    if (perluSemester() && form.elements.idSemester.value === '') {
        tampilkanPesan('Pilih semester terlebih dahulu.', true);
        return;
    }

    const data = new FormData(form);
    aturUpload(true);
    tampilkanPesan('Sedang mengimpor CSV...', false);
    try {
        const response = await fetch(form.action, { method: 'POST', body: data });
        if (response.status === 413) {
            tampilkanPesan('Ukuran file CSV maksimum 10 MB.', true);
            return;
        }
        const hasil = await response.json();
        if (response.ok && hasil.success) {
            inputFile.value = '';
            tampilkanFile();
            tampilkanPesan(hasil.message, false);
        } else {
            tampilkanPesan(hasil.message || 'Impor CSV gagal. Periksa isi file.', true);
        }
    } catch (error) {
        tampilkanPesan('Hasil impor belum dapat dipastikan. Periksa Data Akademik sebelum mencoba lagi.', true);
    } finally {
        aturUpload(false);
    }
});

const jenisDariUrl = new URLSearchParams(window.location.search).get('type');
let pilihanAwal = tombolJenis[0];
for (const tombol of tombolJenis) {
    if (tombol.dataset.type === jenisDariUrl) {
        pilihanAwal = tombol;
    }
}
pilihJenis(pilihanAwal);
