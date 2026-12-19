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
      const activeTab = button.getAttribute('data-active-tab');
      const idInput = modalDelete.querySelector('#deleteItemId');
      const labelInput = modalDelete.querySelector('#deleteItemLabel');
      const tabInput = modalDelete.querySelector('#deleteActiveTab');
      if (idInput) idInput.value = itemId || '';
      if (labelInput) labelInput.value = itemLabel || '';
      if (tabInput && activeTab) tabInput.value = activeTab;
    });
  }

  // 2b. Input rupiah: tampil dengan titik ribuan (12.000 / 3.200.000), hidden selalu angka polos.
  //     Field lama memakai type=number + step (500 / 50000) sehingga angka bebas ditolak browser.
  const formatRupiahInput = (digits) => {
    if (!digits) return '';
    return digits.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  };
  const syncRupiahInput = (display) => {
    const target = document.getElementById(display.getAttribute('data-rupiah-target') || '');
    const digits = display.value.replace(/[^\d]/g, '').replace(/^0+(?=\d)/, '');
    display.value = formatRupiahInput(digits);
    if (target) target.value = digits;
    return digits;
  };
  document.querySelectorAll('.rupiah-input').forEach((display) => {
    const target = document.getElementById(display.getAttribute('data-rupiah-target') || '');
    // Form edit: tampilkan nilai awal dari hidden (mis. "6000.0") sebagai "6.000".
    if (target && target.value && !display.value.trim()) {
      const initial = String(Math.floor(parseFloat(target.value) || 0));
      if (initial !== '0') {
        display.value = formatRupiahInput(initial);
        target.value = initial;
      }
    } else {
      syncRupiahInput(display);
    }
    display.addEventListener('input', () => {
      // Pertahankan posisi kursor berdasarkan jumlah digit sebelum kursor.
      const digitsBefore = display.value.slice(0, display.selectionStart || 0).replace(/[^\d]/g, '').length;
      syncRupiahInput(display);
      let pos = 0;
      let seen = 0;
      const text = display.value;
      while (pos < text.length && seen < digitsBefore) {
        if (/\d/.test(text[pos])) seen += 1;
        pos += 1;
      }
      try { display.setSelectionRange(pos, pos); } catch (e) { /* inputmode numeric: abaikan */ }
    });
    display.addEventListener('blur', () => syncRupiahInput(display));
  });
  document.querySelectorAll('form').forEach((form) => {
    if (form.querySelector('.rupiah-input')) {
      form.addEventListener('submit', () => {
        form.querySelectorAll('.rupiah-input').forEach(syncRupiahInput);
      });
    }
  });

  // 3. Live order slip: pelanggan = nama yang diketik, karyawan/menu = dropdown nama terpilih.
  const formatRupiah = (amount) => 'Rp ' + Number(amount || 0).toLocaleString('id-ID');
  const escapeHtml = (s) => String(s ?? '').replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));

  const setSlipText = (id, text) => {
    const el = document.getElementById(id);
    if (el) el.textContent = text;
  };

  // --- Daftar pesanan di panel samping (form tambah pesanan) ---
  const cart = new Map(); // menuId(string) -> {id, nama, harga, stok, jumlah}
  const cartListEl = document.getElementById('cartList');
  const cartItemsInput = document.getElementById('cartItems');
  const hasCart = Boolean(cartListEl && cartItemsInput);

  const cartTotal = () => [...cart.values()].reduce((sum, i) => sum + i.harga * i.jumlah, 0);

  function renderCart() {
    if (!hasCart) return;
    cartItemsInput.value = JSON.stringify(
      [...cart.values()].map((i) => ({ menuId: Number(i.id), jumlah: i.jumlah })));

    document.querySelectorAll('[data-cart-qty-for]').forEach((badge) => {
      const item = cart.get(badge.getAttribute('data-cart-qty-for'));
      const qty = item ? item.jumlah : 0;
      badge.hidden = qty === 0;
      badge.textContent = qty;
    });

    if (cart.size === 0) {
      cartListEl.innerHTML = '<p class="cart-empty">Klik kartu menu di atas untuk mulai membuat pesanan.</p>';
    } else {
      cartListEl.innerHTML = [...cart.values()].map((i) => `
        <div class="cart-row">
          <div class="cart-row-info">
            <span class="cart-row-name">${escapeHtml(i.nama)}</span>
            <span class="cart-row-price num">${formatRupiah(i.harga)} × ${i.jumlah} = ${formatRupiah(i.harga * i.jumlah)}</span>
          </div>
          <div class="cart-row-actions">
            <button type="button" class="cart-btn" data-cart-action="dec" data-menu-id="${i.id}" aria-label="Kurangi">−</button>
            <span class="cart-qty num">${i.jumlah}</span>
            <button type="button" class="cart-btn" data-cart-action="inc" data-menu-id="${i.id}" aria-label="Tambah">+</button>
            <button type="button" class="cart-btn cart-btn-remove" data-cart-action="remove" data-menu-id="${i.id}" aria-label="Hapus">Hapus</button>
          </div>
        </div>`).join('');
    }
    setSlipText('estimatedTotalHarga', formatRupiah(cartTotal()));
  }

  function addToCart(id, nama, harga, stok) {
    const existing = cart.get(String(id));
    const current = existing ? existing.jumlah : 0;
    if (stok !== null && !Number.isNaN(stok) && current + 1 > stok) {
      alert(`Stok ${nama} hanya tersisa ${stok} dan tidak dapat ditambah lagi.`);
      return;
    }
    cart.set(String(id), { id: String(id), nama, harga: Number(harga) || 0, stok, jumlah: current + 1 });
    renderCart();
  }

  if (hasCart) {
    // Pre-populate cart jika form edit menyediakan initial cartItems JSON
    const initialJson = (cartItemsInput.value || '').trim();
    if (initialJson && initialJson !== '[]') {
      try {
        const parsed = JSON.parse(initialJson);
        if (Array.isArray(parsed)) {
          parsed.forEach((entry) => {
            const idStr = String(entry.menuId || '');
            const qty = parseInt(entry.jumlah || '0', 10);
            if (!idStr || qty <= 0) return;
            const card = document.querySelector(`#menuCards .menu-card[data-menu-id="${idStr}"]`);
            if (card) {
              const nama = card.getAttribute('data-menu-nama') || 'Menu';
              const harga = Number(card.getAttribute('data-menu-harga')) || 0;
              const stok = parseInt(card.getAttribute('data-menu-stok') || '', 10);
              // Di halaman edit, stok efektif mencakup porsi yang sudah dipesan sebelumnya
              const effectiveStok = Number.isNaN(stok) ? null : stok + qty;
              card.setAttribute('data-menu-stok', effectiveStok !== null ? String(effectiveStok) : '');
              card.disabled = false;
              cart.set(idStr, { id: idStr, nama, harga, stok: effectiveStok, jumlah: qty });
            }
          });
        }
      } catch (e) {
        // abaikan jika JSON awal tidak valid
      }
    }

    document.querySelectorAll('#menuCards .menu-card').forEach((card) => {
      card.addEventListener('click', () => {
        addToCart(
          card.getAttribute('data-menu-id'),
          card.getAttribute('data-menu-nama') || 'Menu',
          card.getAttribute('data-menu-harga'),
          parseInt(card.getAttribute('data-menu-stok') || '', 10));
      });
    });

    cartListEl.addEventListener('click', (event) => {
      const btn = event.target.closest('button[data-cart-action]');
      if (!btn) return;
      const id = btn.getAttribute('data-menu-id');
      const item = cart.get(id);
      if (!item) return;
      const action = btn.getAttribute('data-cart-action');
      if (action === 'inc') {
        addToCart(item.id, item.nama, item.harga, item.stok);
      } else if (action === 'dec') {
        if (item.jumlah <= 1) cart.delete(id); else item.jumlah -= 1;
        renderCart();
      } else if (action === 'remove') {
        cart.delete(id);
        renderCart();
      }
    });

    // --- Konfirmasi Pembayaran Multi-Metode (Tunai / QRIS 5 Menit / Transfer / Bayar Nanti) ---
    const form = document.getElementById('pesananForm');
    const confirmModalEl = document.getElementById('modalQrisKonfirmasi');
    const checkoutMethodHidden = document.getElementById('checkoutMetodePembayaran');
    const checkoutCashHidden = document.getElementById('checkoutUangBayar');
    const checkoutCashInput = document.getElementById('checkoutCashInput');
    const checkoutChangeBox = document.getElementById('checkoutChangeBox');
    const checkoutChangeLabel = document.getElementById('checkoutChangeLabel');
    const checkoutChangeValue = document.getElementById('checkoutChangeValue');
    const okBtn = document.getElementById('qrisBerhasilBtn');
    const panelTunai = document.getElementById('checkoutPanelTunai');
    const panelQris = document.getElementById('checkoutPanelQris');
    const panelTransfer = document.getElementById('checkoutPanelTransfer');
    const panelBayarNanti = document.getElementById('checkoutPanelBayarNanti');

    let confirmed = false;
    let countdownTimer = null;
    let remainingSeconds = 300;
    let selectedCheckoutMethod = 'TUNAI';

    const setConfirmText = (id, text) => {
      const el = document.getElementById(id);
      if (el) el.textContent = text;
    };

    const parseCashDigits = (val) => {
      const clean = String(val || '').replace(/[^\d]/g, '').replace(/^0+(?=\d)/, '');
      return clean ? Number(clean) : 0;
    };

    const stopCountdown = () => {
      if (countdownTimer) clearInterval(countdownTimer);
      countdownTimer = null;
    };

    const renderCountdown = () => {
      const safe = Math.max(remainingSeconds, 0);
      const m = String(Math.floor(safe / 60)).padStart(2, '0');
      const s = String(safe % 60).padStart(2, '0');
      setConfirmText('qrisCountdown', m + ':' + s);
      const expired = remainingSeconds <= 0;
      const expiredText = document.getElementById('qrisExpiredText');
      if (expiredText) expiredText.hidden = !expired;
      if (selectedCheckoutMethod === 'QRIS' && okBtn) {
        okBtn.disabled = expired;
      }
    };

    const startCountdown = () => {
      if (countdownTimer) clearInterval(countdownTimer);
      remainingSeconds = 300;
      renderCountdown();
      countdownTimer = setInterval(() => {
        remainingSeconds -= 1;
        renderCountdown();
        if (remainingSeconds <= 0) clearInterval(countdownTimer);
      }, 1000);
    };

    const syncCheckoutCash = () => {
      const total = Math.round(cartTotal());
      const cash = parseCashDigits(checkoutCashInput?.value || '');
      if (checkoutCashInput) {
        checkoutCashInput.value = cash > 0 ? formatRupiahInput(String(cash)) : '';
      }
      if (checkoutCashHidden) {
        checkoutCashHidden.value = selectedCheckoutMethod === 'TUNAI' && cash > 0 ? String(cash) : '';
      }
      if (selectedCheckoutMethod !== 'TUNAI') return;
      const diff = cash - total;
      if (cash < total) {
        checkoutChangeBox?.classList.add('insufficient');
        if (checkoutChangeLabel) checkoutChangeLabel.textContent = 'Uang kurang';
        if (checkoutChangeValue) checkoutChangeValue.textContent = formatRupiah(Math.abs(diff));
        if (okBtn) okBtn.disabled = true;
      } else {
        checkoutChangeBox?.classList.remove('insufficient');
        if (checkoutChangeLabel) checkoutChangeLabel.textContent = 'Kembalian';
        if (checkoutChangeValue) checkoutChangeValue.textContent = formatRupiah(diff);
        if (okBtn) okBtn.disabled = false;
      }
    };

    const selectCheckoutMethod = (method) => {
      selectedCheckoutMethod = method;
      if (checkoutMethodHidden) checkoutMethodHidden.value = method;
      confirmModalEl?.querySelectorAll('[data-checkout-method]').forEach((b) => {
        b.classList.toggle('active', b.getAttribute('data-checkout-method') === method);
      });
      if (panelTunai) panelTunai.hidden = method !== 'TUNAI';
      if (panelQris) panelQris.hidden = method !== 'QRIS';
      if (panelTransfer) panelTransfer.hidden = method !== 'TRANSFER';
      if (panelBayarNanti) panelBayarNanti.hidden = method !== 'BAYAR_NANTI';

      if (method === 'QRIS') {
        const total = cartTotal();
        const draftNumber = 'DRAFT-' + String(Date.now()).slice(-8);
        const qrBox = document.getElementById('qrisConfirmSvg');
        if (qrBox && window.warkopQris) {
          window.warkopQris.render(qrBox, window.warkopQris.payload(draftNumber, total));
        }
        startCountdown();
        if (okBtn) {
          okBtn.textContent = 'Berhasil (QRIS)';
          okBtn.disabled = remainingSeconds <= 0;
        }
      } else {
        stopCountdown();
        if (method === 'TUNAI') {
          if (okBtn) okBtn.textContent = 'Bayar Tunai & Simpan';
          syncCheckoutCash();
        } else if (method === 'TRANSFER') {
          if (checkoutCashHidden) checkoutCashHidden.value = '';
          if (okBtn) {
            okBtn.textContent = 'Konfirmasi Transfer & Simpan';
            okBtn.disabled = false;
          }
        } else {
          if (checkoutCashHidden) checkoutCashHidden.value = '';
          if (okBtn) {
            okBtn.textContent = 'Simpan (Belum Lunas)';
            okBtn.disabled = false;
          }
        }
      }
    };

    confirmModalEl?.querySelectorAll('[data-checkout-method]').forEach((btn) => {
      btn.addEventListener('click', () => selectCheckoutMethod(btn.getAttribute('data-checkout-method') || 'TUNAI'));
    });

    checkoutCashInput?.addEventListener('input', syncCheckoutCash);

    confirmModalEl?.querySelectorAll('[data-checkout-cash]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const val = btn.getAttribute('data-checkout-cash');
        const num = val === 'exact' ? Math.round(cartTotal()) : Number(val || 0);
        if (checkoutCashInput) checkoutCashInput.value = formatRupiahInput(String(num));
        syncCheckoutCash();
      });
    });

    const openQrisConfirm = () => {
      const total = Math.round(cartTotal());
      const menuLabel = [...cart.values()].map((i) => i.nama + ' x ' + i.jumlah).join(', ');
      setConfirmText('qrisConfirmTotal', formatRupiah(total));
      setConfirmText('qrisConfirmMenu', menuLabel || '-');
      if (checkoutCashInput) checkoutCashInput.value = formatRupiahInput(String(total));
      selectCheckoutMethod('TUNAI');
      if (confirmModalEl && typeof bootstrap !== 'undefined') {
        bootstrap.Modal.getOrCreateInstance(confirmModalEl).show();
      }
    };

    if (form) {
      form.addEventListener('submit', (event) => {
        if (cart.size === 0) {
          event.preventDefault();
          alert('Pilih minimal 1 menu terlebih dahulu dengan mengeklik kartu menu di panel samping.');
          document.getElementById('menuCards')?.scrollIntoView({ behavior: 'smooth', block: 'center' });
          return;
        }
        if (!confirmModalEl || confirmed) return;
        event.preventDefault();
        openQrisConfirm();
      });
    }

    document.getElementById('qrisBerhasilBtn')?.addEventListener('click', () => {
      if (selectedCheckoutMethod === 'TUNAI') {
        syncCheckoutCash();
        const cash = parseCashDigits(checkoutCashInput?.value || '');
        if (cash < Math.round(cartTotal())) return;
      }
      confirmed = true;
      stopCountdown();
      if (confirmModalEl) bootstrap.Modal.getOrCreateInstance(confirmModalEl).hide();
      form.submit();
    });

    document.getElementById('qrisUbahBtn')?.addEventListener('click', () => {
      // Kembali ke form dengan data terakhir (tidak diubah).
      stopCountdown();
      if (confirmModalEl) bootstrap.Modal.getOrCreateInstance(confirmModalEl).hide();
    });

    document.getElementById('qrisBatalBtn')?.addEventListener('click', () => {
      // Dianggap batal: form dikosongkan lagi.
      stopCountdown();
      if (confirmModalEl) bootstrap.Modal.getOrCreateInstance(confirmModalEl).hide();
      form.reset();
      cart.clear();
      renderCart();
      syncOrderSlip();
    });

    if (confirmModalEl) {
      confirmModalEl.addEventListener('hidden.bs.modal', stopCountdown);
    }
  }

  // --- Slip sinkronisasi (form edit: 1 menu; form tambah: pelanggan/karyawan/konteks saja) ---
  const syncOrderSlip = () => {
    // Pelanggan: input teks nama (datalist hanya untuk autocomplete nama yang sudah ada)
    const pelangganInput = document.getElementById('pelangganInput');
    if (pelangganInput) {
      const nama = pelangganInput.value.trim();
      const preview = document.getElementById('pelangganPreview');
      setSlipText('slipPelanggan', nama || 'Belum diisi');
      if (preview) {
        if (!nama) {
          preview.textContent = '';
        } else {
          const list = document.getElementById(pelangganInput.getAttribute('list') || '');
          const matchedOpt = list
            ? Array.from(list.options).find((o) => o.value.trim().toLowerCase() === nama.toLowerCase())
            : null;
          if (matchedOpt) {
            const tipe = (matchedOpt.getAttribute('data-tipe') || 'MEMBER').toUpperCase();
            preview.textContent = tipe === 'MEMBER'
              ? 'Member terdaftar: ' + nama
              : 'Pelanggan non-member: ' + nama;
          } else {
            preview.textContent = 'Pelanggan baru (Non-Member): "' + nama + '"';
          }
          preview.classList.remove('text-danger');
        }
      }
    }

    // Karyawan: <select> berisi nama karyawan yang sudah ditambahkan
    const karyawanInput = document.getElementById('karyawanInput');
    if (karyawanInput) {
      const preview = document.getElementById('karyawanPreview');
      const opt = karyawanInput.tagName === 'SELECT'
        ? karyawanInput.options[karyawanInput.selectedIndex] : null;
      const label = opt && karyawanInput.value ? opt.textContent.trim() : '';
      setSlipText('slipKaryawan', label ? label.split(' — ')[0].trim() : 'Belum dipilih');
      if (preview) preview.textContent = label ? 'Terpilih: ' + label : '';
    }

    // Menu (hanya di form edit): <select> berisi nama menu yang sudah ditambahkan
    const menuInput = document.getElementById('menuInput');
    if (menuInput && !hasCart) {
      const preview = document.getElementById('menuPreview');
      const opt = menuInput.tagName === 'SELECT' ? menuInput.options[menuInput.selectedIndex] : null;
      let harga = 0;
      if (opt && menuInput.value) {
        const nama = opt.getAttribute('data-nama') || opt.textContent.trim().split(' — ')[0].trim();
        harga = parseFloat(opt.getAttribute('data-harga') || '0');
        if (preview) preview.textContent = 'Terpilih: ' + opt.textContent.trim();
        setSlipText('slipMenu', nama);
        setSlipText('slipHarga', formatRupiah(harga));
      } else {
        if (preview) preview.textContent = '';
        setSlipText('slipMenu', 'Belum dipilih');
        setSlipText('slipHarga', 'Rp 0');
      }
      const qtyInput = document.getElementById('jumlah');
      const qty = qtyInput ? parseInt(qtyInput.value || '0', 10) : 0;
      setSlipText('slipJumlah', qty > 0 ? qty + ' porsi' : '0 porsi');
      setSlipText('estimatedTotalHarga', formatRupiah(harga > 0 && qty > 0 ? harga * qty : 0));
    } else if (hasCart) {
      renderCart();
    }

    const mejaInput = document.getElementById('nomorMeja');
    if (mejaInput) setSlipText('slipContext', mejaInput.value.trim() || 'Belum diisi');
    const metodeInput = document.getElementById('metodeAmbil');
    if (metodeInput) setSlipText('slipContext', metodeInput.value || 'Belum dipilih');

    const tanggalInput = document.getElementById('tanggalPesanan');
    if (tanggalInput) setSlipText('slipTanggal', tanggalInput.value || '-');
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
  renderCart();
});
