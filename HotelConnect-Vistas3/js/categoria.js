
const params = new URLSearchParams(window.location.search);
const tipoSeleccionado = params.get("tipo");

const descripciones = {
    "Deluxe King Room": "Habitación Deluxe con Cama King, Wi-Fi de alta velocidad y vista panorámica al mar",
    "Premier Suite": "Suite Premier de lujo con balcón privado, jacuzzi y servicio de concierge 24/7",
    "Family Room": "Habitación Familiar amplia con cocineta equipada y acceso directo a la alberca"
};

const tituloEl = document.getElementById("tituloCategoria");
const descEl = document.getElementById("descripcionCategoria");
const tbody = document.getElementById("tablaFiltrada");

if (!tipoSeleccionado) {
    tituloEl.innerText = "Categoría no especificada";
    tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">Selecciona una categoría desde la página de inicio.</td></tr>';
} else {
    tituloEl.innerText = tipoSeleccionado;
    descEl.innerText = descripciones[tipoSeleccionado] || "Habitaciones disponibles en esta categoría.";

    fetch("http://localhost:8080/api/hotel/habitaciones")
        .then(res => res.json())
        .then(habitaciones => {
            const filtradas = habitaciones.filter(
                hab => hab.tipo.toLowerCase() === tipoSeleccionado.toLowerCase()
            );

            tbody.innerHTML = "";

            if (filtradas.length === 0) {
                tbody.innerHTML = `<tr><td colspan="6" class="text-center text-muted">No hay habitaciones registradas para ${tipoSeleccionado}.</td></tr>`;
                return;
            }

            filtradas.forEach(hab => {
                let colorBadge = "bg-success";

                if (hab.estado === "Rentada") colorBadge = "bg-danger";

                if (hab.estado === "Reparacion") colorBadge = "bg-warning text-dark";

                if (hab.estado === "Desactivada") colorBadge = "bg-secondary";

                const botonAccion = (hab.estado === "Disponible")
                    ? `<a href="reservar.html?tipo=${encodeURIComponent(hab.tipo)}" class="btn btn-sm btn-outline-primary">Reservar esta</a>`
                    : `<button class="btn btn-sm btn-outline-secondary" disabled>No disponible</button>`;

                tbody.innerHTML += `
                    <tr>
                        <td>${hab.idHabitacion}</td>
                        <td><strong>#${hab.numero}</strong></td>
                        <td>${hab.tipo}</td>
                        <td>$${hab.precioNoche} USD</td>
                        <td><span class="badge ${colorBadge}">${hab.estado}</span></td>
                        <td>${botonAccion}</td>
                    </tr>
                `;
            });
        })
        .catch(() => {
            tbody.innerHTML = '<tr><td colspan="6" class="text-danger text-center">Error al conectar con Spring Boot.</td></tr>';
        });
}