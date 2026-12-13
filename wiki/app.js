(function () {
  const data = window.WIKI_DATA || [];
  const grid = document.getElementById("catalog-grid");
  const searchInput = document.getElementById("search-input");
  const tabs = document.querySelectorAll(".tab-btn");
  const resultsCount = document.getElementById("results-count");

  const modalBackdrop = document.getElementById("modal-backdrop");
  const modalClose = document.getElementById("modal-close");
  const modalSprite = document.getElementById("modal-sprite");
  const modalTitle = document.getElementById("modal-title");
  const modalId = document.getElementById("modal-id");
  const modalDesc = document.getElementById("modal-desc");
  const modalSpecs = document.getElementById("modal-specs");
  const copyIdBtn = document.getElementById("copy-id-btn");

  let activeCat = "all";
  let query = "";

  // Update Hero telemetry counters
  document.getElementById("stat-total").textContent = data.length;
  document.getElementById("stat-machines").textContent = data.filter((d) => d.cat === "maquinas").length;
  document.getElementById("stat-eva").textContent = data.filter((d) => d.cat === "eva").length;
  document.getElementById("stat-crimson").textContent = data.filter(
    (d) => d.cat === "corrupcao" || d.cat === "criaturas"
  ).length;

  function isCrimson(item) {
    return item.cat === "corrupcao" || item.cat === "criaturas";
  }

  function render() {
    const q = query.trim().toLowerCase();
    const filtered = data.filter((item) => {
      const catMatch = activeCat === "all" || item.cat === activeCat;
      if (!catMatch) return false;
      if (!q) return true;
      return (
        item.name.toLowerCase().includes(q) ||
        item.id.toLowerCase().includes(q) ||
        item.desc.toLowerCase().includes(q) ||
        item.badge.toLowerCase().includes(q)
      );
    });

    resultsCount.textContent = `${filtered.length} registro${filtered.length === 1 ? "" : "s"} encontrado${filtered.length === 1 ? "" : "s"}`;

    if (filtered.length === 0) {
      grid.innerHTML = `
        <div style="grid-column:1/-1;padding:2rem;text-align:center;border:1px dashed var(--border-hud);border-radius:6px;color:var(--text-muted);">
          Nenhum item, bloco ou criatura encontrado para "<strong>${escapeHtml(query)}</strong>".
        </div>`;
      return;
    }

    grid.innerHTML = filtered
      .map((item) => {
        const spriteHtml = item.img
          ? `<img src="${item.img}" alt="${escapeHtml(item.name)}" loading="lazy" />`
          : `<span class="sprite-fallback">${escapeHtml(item.symbol || "LTM")}</span>`;

        return `
          <article class="card ${isCrimson(item) ? "is-crimson" : ""}" data-id="${escapeHtml(item.id)}">
            <div class="sprite-box">${spriteHtml}</div>
            <div class="card-body">
              <div class="card-title">${escapeHtml(item.name)}</div>
              <div class="card-id">${escapeHtml(item.id)}</div>
              <div class="card-desc">${escapeHtml(item.desc)}</div>
              <span class="card-badge">${escapeHtml(item.badge)}</span>
            </div>
          </article>
        `;
      })
      .join("");

    grid.querySelectorAll(".card").forEach((card) => {
      card.addEventListener("click", () => {
        const id = card.getAttribute("data-id");
        const found = data.find((d) => d.id === id);
        if (found) openModal(found);
      });
    });
  }

  function openModal(item) {
    modalSprite.innerHTML = item.img
      ? `<img src="${item.img}" alt="${escapeHtml(item.name)}" />`
      : `<span class="sprite-fallback" style="font-size:1.5rem;">${escapeHtml(item.symbol || "LTM")}</span>`;
    modalTitle.textContent = item.name;
    modalId.textContent = item.id;
    modalDesc.textContent = item.desc;

    const specs = item.specs || {};
    modalSpecs.innerHTML = Object.entries(specs)
      .map(
        ([k, v]) => `
        <div class="spec-cell">
          <div class="spec-k">${escapeHtml(k)}</div>
          <div class="spec-v">${escapeHtml(String(v))}</div>
        </div>`
      )
      .join("");

    copyIdBtn.textContent = "Copiar ID";
    modalBackdrop.classList.add("open");
  }

  function closeModal() {
    modalBackdrop.classList.remove("open");
  }

  function escapeHtml(str) {
    return str
      .replaceAll("&", "&amp;")
      .replaceAll("<", "&lt;")
      .replaceAll(">", "&gt;")
      .replaceAll('"', "&quot;");
  }

  tabs.forEach((btn) => {
    btn.addEventListener("click", () => {
      tabs.forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      activeCat = btn.getAttribute("data-cat");
      render();
    });
  });

  searchInput.addEventListener("input", (e) => {
    query = e.target.value;
    render();
  });

  modalClose.addEventListener("click", closeModal);
  modalBackdrop.addEventListener("click", (e) => {
    if (e.target === modalBackdrop) closeModal();
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") closeModal();
  });

  copyIdBtn.addEventListener("click", async () => {
    try {
      await navigator.clipboard.writeText(modalId.textContent);
      copyIdBtn.textContent = "Copiado!";
      setTimeout(() => {
        copyIdBtn.textContent = "Copiar ID";
      }, 1500);
    } catch {
      copyIdBtn.textContent = modalId.textContent;
    }
  });

  render();
})();
