"use strict";

const modal = document.getElementById("modal");

document.getElementById("clear-btn").addEventListener("click", () => modal.classList.add("open"));
document.getElementById("cancel-btn").addEventListener("click", () => modal.classList.remove("open"));

modal.addEventListener("click", e => {
  if (e.target === modal) modal.classList.remove("open");
});
