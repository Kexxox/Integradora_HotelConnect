package com.example.test1.controller;

import com.example.test1.model.Habitacion;
import com.example.test1.model.Movimiento;
import com.example.test1.model.Reservacion;
import com.example.test1.model.Usuario;
import com.example.test1.service.HotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
@CrossOrigin(origins = "*")
public class HotelController {

    @Autowired
    private HotelService hotelService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String correo = credenciales.get("correo");
        String password = credenciales.get("password");
        Usuario usuario = hotelService.validarLogin(correo, password);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Correo o contraseña incorrectos.");
        }
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        Usuario creado = hotelService.registrarCliente(usuario);
        if (creado == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ese correo ya está registrado.");
        }
        return ResponseEntity.ok(creado);
    }
    @GetMapping("/habitaciones")
    public List<Habitacion> listarHabitaciones() {
        return hotelService.obtenerHabitaciones();
    }
    @PostMapping("/habitaciones")
    public Habitacion crearHabitacion(@RequestBody Habitacion habitacion) {
        return hotelService.agregarHabitacion(habitacion);
    }

    @PutMapping("/habitaciones/{id}/estado")
    public ResponseEntity<?> actualizarEstado(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        String nuevoEstado = body.get("estado");
        Habitacion actualizada = hotelService.cambiarEstadoHabitacion(id, nuevoEstado);
        if (actualizada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizada);
    }

    @GetMapping("/reservas")
    public List<Reservacion> listarReservaciones() {
        return hotelService.obtenerReservaciones();
    }

    @PostMapping("/reservas")
    public ResponseEntity<?> crearReservacion(@RequestBody Reservacion reservacion) {
        if (reservacion.getIdUsuario() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Es obligatorio iniciar sesión para registrar una reservación.");
        }
        Reservacion nueva = hotelService.crearReservacion(reservacion);
        return ResponseEntity.ok(nueva);
    }

    @GetMapping("/bitacora")
    public List<Movimiento> listarBitacora() {
        return hotelService.obtenerBitacora();
    }
}