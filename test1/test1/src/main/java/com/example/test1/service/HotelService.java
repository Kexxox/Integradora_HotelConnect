package com.example.test1.service;

import com.example.test1.model.Habitacion;
import com.example.test1.model.Movimiento;
import com.example.test1.model.Reservacion;
import com.example.test1.model.Usuario;
import com.example.test1.repository.HabitacionRepository;
import com.example.test1.repository.MovimientoRepository;
import com.example.test1.repository.ReservacionRepository;
import com.example.test1.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;

@Service
public class HotelService {

    @Autowired
    private HabitacionRepository habitacionRepo;

    @Autowired
    private ReservacionRepository reservacionRepo;

    @Autowired
    private MovimientoRepository movimientoRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;


    private LinkedList<Habitacion> listaHabitaciones = new LinkedList<>();
    private LinkedList<Reservacion> listaReservaciones = new LinkedList<>();
    private LinkedList<Usuario> listaUsuarios = new LinkedList<>();
    private Stack<Movimiento> pilaBitacora = new Stack<>();

    @PostConstruct
    public void inicializarDatos() {

        if (usuarioRepo.count() == 0) {
            usuarioRepo.save(new Usuario(null, "Administrador General", "admin@hotel.com", "admin123", "ADMIN"));
            usuarioRepo.save(new Usuario(null, "Pedro Gael Bahena", "cliente@hotel.com", "123456", "CLIENTE"));
        }
        listaUsuarios.clear();
        listaUsuarios.addAll(usuarioRepo.findAll());


        if (habitacionRepo.count() == 0) {

        }
        recargarHabitaciones();

        listaReservaciones.clear();
        listaReservaciones.addAll(reservacionRepo.findAll());

        pilaBitacora.clear();
        for (Movimiento m : movimientoRepo.findAll()) {
            pilaBitacora.push(m);
        }

        if (pilaBitacora.isEmpty()) {
            registrarMovimiento("INICIO_SISTEMA", "Sistema conectado a MySQL e inventario cargado.");
        }
    }

    private void recargarHabitaciones() {
        listaHabitaciones.clear();
        listaHabitaciones.addAll(habitacionRepo.findAll());
    }


    public Usuario validarLogin(String correo, String password) {
        for (Usuario u : listaUsuarios) {
            if (u.getCorreo().equalsIgnoreCase(correo) && u.getPassword().equals(password)) {
                registrarMovimiento("INICIO_SESION", "Acceso de: " + u.getNombreCompleto() + " (" + u.getRol() + ")");
                return u;
            }
        }
        return null;
    }

    public Usuario registrarCliente(Usuario nuevo) {
        for (Usuario u : listaUsuarios) {
            if (u.getCorreo().equalsIgnoreCase(nuevo.getCorreo())) {
                return null;
            }
        }
        nuevo.setIdUsuario(null);
        nuevo.setRol("CLIENTE");
        Usuario guardado = usuarioRepo.save(nuevo);
        listaUsuarios.add(guardado);
        registrarMovimiento("REGISTRO_USUARIO", "Nuevo cliente registrado: " + guardado.getNombreCompleto());
        return guardado;
    }


    public List<Habitacion> obtenerHabitaciones() {
        recargarHabitaciones();
        return listaHabitaciones;
    }

    public Habitacion agregarHabitacion(Habitacion nueva) {
        nueva.setIdHabitacion(null);
        if (nueva.getEstado() == null || nueva.getEstado().isEmpty()) {
            nueva.setEstado("Disponible");
        }
        Habitacion guardada = habitacionRepo.save(nueva);
        listaHabitaciones.add(guardada);
        registrarMovimiento("ALTA_HABITACION", "Se agregó la habitación #" + guardada.getNumero() + " (" + guardada.getTipo() + ")");
        return guardada;
    }

    public Habitacion cambiarEstadoHabitacion(Integer idHabitacion, String nuevoEstado) {
        Habitacion h = habitacionRepo.findById(idHabitacion).orElse(null);
        if (h != null) {
            String anterior = h.getEstado();
            h.setEstado(nuevoEstado);

            if (!"Rentada".equalsIgnoreCase(nuevoEstado)) {
                h.setIdClienteActual(null);
            }

            habitacionRepo.save(h);
            recargarHabitaciones();

            registrarMovimiento("CAMBIO_ESTADO",
                    "Habitación #" + h.getNumero() + " pasó de [" + anterior + "] a [" + nuevoEstado + "]");
            return h;
        }
        return null;
    }


    public List<Reservacion> obtenerReservaciones() {
        return listaReservaciones;
    }
    public Reservacion crearReservacion(Reservacion nueva) {
        nueva.setIdReserva(null);
        Reservacion guardada = reservacionRepo.save(nueva);
        listaReservaciones.add(guardada);

        for (Habitacion h : listaHabitaciones) {
            if (h.getTipo().equalsIgnoreCase(guardada.getTipoHabitacion()) && h.getEstado().equalsIgnoreCase("Disponible")) {
                h.setEstado("Rentada");
                h.setIdClienteActual(guardada.getIdUsuario());
                habitacionRepo.save(h);
                break;
            }
        }

        registrarMovimiento("NUEVA_RESERVA",
                "Folio #" + guardada.getIdReserva() + " | Cliente ID #" + guardada.getIdUsuario() + " (" + guardada.getNombreCliente() + ")");

        return guardada;
    }

    private void registrarMovimiento(String tipo, String detalle) {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Movimiento mov = movimientoRepo.save(new Movimiento(null, hora, tipo, detalle));
        pilaBitacora.push(mov);
    }

    public List<Movimiento> obtenerBitacora() {
        LinkedList<Movimiento> vistaReciente = new LinkedList<>();
        for (int i = pilaBitacora.size() - 1; i >= 0; i--) {
            vistaReciente.add(pilaBitacora.get(i));
        }
        return vistaReciente;
    }
}