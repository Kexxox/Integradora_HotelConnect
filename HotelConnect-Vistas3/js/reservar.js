const usuarioLogueado = JSON.parse(sessionStorage.getItem("usuarioActivo"));

if (!usuarioLogueado) {
    alert("Debes iniciar sesión para poder realizar una reservación.");
    window.location.href = "login.html";
} else {
    document.getElementById("nombreCliente").value = usuarioLogueado.nombreCompleto;

    document.getElementById("nombreCliente").readOnly = true;
}

let totalCalculado = 199;

function calcularTotal() {
    const select = document.getElementById("tipoHabitacion");
    const precioNoche = parseFloat(select.options[select.selectedIndex].getAttribute("data-precio"));
    const entrada = document.getElementById("fechaCheckIn").value;
    const salida = document.getElementById("fechaCheckOut").value;

    let noches = 1;
    if (entrada && salida) {
        const diff = (new Date(salida) - new Date(entrada)) / (1000 * 60 * 60 * 24);
        if (diff > 0) noches = diff;
    }
    totalCalculado = precioNoche * noches;
    document.getElementById("totalMostrar").innerText = totalCalculado;
}

document.getElementById("formReserva").addEventListener("submit", function(e) {
    e.preventDefault();

    if (!usuarioLogueado || !usuarioLogueado.idUsuario) {
        alert("Tu sesión ha expirado. Por favor, inicia sesión nuevamente.");
        window.location.href = "login.html";
        return;
    }

    const reservaData = {
        idUsuario: usuarioLogueado.idUsuario,
        nombreCliente: usuarioLogueado.nombreCompleto,
        tipoHabitacion: document.getElementById("tipoHabitacion").value,
        fechaCheckIn: document.getElementById("fechaCheckIn").value,
        fechaCheckOut: document.getElementById("fechaCheckOut").value,
        total: totalCalculado
    };

    fetch("http://localhost:8080/api/hotel/reservas", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(reservaData)
    })
        .then(async response => {
            if (!response.ok) {
                const textoError = await response.text();
                throw new Error(textoError || "Error HTTP " + response.status);
            }
            return response.json();
        })
        .then(data => {
            document.getElementById("alertaExito").classList.remove("d-none");
            document.getElementById("detalleFolio").innerText =
                `Folio generado: #${data.idReserva} a nombre de ${data.nombreCliente} (ID Cliente #${data.idUsuario}) por un total de $${data.total} USD.`;
            document.getElementById("formReserva").reset();
            document.getElementById("nombreCliente").value = usuarioLogueado.nombreCompleto;
            calcularTotal();
        })
        .catch(err => alert("No se pudo guardar: " + err.message));
});
const tipoUrl = new URLSearchParams(window.location.search).get("tipo");
if (tipoUrl) {
    document.getElementById("tipoHabitacion").value = tipoUrl;
    calcularTotal();
}