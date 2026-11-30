const API = "http://localhost:8080";

let token = localStorage.getItem("token");
let usuario = localStorage.getItem("usuario");
let rol = localStorage.getItem("rol");
let cacheBodegas = [];
let cacheProductos = [];
let lineas = [];

const $ = (id) => document.getElementById(id);
const esAdmin = () => rol === "ADMIN";

/* ---------------------------------------------------------------
   Utilidades
---------------------------------------------------------------- */
function aviso(texto, error = false) {
  const a = $("aviso");
  a.textContent = texto;
  a.className = "aviso" + (error ? " error" : "");
  clearTimeout(aviso.t);
  aviso.t = setTimeout(() => a.classList.add("oculto"), 6000);
}

async function errorDe(resp) {
  let detalle = "";
  try { const j = await resp.json(); detalle = j.mensaje || j.error || ""; } catch (e) {}
  return `Error ${resp.status}${detalle ? ": " + detalle : ""}`;
}

/** Llama a la API con el token. Devuelve los datos, true (204) o null si falló. */
async function api(path, method = "GET", body) {
  const opts = { method, headers: { "Content-Type": "application/json" } };
  if (token) opts.headers["Authorization"] = "Bearer " + token;
  if (body !== undefined) opts.body = JSON.stringify(body);
  let resp;
  try {
    resp = await fetch(API + path, opts);
  } catch (e) {
    aviso("No se pudo conectar con el servidor (¿está corriendo en " + API + "?)", true);
    return null;
  }
  if (resp.status === 401) { salir("Tu sesión expiró, entra de nuevo."); return null; }
  if (resp.status === 403) { aviso("No tienes permisos para esta acción.", true); return null; }
  if (!resp.ok) { aviso(await errorDe(resp), true); return null; }
  if (resp.status === 204) return true;
  return await resp.json();
}

function btn(texto, fn, clase) {
  const b = document.createElement("button");
  b.textContent = texto;
  if (clase) b.className = clase;
  b.onclick = fn;
  return b;
}

function pintarTabla(id, columnas, filas, acciones) {
  const cont = $(id);
  cont.innerHTML = "";
  if (!filas || !filas.length) { cont.textContent = "Sin resultados."; return; }
  const wrap = document.createElement("div");
  wrap.className = "tabla-wrap";
  const t = document.createElement("table");
  const cab = t.createTHead().insertRow();
  columnas.forEach((c) => { const th = document.createElement("th"); th.textContent = c.titulo; cab.appendChild(th); });
  if (acciones) { const th = document.createElement("th"); th.textContent = "Acciones"; cab.appendChild(th); }
  const cuerpo = t.createTBody();
  filas.forEach((f) => {
    const tr = cuerpo.insertRow();
    columnas.forEach((c) => {
      const v = c.valor ? c.valor(f) : f[c.campo];
      tr.insertCell().textContent = v === null || v === undefined ? "" : v;
    });
    if (acciones) {
      const td = tr.insertCell();
      acciones(f).filter(Boolean).forEach((b) => td.appendChild(b));
    }
  });
  wrap.appendChild(t);
  cont.appendChild(wrap);
}

function fecha(f) { return f ? new Date(f).toLocaleString("es-CO") : ""; }

function llenarSelect(id, items, texto) {
  const s = $(id);
  s.innerHTML = "";
  items.forEach((i) => {
    const o = document.createElement("option");
    o.value = i.id;
    o.textContent = texto(i);
    s.appendChild(o);
  });
}

/* ---------------------------------------------------------------
   Sesión
---------------------------------------------------------------- */
function iniciarSesion(data) {
  token = data.token; usuario = data.username; rol = data.rol;
  localStorage.setItem("token", token);
  localStorage.setItem("usuario", usuario);
  localStorage.setItem("rol", rol);
  mostrarPanel();
}

async function login() {
  const msg = $("msg-auth");
  msg.textContent = "";
  try {
    const resp = await fetch(`${API}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username: $("username").value.trim(), password: $("password").value })
    });
    if (!resp.ok) { msg.textContent = await errorDe(resp); return; }
    iniciarSesion(await resp.json());
  } catch (e) {
    msg.textContent = "No se pudo conectar con el servidor (¿está corriendo en " + API + "?)";
  }
}

async function registrar() {
  const msg = $("msg-auth");
  msg.textContent = "";
  try {
    const resp = await fetch(`${API}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username: $("username").value.trim(), password: $("password").value, rol: $("rol").value })
    });
    if (!resp.ok) { msg.textContent = await errorDe(resp); return; }
    iniciarSesion(await resp.json());
  } catch (e) {
    msg.textContent = "No se pudo conectar con el servidor (¿está corriendo en " + API + "?)";
  }
}

function salir(mensaje) {
  ["token", "usuario", "rol"].forEach((k) => localStorage.removeItem(k));
  token = usuario = rol = null;
  $("panel").classList.add("oculto");
  $("barra").classList.add("oculto");
  $("auth-section").classList.remove("oculto");
  $("password").value = "";
  $("msg-auth").textContent = mensaje || "";
}

function mostrarPanel() {
  $("auth-section").classList.add("oculto");
  $("panel").classList.remove("oculto");
  $("barra").classList.remove("oculto");
  $("quien").textContent = `👤 ${usuario} (${rol})`;
  document.querySelectorAll("[data-admin]").forEach((el) => el.classList.toggle("oculto", !esAdmin()));
  mostrarTab("bodegas");
}

/* ---------------------------------------------------------------
   Pestañas
---------------------------------------------------------------- */
function mostrarTab(nombre) {
  document.querySelectorAll(".tab").forEach((t) => t.classList.add("oculto"));
  $("tab-" + nombre).classList.remove("oculto");
  document.querySelectorAll(".tabs button").forEach((b) => b.classList.toggle("activa", b.dataset.tab === nombre));
  const cargadores = {
    bodegas: cargarBodegas,
    productos: () => cargarProductos(false),
    movimientos: iniciarMovimientos,
    usuarios: cargarUsuarios,
    auditorias: cargarAuditorias,
    resumen: cargarResumen
  };
  cargadores[nombre]();
}

/* ---------------------------------------------------------------
   Bodegas
---------------------------------------------------------------- */
async function cargarBodegas() {
  const d = await api("/bodegas");
  if (!d) return;
  cacheBodegas = d;
  pintarTabla("tabla-bodegas", [
    { titulo: "ID", campo: "id" },
    { titulo: "Nombre", campo: "nombre" },
    { titulo: "Ubicación", campo: "ubicacion" },
    { titulo: "Capacidad", campo: "capacidad" },
    { titulo: "Encargado", campo: "encargado" }
  ], d, (b) => [
    btn("Editar", () => editarBodega(b)),
    esAdmin() ? btn("Eliminar", () => eliminarBodega(b), "peligro") : null
  ]);
}

function editarBodega(b) {
  $("b-id").value = b.id;
  $("b-nombre").value = b.nombre;
  $("b-ubicacion").value = b.ubicacion;
  $("b-capacidad").value = b.capacidad;
  $("b-encargado").value = b.encargado;
  $("b-titulo").textContent = "Editar bodega #" + b.id;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function limpiarBodega() {
  ["b-id", "b-nombre", "b-ubicacion", "b-capacidad", "b-encargado"].forEach((i) => ($(i).value = ""));
  $("b-titulo").textContent = "Nueva bodega";
}

async function guardarBodega() {
  const id = $("b-id").value;
  const cap = parseInt($("b-capacidad").value);
  const body = {
    nombre: $("b-nombre").value.trim(),
    ubicacion: $("b-ubicacion").value.trim(),
    capacidad: isNaN(cap) ? null : cap,
    encargado: $("b-encargado").value.trim()
  };
  const r = await api(id ? `/bodegas/${id}` : "/bodegas", id ? "PUT" : "POST", body);
  if (r) { aviso(id ? "Bodega actualizada ✔" : "Bodega creada ✔"); limpiarBodega(); cargarBodegas(); }
}

async function eliminarBodega(b) {
  if (!confirm(`¿Eliminar la bodega "${b.nombre}"?`)) return;
  if (await api(`/bodegas/${b.id}`, "DELETE")) { aviso("Bodega eliminada ✔"); cargarBodegas(); }
}

/* ---------------------------------------------------------------
   Productos
---------------------------------------------------------------- */
async function cargarProductos(soloBajo) {
  const d = await api(soloBajo ? "/productos/stock-bajo" : "/productos");
  if (!d) return;
  if (!soloBajo) cacheProductos = d;
  pintarTabla("tabla-productos", [
    { titulo: "ID", campo: "id" },
    { titulo: "Nombre", campo: "nombre" },
    { titulo: "Categoría", campo: "categoria" },
    { titulo: "Stock", campo: "stock" },
    { titulo: "Precio", valor: (p) => Number(p.precio).toLocaleString("es-CO") }
  ], d, (p) => [
    btn("Editar", () => editarProducto(p)),
    esAdmin() ? btn("Eliminar", () => eliminarProducto(p), "peligro") : null
  ]);
}

function editarProducto(p) {
  $("p-id").value = p.id;
  $("p-nombre").value = p.nombre;
  $("p-categoria").value = p.categoria;
  $("p-stock").value = p.stock;
  $("p-precio").value = p.precio;
  $("p-titulo").textContent = "Editar producto #" + p.id;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function limpiarProducto() {
  ["p-id", "p-nombre", "p-categoria", "p-stock", "p-precio"].forEach((i) => ($(i).value = ""));
  $("p-titulo").textContent = "Nuevo producto";
}

async function guardarProducto() {
  const id = $("p-id").value;
  const stock = parseInt($("p-stock").value);
  const precio = parseFloat($("p-precio").value);
  const body = {
    nombre: $("p-nombre").value.trim(),
    categoria: $("p-categoria").value.trim(),
    stock: isNaN(stock) ? null : stock,
    precio: isNaN(precio) ? null : precio
  };
  const r = await api(id ? `/productos/${id}` : "/productos", id ? "PUT" : "POST", body);
  if (r) { aviso(id ? "Producto actualizado ✔" : "Producto creado ✔"); limpiarProducto(); cargarProductos(false); }
}

async function eliminarProducto(p) {
  if (!confirm(`¿Eliminar el producto "${p.nombre}"?`)) return;
  if (await api(`/productos/${p.id}`, "DELETE")) { aviso("Producto eliminado ✔"); cargarProductos(false); }
}

/* ---------------------------------------------------------------
   Movimientos
---------------------------------------------------------------- */
async function iniciarMovimientos() {
  const [b, p] = await Promise.all([api("/bodegas"), api("/productos")]);
  if (!b || !p) return;
  cacheBodegas = b; cacheProductos = p;
  llenarSelect("m-origen", b, (x) => x.nombre);
  llenarSelect("m-destino", b, (x) => x.nombre);
  llenarSelect("m-producto", p, (x) => `${x.nombre} (stock ${x.stock})`);
  ajustarCamposMovimiento();
  pintarLineas();
  cargarMovimientos();
}

function ajustarCamposMovimiento() {
  const tipo = $("m-tipo").value;
  $("m-origen-wrap").classList.toggle("oculto", tipo === "ENTRADA");
  $("m-destino-wrap").classList.toggle("oculto", tipo === "SALIDA");
}

function agregarLinea() {
  const productoId = Number($("m-producto").value);
  const cantidad = parseInt($("m-cantidad").value);
  if (!productoId) { aviso("Elige un producto.", true); return; }
  if (isNaN(cantidad) || cantidad <= 0) { aviso("La cantidad debe ser mayor a 0.", true); return; }
  const prod = cacheProductos.find((p) => p.id === productoId);
  lineas.push({ productoId, cantidad, nombre: prod ? prod.nombre : "#" + productoId });
  $("m-cantidad").value = "";
  pintarLineas();
}

function pintarLineas() {
  const c = $("m-lineas");
  c.className = "lineas";
  c.innerHTML = "";
  lineas.forEach((l, i) => {
    const d = document.createElement("div");
    const s = document.createElement("span");
    s.textContent = `• ${l.nombre} × ${l.cantidad}`;
    d.appendChild(s);
    d.appendChild(btn("Quitar", () => { lineas.splice(i, 1); pintarLineas(); }, "peligro"));
    c.appendChild(d);
  });
}

async function registrarMovimiento() {
  const tipo = $("m-tipo").value;
  if (!lineas.length) { aviso("Agrega al menos un producto al movimiento.", true); return; }
  const valor = (id) => ($(id).value ? Number($(id).value) : null);
  const body = {
    tipo,
    bodegaOrigenId: tipo !== "ENTRADA" ? valor("m-origen") : null,
    bodegaDestinoId: tipo !== "SALIDA" ? valor("m-destino") : null,
    detalles: lineas.map((l) => ({ productoId: l.productoId, cantidad: l.cantidad }))
  };
  const r = await api("/movimientos", "POST", body);
  if (r) {
    aviso("Movimiento registrado ✔");
    lineas = [];
    iniciarMovimientos();
  }
}

async function cargarMovimientos(ruta = "/movimientos") {
  const d = await api(ruta);
  if (!d) return;
  pintarTabla("tabla-movimientos", [
    { titulo: "ID", campo: "id" },
    { titulo: "Fecha", valor: (m) => fecha(m.fecha) },
    { titulo: "Tipo", campo: "tipo" },
    { titulo: "Responsable", campo: "usuarioResponsable" },
    { titulo: "Origen", valor: (m) => m.bodegaOrigenNombre || "-" },
    { titulo: "Destino", valor: (m) => m.bodegaDestinoNombre || "-" },
    { titulo: "Productos", valor: (m) => m.detalles.map((x) => `${x.productoNombre} ×${x.cantidad}`).join(", ") }
  ], d);
}

function buscarMovimientos() {
  const desde = $("desde").value, hasta = $("hasta").value;
  if (!desde || !hasta) { aviso("Completa las dos fechas del rango.", true); return; }
  cargarMovimientos(`/movimientos/rango?desde=${encodeURIComponent(desde + ":00")}&hasta=${encodeURIComponent(hasta + ":00")}`);
}

function limpiarRango() {
  $("desde").value = ""; $("hasta").value = "";
  cargarMovimientos();
}

/* ---------------------------------------------------------------
   Usuarios (solo ADMIN)
---------------------------------------------------------------- */
async function cargarUsuarios() {
  const d = await api("/usuarios");
  if (!d) return;
  pintarTabla("tabla-usuarios", [
    { titulo: "ID", campo: "id" },
    { titulo: "Usuario", campo: "username" },
    { titulo: "Rol", campo: "rol" }
  ], d, (u) => [
    btn("Editar", () => editarUsuario(u)),
    u.username !== usuario ? btn("Eliminar", () => eliminarUsuario(u), "peligro") : null
  ]);
}

function editarUsuario(u) {
  $("u-id").value = u.id;
  $("u-username").value = u.username;
  $("u-username").disabled = true;
  $("u-password").value = "";
  $("u-rol").value = u.rol;
  $("u-titulo").textContent = "Editar usuario #" + u.id;
  $("u-ayuda").textContent = "Deja la contraseña vacía para no cambiarla.";
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function limpiarUsuario() {
  ["u-id", "u-username", "u-password"].forEach((i) => ($(i).value = ""));
  $("u-username").disabled = false;
  $("u-rol").value = "EMPLEADO";
  $("u-titulo").textContent = "Nuevo usuario";
  $("u-ayuda").textContent = "";
}

async function guardarUsuario() {
  const id = $("u-id").value;
  let r;
  if (id) {
    r = await api(`/usuarios/${id}`, "PUT", { rol: $("u-rol").value, password: $("u-password").value || null });
  } else {
    r = await api("/auth/register", "POST", {
      username: $("u-username").value.trim(),
      password: $("u-password").value,
      rol: $("u-rol").value
    });
  }
  if (r) { aviso(id ? "Usuario actualizado ✔" : "Usuario creado ✔"); limpiarUsuario(); cargarUsuarios(); }
}

async function eliminarUsuario(u) {
  if (!confirm(`¿Eliminar al usuario "${u.username}"?`)) return;
  if (await api(`/usuarios/${u.id}`, "DELETE")) { aviso("Usuario eliminado ✔"); cargarUsuarios(); }
}

/* ---------------------------------------------------------------
   Auditorías y resumen (solo ADMIN)
---------------------------------------------------------------- */
async function cargarAuditorias() {
  const usr = $("aud-usuario").value.trim();
  const tipo = $("aud-tipo").value;
  let ruta = "/auditorias";
  if (usr) ruta = `/auditorias/usuario/${encodeURIComponent(usr)}`;
  else if (tipo) ruta = `/auditorias/tipo/${tipo}`;
  const d = await api(ruta);
  if (!d) return;
  pintarTabla("tabla-auditorias", [
    { titulo: "ID", campo: "id" },
    { titulo: "Fecha", valor: (a) => fecha(a.fechaHora) },
    { titulo: "Usuario", campo: "usuario" },
    { titulo: "Operación", campo: "tipoOperacion" },
    { titulo: "Entidad", campo: "entidadAfectada" },
    { titulo: "Valores anteriores", campo: "valoresAnteriores" },
    { titulo: "Valores nuevos", campo: "valoresNuevos" }
  ], d);
}

function limpiarAuditorias() {
  $("aud-usuario").value = ""; $("aud-tipo").value = "";
  cargarAuditorias();
}

async function cargarResumen() {
  const d = await api("/reportes/resumen");
  if (!d) return;
  const cont = $("resumen-cards");
  cont.innerHTML = "";
  [["Bodegas", d.totalBodegas], ["Productos", d.totalProductos],
   ["Movimientos", d.totalMovimientos], ["Con stock bajo", d.productosConStockBajo]].forEach(([t, v]) => {
    const div = document.createElement("div");
    div.className = "stat";
    const b = document.createElement("b"); b.textContent = v;
    div.appendChild(b); div.appendChild(document.createTextNode(t));
    cont.appendChild(div);
  });
  pintarTabla("resumen-top", [
    { titulo: "Producto", campo: "producto" },
    { titulo: "Total movido", campo: "totalMovido" }
  ], d.productosMasMovidos);
}

/* ---------------------------------------------------------------
   Arranque
---------------------------------------------------------------- */
$("password").addEventListener("keydown", (e) => { if (e.key === "Enter") login(); });

if (token && usuario && rol) mostrarPanel();
else if (token) salir();   // sesión antigua sin datos de usuario
