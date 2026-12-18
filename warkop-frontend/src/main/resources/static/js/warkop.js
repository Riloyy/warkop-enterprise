document.addEventListener('DOMContentLoaded', () => {
  // 1. Auto-show Bootstrap Toast from RedirectAttributes
  const toastEl = document.getElementById('warkopToast');
  if (toastEl && typeof bootstrap !== 'undefined') {
    const toast = new bootstrap.Toast(toastEl, { delay: 4200 });
    toast.show();
  }

  // 2. Delete confirmation modal (Pertemuan 12 & 14 pattern using show.bs.modal)
  const modalDelete = document.getElementById('modalDelete');
  if (modalDelete) {
    modalDelete.addEventListener('show.bs.modal', (event) => {
      const button = event.relatedTarget;
      if (!button) return;
      const itemId = button.getAttribute('data-item-id');
      const itemLabel = button.getAttribute('data-item-label');
      const idInput = modalDelete.querySelector('#deleteItemId');
      const labelInput = modalDelete.querySelector('#deleteItemLabel');
      if (idInput) idInput.value = itemId || '';
      if (labelInput) labelInput.value = itemLabel || '';
    });
  }

  // 3. Datalist helper + Live Order Slip ("Nota Bon Kasir") preview
  const formatRupiah = (amount) => 'Rp ' + Number(amount || 0).toLocaleString('id-ID');

  const findDatalistOption = (input) => {
    const listId = input.getAttribute('list');
    if (!listId) return null;
    const list = document.getElementById(listId);
    if (!list) return null;
    const val = input.value.trim();
    if (!val) return null;
    return Array.from(list.options).find((opt) => opt.value === val) || null;
  };

  const setSlipText = (id, text) => {
    const el = document.getElementById(id);
    if (el) el.textContent = text;
  };

  const syncOrderSlip = () => {
    // Pelanggan
    const pelangganInput = document.getElementById('pelangganInput');
    if (pelangganInput) {
      const opt = findDatalistOption(pelangganInput);
      const preview = document.getElementById('pelangganPreview');
      if (opt) {
        const nama = opt.getAttribute('data-nama') || opt.label || opt.value;
        if (preview) {
          preview.textContent = 'Terpilih: ' + opt.label;
          preview.classList.remove('text-danger');
        }
        setSlipText('slipPelanggan', nama);
      } else {
        if (preview) {
          preview.textContent = pelangganInput.value.trim() ? 'ID belum cocok dengan daftar pelanggan.' : '';
          preview.classList.toggle('text-danger', Boolean(pelangganInput.value.trim()));
        }
        setSlipText('slipPelanggan', 'Belum dipilih');
      }
    }

    // Karyawan
    const karyawanInput = document.getElementById('karyawanInput');
    if (karyawanInput) {
      const opt = findDatalistOption(karyawanInput);
      const preview = document.getElementById('karyawanPreview');
      if (opt) {
        const nama = opt.getAttribute('data-nama') || opt.label || opt.value;
        if (preview) {
          preview.textContent = 'Terpilih: ' + opt.label;
          preview.classList.remove('text-danger');
        }
        setSlipText('slipKaryawan', nama);
      } else {
        if (preview) {
          preview.textContent = karyawanInput.value.trim() ? 'ID belum cocok dengan daftar karyawan.' : '';
          preview.classList.toggle('text-danger', Boolean(karyawanInput.value.trim()));
        }
        setSlipText('slipKaryawan', 'Belum dipilih');
      }
    }

    // Menu + Harga + Qty -> Total
    const menuInput = document.getElementById('menuInput');
    const qtyInput = document.getElementById('jumlah');
    let harga = 0;
    if (menuInput) {
      const opt = findDatalistOption(menuInput);
      const preview = document.getElementById('menuPreview');
      if (opt) {
        const nama = opt.getAttribute('data-nama') || opt.label || opt.value;
        harga = parseFloat(opt.getAttribute('data-harga') || '0');
        if (preview) {
          preview.textContent = 'Terpilih: ' + opt.label;
          preview.classList.remove('text-danger');
        }
        setSlipText('slipMenu', nama);
        setSlipText('slipHarga', formatRupiah(harga));
      } else {
        if (preview) {
          preview.textContent = menuInput.value.trim() ? 'ID belum cocok dengan daftar menu.' : '';
          preview.classList.toggle('text-danger', Boolean(menuInput.value.trim()));
        }
        setSlipText('slipMenu', 'Belum dipilih');
        setSlipText('slipHarga', 'Rp 0');
      }
    }

    const qty = qtyInput ? parseInt(qtyInput.value || '0', 10) : 0;
    setSlipText('slipJumlah', qty > 0 ? qty + ' porsi' : '0 porsi');
    const total = harga > 0 && qty > 0 ? harga * qty : 0;
    setSlipText('estimatedTotalHarga', formatRupiah(total));

    // Context field: Nomor Meja (Dine-In) or Metode Ambil (Takeaway)
    const mejaInput = document.getElementById('nomorMeja');
    if (mejaInput) {
      setSlipText('slipContext', mejaInput.value.trim() || 'Belum diisi');
    }
    const metodeInput = document.getElementById('metodeAmbil');
    if (metodeInput) {
      setSlipText('slipContext', metodeInput.value || 'Belum dipilih');
    }

    const tanggalInput = document.getElementById('tanggalPesanan');
    if (tanggalInput) {
      setSlipText('slipTanggal', tanggalInput.value || '-');
    }
  };

  ['pelangganInput', 'karyawanInput', 'menuInput', 'jumlah', 'nomorMeja', 'metodeAmbil', 'tanggalPesanan']
    .forEach((id) => {
      const el = document.getElementById(id);
      if (el) {
        el.addEventListener('input', syncOrderSlip);
        el.addEventListener('change', syncOrderSlip);
      }
    });

  syncOrderSlip();
});
