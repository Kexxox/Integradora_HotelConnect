function mostrarFormulario(tipo) {
    document.getElementById("alertaMsg").classList.add("d-none");
    if (tipo === "login") {
        document.getElementById("formLogin").classList.remove("d-none");
        document.getElementById("formRegistro").classList.add("d-none");
        document.getElementById("tabLogin").classList.add("active");
        document.getElementById("tabRegistro").classList.remove("active");
    } else {
        document.getElementById("formLogin").classList.add("d-none");
        document.getElementById("formRegistro").classList.remove("d-none");
        document.getElementById("tabLogin").classList.remove("active");
        document.getElementById("tabRegistro").classList.add("active");
    }
}

function mostrarAlerta(texto, tipo) {
    const alerta = document.getElementById("alertaMsg");
    alerta.className = `alert alert-${tipo}`;
    alerta.innerText = texto;
    alerta.classList.remove("d-none");
}

function rellenarDemo(correo, pass) {
    document.getElementById("loginCorreo").value = correo;
    document.getElementById("loginPassword").value = pass;
}

document.getElementById("formLogin").addEventListener("submit", function(e) {
    e.preventDefault();
    const correo = document.getElementById("loginCorreo").value.trim();
    const password = document.getElementById("loginPassword").value;

    if (!correo.includes("@") || !correo.includes(".")) {
        return mostrarAlerta("Ingresa un correo electrónico válido.", "danger");
    }
    if (password.length < 6) {
        return mostrarAlerta("La contraseña debe tener al menos 6 caracteres.", "danger");
    }

    fetch("http://localhost:8080/api/hotel/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ correo, password })
    })
        .then(async res => {
            if (!res.ok) throw new Error(await res.text());
            return res.json();
        })
        .then(usuario => {
            sessionStorage.setItem("usuarioActivo", JSON.stringify(usuario));
            if (usuario.rol === "ADMIN") {
                window.location.href = "bitacora.html";
            } else {
                window.location.href = "reservar.html";
            }
        })
        .catch(err => mostrarAlerta(err.message, "danger"));
});

document.getElementById("formRegistro").addEventListener("submit", function(e) {
    e.preventDefault();
    const nombreCompleto = document.getElementById("regNombre").value.trim();
    const correo = document.getElementById("regCorreo").value.trim();
    const password = document.getElementById("regPassword").value;
    const confirmar = document.getElementById("regConfirmar").value;

    if (nombreCompleto.length < 3) {
        return mostrarAlerta("Ingresa tu nombre completo (mínimo 3 letras).", "danger");
    }
    if (!correo.includes("@") || !correo.includes(".")) {
        return mostrarAlerta("El formato del correo no es válido.", "danger");
    }
    if (password.length < 6) {
        return mostrarAlerta("La contraseña debe tener mínimo 6 caracteres.", "danger");
    }
    if (password !== confirmar) {
        return mostrarAlerta("Las contraseñas no coinciden.", "danger");
    }

    fetch("http://localhost:8080/api/hotel/registro", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ nombreCompleto, correo, password })
    })
        .then(async res => {
            if (!res.ok) throw new Error(await res.text());
            return res.json();
        })
        .then(() => {
            mostrarAlerta("¡Cuenta creada con éxito! Ahora inicia sesión.", "success");
            mostrarFormulario("login");
            document.getElementById("loginCorreo").value = correo;
        })
        .catch(err => mostrarAlerta(err.message, "danger"));
});