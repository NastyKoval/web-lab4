"use strict";

const canvas = document.getElementById("plane");
const ctx = canvas.getContext("2d");
const C = 200, U = 160;
const X_MIN = -5, X_MAX = 3, Y_MIN = -3, Y_MAX = 5;
const NUMBER = /^-?\d+(\.\d+)?$/;

function upper(u) {
  u = Math.abs(u);
  if (u <= 0.5) return 2.25;
  if (u <= 0.75) return 3 * u + 0.75;
  if (u <= 1) return 9 - 8 * u;
  if (u <= 3) {
    const s = 6 * Math.sqrt(10);
    return 1.5 - 0.5 * u + s / 7 - s / 14 * Math.sqrt(Math.max(0, 4 - (u - 1) ** 2));
  }
  return ellipse(u);
}

function lower(u) {
  u = Math.abs(u);
  if (u <= 4) {
    const wave = Math.abs(u - 2) - 1;
    return u / 2 - (3 * Math.sqrt(33) - 7) / 112 * u * u - 3 + Math.sqrt(Math.max(0, 1 - wave * wave));
  }
  return -ellipse(u);
}

function ellipse(u) {
  return 3 * Math.sqrt(Math.max(0, 1 - u * u / 49));
}

const px = k => C + k * U;
const py = k => C - k * U;

function currentR() {
  const box = document.querySelector("#r-group input:checked");
  return box ? Number(box.value) : null;
}

function savedPoints() {
  return [...document.querySelectorAll("#results-body tr")].map(tr => ({
    x: Number(tr.dataset.x), y: Number(tr.dataset.y),
    r: Number(tr.dataset.r), hit: tr.dataset.hit === "true"
  }));
}

function draw() {
  const r = currentR();
  ctx.clearRect(0, 0, 400, 400);

  ctx.fillStyle = "rgba(22, 181, 181, 0.35)";
  ctx.beginPath();
  for (let i = 0; i <= 1400; i++) {
    const u = -7 + i / 100;
    ctx.lineTo(px(u / 7), py(upper(u) / 6));
  }
  for (let i = 1400; i >= 0; i--) {
    const u = -7 + i / 100;
    ctx.lineTo(px(u / 7), py(lower(u) / 6));
  }
  ctx.closePath();
  ctx.fill();

  ctx.strokeStyle = ctx.fillStyle = "#7a2447";
  ctx.beginPath();
  ctx.moveTo(0, C); ctx.lineTo(400, C); ctx.moveTo(C, 0); ctx.lineTo(C, 400);
  ctx.stroke();
  ctx.font = "12px Arial";
  ctx.fillText("x", 388, C + 14); ctx.fillText("y", C + 5, 12);
  [["R", 1], ["R/2", 0.5], ["-R/2", -0.5], ["-R", -1]].forEach(([t, k]) => {
    const label = r ? String(k * r) : t;
    ctx.fillText(label, px(k) - 8, C + 16);
    ctx.fillText(label, C + 6, py(k) + 4);
  });

  savedPoints().forEach(p => {
    const scale = r || p.r;
    ctx.beginPath();
    ctx.arc(px(p.x / scale), py(p.y / scale), 4, 0, 2 * Math.PI);
    ctx.fillStyle = p.hit ? "#2e7d32" : "#b3121f";
    ctx.fill();
  });
}

document.getElementById("r-group").addEventListener("change", e => {
  if (e.target.checked) {
    document.querySelectorAll("#r-group input").forEach(b => { if (b !== e.target) b.checked = false; });
  }
  document.getElementById("click-msg").textContent = "";
  draw();
});

function validate() {
  const errors = [];
  const yInput = document.getElementById("y-value");
  const y = yInput.value.trim().replace(",", ".");
  yInput.value = y;

  if (!document.querySelector("#x-group input:checked")) errors.push("Выберите X.");
  if (y === "") errors.push("Введите Y.");
  else if (!NUMBER.test(y)) errors.push("Y должно быть числом, например 1.5.");
  else if (Number(y) <= Y_MIN || Number(y) >= Y_MAX) errors.push("Y должно быть строго между -3 и 5.");
  if (currentR() === null) errors.push("Выберите R.");
  return errors;
}

document.getElementById("point-form").addEventListener("submit", e => {
  const errors = validate();
  if (errors.length) {
    e.preventDefault();
    document.getElementById("error-box").textContent = errors.join("\n");
  }
});

document.getElementById("point-form").addEventListener("reset", () => {
  document.getElementById("error-box").textContent = "";
  setTimeout(draw);
});

canvas.addEventListener("click", e => {
  const msg = document.getElementById("click-msg");
  const r = currentR();
  if (r === null) {
    msg.textContent = "Нельзя определить координаты: сначала выберите R.";
    return;
  }

  const cx = e.offsetX * canvas.width / canvas.clientWidth;
  const cy = e.offsetY * canvas.height / canvas.clientHeight;
  const x = Number(((cx - C) / U * r).toFixed(3));
  const y = Number(((C - cy) / U * r).toFixed(3));

  if (x < X_MIN || x > X_MAX || y <= Y_MIN || y >= Y_MAX) {
    msg.textContent = `Точка (${x}; ${y}) вне допустимых значений: X ∈ [-5; 3], Y ∈ (-3; 5).`;
    return;
  }

  const form = document.getElementById("click-form");
  form.elements.x.value = x;
  form.elements.y.value = y;
  form.elements.r.value = r;
  form.submit();
});

draw();
