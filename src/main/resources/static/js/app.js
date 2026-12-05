document.addEventListener("DOMContentLoaded", () => {
  const currency = document.body.dataset.currency || "INR";
  const fmt = new Intl.NumberFormat(
    currency === "INR" ? "en-IN" : navigator.language || "en-US",
    {
      style: "currency",
      currency,
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    },
  );
  const reduced = matchMedia("(prefers-reduced-motion: reduce)").matches;
  document.querySelectorAll(".money").forEach((el) => {
    const amount = Number(el.dataset.value);
    el.textContent = fmt.format(amount);
    if (el.classList.contains("counter") && !reduced) {
      const start = performance.now();
      function frame(t) {
        let p = Math.min((t - start) / 650, 1);
        el.textContent = fmt.format(amount * (1 - Math.pow(1 - p, 3)));
        if (p < 1) requestAnimationFrame(frame);
      }
      requestAnimationFrame(frame);
    }
  });
  document.querySelectorAll(".theme-toggle").forEach((b) =>
    b.addEventListener("click", () => {
      const theme =
        document.documentElement.dataset.theme === "light" ? "dark" : "light";
      document.documentElement.dataset.theme = theme;
      try {
        localStorage.setItem("theme", theme);
      } catch (e) {}
      if (window.expenseCharts)
        window.expenseCharts.forEach((c) => {
          c.options.plugins.legend.labels.color = getComputedStyle(
            document.body,
          ).getPropertyValue("--muted");
          c.update();
        });
    }),
  );
  document
    .querySelector(".menu-toggle")
    ?.addEventListener("click", () =>
      document.querySelector(".sidebar").classList.toggle("open"),
    );
  document.querySelectorAll(".sidebar nav a").forEach((a) => {
    if (location.pathname.startsWith(new URL(a.href).pathname))
      a.classList.add("active");
  });
  document.querySelectorAll(".password-toggle").forEach((b) =>
    b.addEventListener("click", () => {
      const i = b.parentElement.querySelector("input");
      i.type = i.type === "password" ? "text" : "password";
      b.setAttribute(
        "aria-label",
        i.type === "password" ? "Show password" : "Hide password",
      );
    }),
  );
  document.querySelectorAll(".confirm-delete").forEach((f) =>
    f.addEventListener("submit", (e) => {
      if (!confirm("Delete this record? This cannot be undone."))
        e.preventDefault();
    }),
  );
  const search = document.getElementById("currency-search"),
    select = document.getElementById("currency");
  if (search && select) {
    const options = Array.from(select.options).map((o) => ({
      value: o.value,
      text: o.textContent,
    }));
    search.addEventListener("input", () => {
      const selected = select.value;
      select.replaceChildren();
      options
        .filter(
          (o) =>
            o.value === selected ||
            o.text.toLowerCase().includes(search.value.toLowerCase()),
        )
        .forEach((o) =>
          select.add(new Option(o.text, o.value, false, o.value === selected)),
        );
    });
  }
  const exportLink = document.getElementById("export-link");
  if (exportLink) {
    const params = new URLSearchParams(location.search);
    params.delete("page");
    exportLink.href = "/transactions/export?" + params;
  }
  document.querySelectorAll(".page-link").forEach((a) => {
    const p = new URLSearchParams(location.search);
    p.set("page", a.dataset.page);
    a.href = "/transactions?" + p;
  });
  const date = document.querySelector('input[name="date"]');
  if (date) {
    const parts = new Intl.DateTimeFormat("en-CA", {
      timeZone: "Asia/Kolkata",
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
    }).formatToParts(new Date());
    const get = (t) => parts.find((p) => p.type === t).value;
    date.max = get("year") + "-" + get("month") + "-" + get("day");
  }
  if (!window.chartData) return;
  if (!window.Chart) {
    document
      .querySelectorAll(".chart-fallback")
      .forEach((x) => (x.hidden = false));
    return;
  }
  const d = window.chartData,
    muted = getComputedStyle(document.body).getPropertyValue("--muted"),
    grid = getComputedStyle(document.body).getPropertyValue("--line");
  Chart.defaults.font.family = "DM Sans";
  Chart.defaults.color = muted;
  const common = {
    responsive: true,
    maintainAspectRatio: false,
    animation: reduced ? false : { duration: 800 },
    plugins: {
      legend: {
        position: "bottom",
        labels: { usePointStyle: true, boxWidth: 7, padding: 22, color: muted },
      },
      tooltip: {
        callbacks: { label: (c) => c.dataset.label + ": " + fmt.format(c.raw) },
      },
    },
  };
  const trend = new Chart(document.getElementById("trendChart"), {
    type: "bar",
    data: {
      labels: d.labels,
      datasets: [
        {
          label: "Income",
          data: d.income,
          backgroundColor: "#53dcb0",
          borderRadius: 4,
          barPercentage: 0.65,
        },
        {
          label: "Expenses",
          data: d.expenses,
          backgroundColor: "#326a65",
          borderRadius: 4,
          barPercentage: 0.65,
        },
      ],
    },
    options: {
      ...common,
      scales: {
        x: {
          grid: { display: false },
          border: { display: false },
          ticks: { font: { size: 10 } },
        },
        y: {
          grid: { color: grid },
          border: { display: false },
          ticks: {
            font: { size: 10 },
            callback: (v) => (v >= 1000 ? v / 1000 + "k" : v),
          },
        },
      },
    },
  });
  window.expenseCharts = [trend];
  if (d.amounts.length) {
    const donut = new Chart(document.getElementById("categoryChart"), {
      type: "doughnut",
      data: {
        labels: d.categories,
        datasets: [
          {
            label: "Spent",
            data: d.amounts,
            backgroundColor: [
              "#56dfb0",
              "#33a48f",
              "#437b8d",
              "#bbd4a4",
              "#e5bc87",
              "#9188b4",
              "#809d98",
              "#cf8974",
              "#638f6b",
            ],
            borderWidth: 0,
            hoverOffset: 5,
          },
        ],
      },
      options: {
        ...common,
        cutout: "74%",
        plugins: {
          ...common.plugins,
          legend: {
            position: "bottom",
            labels: {
              usePointStyle: true,
              boxWidth: 6,
              padding: 13,
              font: { size: 9 },
              color: muted,
            },
          },
          tooltip: {
            callbacks: { label: (c) => c.label + ": " + fmt.format(c.raw) },
          },
        },
      },
    });
    window.expenseCharts.push(donut);
  } else {
    document.getElementById("categoryChart").hidden = true;
    document.getElementById("categoryEmpty").hidden = false;
  }
});
