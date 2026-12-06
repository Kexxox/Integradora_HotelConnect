package com.example.test1.service;

import com.example.test1.algoritmos.Busqueda;
import com.example.test1.algoritmos.Ordenamiento;
import com.example.test1.estructuras.ColaGenerica;
import com.example.test1.estructuras.ListaEnlazada;
import com.example.test1.estructuras.PilaGenerica;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

    private final ListaEnlazada<Habitacion> listaHabitaciones = new ListaEnlazada<>();
    private final ListaEnlazada<Reservacion> listaReservaciones = new ListaEnlazada<>();
    private final ListaEnlazada<Usuario> listaUsuarios = new ListaEnlazada<>();
    private final PilaGenerica<Movimiento> pilaBitacora = new PilaGenerica<>();
    private final ColaGenerica<Reservacion> colaEspera = new ColaGenerica<>();

    private static final Comparator<Habitacion> POR_PRECIO =
            (a, b) -> Double.compare(a.getPrecioNoche(), b.getPrecioNoche());

    @PostConstruct
    public void inicializarDatos() {

        if (usuarioRepo.count() == 0) {
            usuarioRepo.save(new Usuario(null, "Administrador General", "admin@hotel.com", "admin123", "ADMIN"));
            //USUARIO DE EJEMPLO
            usuarioRepo.save(new Usuario(null, "Pedro Gael Bahena", "cliente@hotel.com", "123456", "CLIENTE"));
        }
        listaUsuarios.limpiar();
        listaUsuarios.agregarTodos(usuarioRepo.findAll());

        recargarHabitaciones();

        listaReservaciones.limpiar();
        listaReservaciones.agregarTodos(reservacionRepo.findAll());

        pilaBitacora.clear();
        for (Movimiento m : movimientoRepo.findAll()) {
            pilaBitacora.push(m);
        }

        if (pilaBitacora.isEmpty()) {
            registrarMovimiento("INICIO_SISTEMA", "Sistema conectado a MySQL e inventario cargado.");
        }
    }

    private void recargarHabitaciones() {
        listaHabitaciones.limpiar();
        listaHabitaciones.agregarTodos(habitacionRepo.findAll());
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
        listaUsuarios.agregar(guardado);
        registrarMovimiento("REGISTRO_USUARIO", "Nuevo cliente registrado: " + guardado.getNombreCompleto());
        return guardado;
    }


    public List<Habitacion> obtenerHabitaciones() {
        recargarHabitaciones();
        return listaHabitaciones.aLista();
    }

    public Habitacion agregarHabitacion(Habitacion nueva) {
        nueva.setIdHabitacion(null);
        if (nueva.getEstado() == null || nueva.getEstado().isEmpty()) {
            nueva.setEstado(Habitacion.DISPONIBLE);
        }
        Habitacion guardada = habitacionRepo.save(nueva);
        listaHabitaciones.agregar(guardada);
        registrarMovimiento("ALTA_HABITACION",
                "Se agregó la habitación #" + guardada.getNumero() + " (" + guardada.getTipo() + ")");

        if (guardada.estaDisponible()) {
            atenderListaEspera();
        }
        return guardada;
    }

    public Habitacion cambiarEstadoHabitacion(Long idHabitacion, String nuevoEstado) {
        Habitacion h = habitacionRepo.findById(idHabitacion).orElse(null);
        if (h == null) {
            return null;
        }

        String anterior = h.getEstado();
        h.cambiarEstado(nuevoEstado);
        habitacionRepo.save(h);
        recargarHabitaciones();

        registrarMovimiento("CAMBIO_ESTADO",
                "Habitación #" + h.getNumero() + " pasó de [" + anterior + "] a [" + nuevoEstado + "]");

        if (Habitacion.DISPONIBLE.equalsIgnoreCase(nuevoEstado)) {
            atenderListaEspera();
        }
        return habitacionRepo.findById(idHabitacion).orElse(h);
    }

    private Habitacion[] habitacionesOrdenadasPorPrecio() {
        recargarHabitaciones();
        Habitacion[] arreglo = new Habitacion[listaHabitaciones.tamano()];
        int i = 0;
        for (Habitacion h : listaHabitaciones) {
            arreglo[i++] = h;
        }
        Ordenamiento.insercion(arreglo, POR_PRECIO);
        return arreglo;
    }

    public List<Habitacion> obtenerHabitacionesOrdenadas() {
        Habitacion[] ordenadas = habitacionesOrdenadasPorPrecio();
        List<Habitacion> resultado = new ArrayList<>();
        for (Habitacion h : ordenadas) {
            resultado.add(h);
        }
        return resultado;
    }

    public List<Habitacion> buscarHabitacionesPorPrecio(double precio) {
        Habitacion[] ordenadas = habitacionesOrdenadasPorPrecio();

        Habitacion clave = new Habitacion();
        clave.setPrecioNoche(precio);

        List<Habitacion> resultado = new ArrayList<>();
        int indice = Busqueda.binaria(ordenadas, clave, POR_PRECIO);

        if (indice != -1) {
            for (int i = indice; i < ordenadas.length && POR_PRECIO.compare(ordenadas[i], clave) == 0; i++) {
                resultado.add(ordenadas[i]);
            }
        }
        return resultado;
    }


    public List<Reservacion> obtenerReservaciones() {
        return listaReservaciones.aLista();
    }

    public List<Reservacion> obtenerReservacionesEnEspera() {
        return colaEspera.aLista();
    }

    public Reservacion crearReservacion(Reservacion nueva) {
        nueva.setIdReserva(null);
        Reservacion guardada = reservacionRepo.save(nueva);
        listaReservaciones.agregar(guardada);

        Habitacion libre = buscarDisponible(guardada.getTipoHabitacion());
        if (libre != null) {
            libre.ocupar(guardada.getIdUsuario());
            habitacionRepo.save(libre);
        } else {
            colaEspera.encolar(guardada);
            registrarMovimiento("RESERVA_EN_ESPERA",
                    "Folio #" + guardada.getIdReserva() + " sin habitación " + guardada.getTipoHabitacion()
                            + " disponible; pasó a la lista de espera.");
        }

        registrarMovimiento("NUEVA_RESERVA",
                "Folio #" + guardada.getIdReserva() + " | Cliente ID #" + guardada.getIdUsuario()
                        + " (" + guardada.getNombreCliente() + ")");

        return guardada;
    }

    private Habitacion buscarDisponible(String tipo) {
        for (Habitacion h : listaHabitaciones) {
            if (h.esDelTipo(tipo) && h.estaDisponible()) {
                return h;
            }
        }
        return null;
    }

    private void atenderListaEspera() {
        int pendientes = colaEspera.tamano();
        for (int i = 0; i < pendientes; i++) {
            Reservacion r = colaEspera.desencolar();
            Habitacion libre = buscarDisponible(r.getTipoHabitacion());
            if (libre != null) {
                libre.ocupar(r.getIdUsuario());
                habitacionRepo.save(libre);
                registrarMovimiento("RESERVA_ASIGNADA",
                        "Folio #" + r.getIdReserva() + " asignado a la habitación #" + libre.getNumero());
            } else {
                colaEspera.encolar(r);
            }
        }
        recargarHabitaciones();
    }

    private void registrarMovimiento(String tipo, String detalle) {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Movimiento mov = movimientoRepo.save(new Movimiento(null, hora, tipo, detalle));
        pilaBitacora.push(mov);
    }

    public List<Movimiento> obtenerBitacora() {
        return pilaBitacora.aListaDesdeCima();
    }
}