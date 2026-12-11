const express = require("express");
const app = express();
const PORT = process.env.PORT || 3001;

const DESCUENTOS = new Map([
  ["electronica", 12],
  ["hogar", 8],
  ["deportes", 15],
  ["ropa", 20],
]);

const normalizar = (texto) =>
  texto.trim().toLowerCase().normalize("NFD").replace(/[̀-ͯ]/g, "");

app.get("/", (req, res) => {
  res.json({ servicio: "descuentos", estado: "ok" });
});

app.get("/api/descuento", (req, res) => {
  const precio = Number(req.query.precio);
  const categoria = req.query.categoria;

  if (!Number.isFinite(precio) || precio <= 0) {
    return res.status(400).json({ message: "precio es requerido y debe ser mayor a 0" });
  }
  if (typeof categoria !== "string" || categoria.trim() === "") {
    return res.status(400).json({ message: "categoria es requerida" });
  }

  const porcentaje = DESCUENTOS.get(normalizar(categoria)) ?? 0;
  const precioFinal = Math.round(precio * (100 - porcentaje)) / 100;

  res.json({ precio, categoria, porcentaje, precioFinal });
});

app.listen(PORT, () => console.log("Servicio de descuentos en el puerto " + PORT));
