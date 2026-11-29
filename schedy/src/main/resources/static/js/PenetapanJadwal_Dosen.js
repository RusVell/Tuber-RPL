const waktuMulai = document.getElementById("waktuMulai");
const durasi = document.getElementById("durasi");
const waktuSelesai = document.getElementById("waktuSelesai");

function hitungWaktuSelesai() {
    if (waktuMulai.value == null || durasi == null) {
        waktuSelesai.value = '';
        return;
    }

    const [jam, menit] = waktuMulai.value.split(':').map(Number);
    const totalWaktu = ((jam * 60 + menit + Number(durasi.value)) % (24 * 60));
    waktuSelesai.value = String(Math.floor(totalWaktu / 60)).padStart(2, '0') + ':' + String(totalWaktu % 60).padStart(2, '0');
}

waktuMulai.addEventListener('input', hitungWaktuSelesai);
durasi.addEventListener('input', hitungWaktuSelesai);