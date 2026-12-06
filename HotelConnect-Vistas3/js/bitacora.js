const usuario = JSON.parse(sessionStorage.getItem("usuarioActivo"));
if (!usuario || usuario.rol !== "ADMIN") {
    alert("Acceso restringido. Inicia sesión como Administrador.");
    window.location.href = "login.html";
} else {
    document.getElementById("nombreAdminNav").innerText = usuario.nombreCompleto;
}

function cerrarSesion() {
    sessionStorage.removeItem("usuarioActivo");
    window.location.href = "login.html";
}

let habitacionSeleccionadaId = null;

document.getElementById("formNuevaHabitacion").addEventListener("submit", function(e) {
    e.preventDefault();
    const nuevaHab = {
        numero: document.getElementById("numHab").value.trim(),
        tipo: document.getElementById("tipoHab").value,
        precioNoche: parseFloat(document.getElementById("precioHab").value),
        estado: "Disponible"
    };

    fetch("http://localhost:8080/api/hotel/habitaciones", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(nuevaHab)
    })
        .then(res => res.json())
        .then(() => {
            document.getElementById("formNuevaHabitacion").reset();
            cargarTodo();
        });
});

function cargarTodo() {
    cargarMapaHabitaciones();
    cargarBitacora();
    cargarReservas();
}

function cargarMapaHabitaciones() {
    fetch("http://localhost:8080/api/hotel/habitaciones")
        .then(res => res.json())
        .then(habitaciones => {
            const contenedor = document.getElementById("mapaHabitaciones");
            contenedor.innerHTML = "";

            habitaciones.forEach(hab => {
                let colorClase = "bg-primary text-white";

                if (hab.estado === "Rentada") colorClase = "bg-danger text-white";

                if (hab.estado === "Reparacion") colorClase = "bg-warning text-dark";

                if (hab.estado === "Desactivada") colorClase = "bg-secondary text-white opacity-75";

                const etiquetaEstado = (hab.estado === "Rentada")
                    ? `<span class="badge bg-dark mt-1" style="font-size: 0.65rem;">ID Cliente: ${hab.idClienteActual ?? 'Manual'}</span>`
                    : `<span class="badge bg-dark bg-opacity-25 mt-1" style="font-size: 0.65rem;">${hab.estado}</span>`;

                contenedor.innerHTML += `
                    <div class="habitacion-box ${colorClase}" onclick="seleccionarHabitacion(${hab.idHabitacion}, '${hab.numero}', 
                    '${hab.tipo}', '${hab.estado}', ${hab.idClienteActual})">
                        <span class="fs-5">#${hab.numero}</span>
                        <small style="font-size: 0.7rem;">${hab.tipo.split(' ')[0]} ($${hab.precioNoche})</small>
                        ${etiquetaEstado}
                    </div>
                `;
            });
        });
}

function seleccionarHabitacion(id, numero, tipo, estado, idCliente) {
    habitacionSeleccionadaId = id;
    const infoCliente = (estado === "Rentada")
        ? ` — Rentada por Cliente ID #${idCliente ?? 'Sin ID (Manual)'}`
        : "";
    document.getElementById("tituloHabSeleccionada").innerText = `Habitación #${numero} (${tipo})${infoCliente}`;
    document.getElementById("panelCambioEstado").classList.remove("d-none");
}

function aplicarEstado(nuevoEstado) {
    if (!habitacionSeleccionadaId) return;

    fetch(`http://localhost:8080/api/hotel/habitaciones/${habitacionSeleccionadaId}/estado`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ estado: nuevoEstado })
    })
        .then(res => res.json())
        .then(() => {
            document.getElementById("panelCambioEstado").classList.add("d-none");
            cargarTodo();
        });
}

function cargarBitacora() {
    fetch("http://localhost:8080/api/hotel/bitacora")
        .then(res => res.json())
        .then(movimientos => {
            const tbody = document.getElementById("tablaBitacora");
            tbody.innerHTML = "";
            movimientos.forEach((mov, index) => {
                const etiquetaCima = index === 0 ? '<span class="badge bg-danger ms-2">TOPE (CIMA)</span>' : '';
                tbody.innerHTML += `
                    <tr>
                        <td>${mov.idMovimiento}</td>
                        <td>${mov.fechaHora}</td>
                        <td><strong>${mov.tipoEvento}</strong>${etiquetaCima}</td>
                        <td>${mov.detalles}</td>
                    </tr>
                `;
            });
        });
}

function cargarReservas() {
    fetch("http://localhost:8080/api/hotel/reservas")
        .then(res => res.json())
        .then(reservas => {
            const tbody = document.getElementById("tablaReservas");
            tbody.innerHTML = "";
            if (reservas.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Aún no hay reservaciones registradas.</td></tr>';
                return;
            }
            reservas.forEach(r => {
                const badgeUsuario = r.idUsuario ? `<span class="badge bg-secondary me-1">ID #${r.idUsuario}</span>` : '';
                tbody.innerHTML += `
                    <tr>
                        <td><strong>#${r.idReserva}</strong></td>
                        <td>${badgeUsuario}${r.nombreCliente}</td>
                        <td>${r.tipoHabitacion}</td>
                        <td>${r.fechaCheckIn}</td>
                        <td>${r.fechaCheckOut}</td>
                        <td>$${r.total} USD</td>
                    </tr>
                `;
            });
        });
}

cargarTodo();