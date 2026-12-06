const API = "http://localhost:8080/api/hotel";

function pintarTabla(habitaciones) {
    const tbody = document.getElementById("tablaHabitaciones");
    tbody.innerHTML = "";

    if (habitaciones.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">No se encontraron habitaciones.</td></tr>';
        return;
    }

    habitaciones.forEach(hab => {
        let colorBadge = "bg-success";

        if (hab.estado === "Rentada") colorBadge = "bg-danger";

        if (hab.estado === "Reparacion") colorBadge = "bg-warning text-dark";

        if (hab.estado === "Desactivada") colorBadge = "bg-secondary";

        const botonAccion = (hab.estado === "Disponible")
            ? `<a href="reservar.html" class="btn btn-sm btn-outline-primary">Seleccionar</a>`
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
}

function cargar(url) {
    fetch(url)
        .then(response => response.json())
        .then(habitaciones => pintarTabla(habitaciones))
        .catch(error => {
            document.getElementById("tablaHabitaciones").innerHTML =
                `<tr><td colspan="6" class="text-danger text-center">Error al conectar con Spring Boot. Verifica que esté encendido en el puerto 8080.</td></tr>`;
        });
}

document.getElementById("formBuscar").addEventListener("submit", function (e) {
    e.preventDefault();
    const precio = document.getElementById("precioBuscar").value;
    if (precio === "") {
        cargar(API + "/habitaciones/ordenadas");
    } else {
        cargar(API + "/habitaciones/buscar?precio=" + encodeURIComponent(precio));
    }
});

document.getElementById("btnTodas").addEventListener("click", function () {
    document.getElementById("precioBuscar").value = "";
    cargar(API + "/habitaciones/ordenadas");
});

cargar(API + "/habitaciones/ordenadas");
