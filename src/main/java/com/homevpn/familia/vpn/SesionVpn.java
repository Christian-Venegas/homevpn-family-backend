package com.homevpn.familia.vpn;

import com.homevpn.familia.dispositivo.Dispositivo;
import com.homevpn.familia.usuario.Usuario;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/*
 Entidad que representa una sesion VPN.

 Por ahora sera una sesion simulada.
 Mas adelante esta entidad nos ayudara a registrar sesiones reales de WireGuard.

 Relacion:
 - Un Usuario puede tener muchas sesiones VPN.
 - Un Dispositivo puede tener muchas sesiones VPN historicas.
 - Solo deberia haber una sesion CONECTADA activa por usuario/dispositivo en la logica futura.
*/
@Entity
@Table(name = "sesiones_vpn")
public class SesionVpn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     Usuario que inicio la sesion VPN.
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    /*
     Dispositivo aprobado desde donde se inicio la sesion VPN.
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispositivo_id", nullable = false)
    private Dispositivo dispositivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoSesionVpn estado;

    /*
     IP interna VPN del dispositivo.
     Ejemplo actual simulado: 10.8.0.2
    */
    @Column(name = "ip_vpn", length = 50)
    private String ipVpn;

    @Column(name = "conectado_en")
    private LocalDateTime conectadoEn;

    @Column(name = "desconectado_en")
    private LocalDateTime desconectadoEn;

    /*
     Por ahora estos valores seran 0.
     Luego, cuando integremos WireGuard real, podremos actualizar consumo.
    */
    @Column(name = "bytes_enviados", nullable = false)
    private Long bytesEnviados;

    @Column(name = "bytes_recibidos", nullable = false)
    private Long bytesRecibidos;

    @Column(name = "motivo_desconexion", length = 255)
    private String motivoDesconexion;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    public SesionVpn() {
    }

    public SesionVpn(
            Usuario usuario,
            Dispositivo dispositivo,
            EstadoSesionVpn estado,
            String ipVpn
    ) {
        this.usuario = usuario;
        this.dispositivo = dispositivo;
        this.estado = estado;
        this.ipVpn = ipVpn;
        this.conectadoEn = LocalDateTime.now();
        this.bytesEnviados = 0L;
        this.bytesRecibidos = 0L;
    }

    @PrePersist
    public void antesDeGuardar() {
        LocalDateTime ahora = LocalDateTime.now();

        this.creadoEn = ahora;
        this.actualizadoEn = ahora;

        if (this.estado == null) {
            this.estado = EstadoSesionVpn.CONECTADA;
        }

        if (this.conectadoEn == null && this.estado == EstadoSesionVpn.CONECTADA) {
            this.conectadoEn = ahora;
        }

        if (this.bytesEnviados == null) {
            this.bytesEnviados = 0L;
        }

        if (this.bytesRecibidos == null) {
            this.bytesRecibidos = 0L;
        }
    }

    @PreUpdate
    public void antesDeActualizar() {
        this.actualizadoEn = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Dispositivo getDispositivo() {
        return dispositivo;
    }

    public void setDispositivo(Dispositivo dispositivo) {
        this.dispositivo = dispositivo;
    }

    public EstadoSesionVpn getEstado() {
        return estado;
    }

    public void setEstado(EstadoSesionVpn estado) {
        this.estado = estado;
    }

    public String getIpVpn() {
        return ipVpn;
    }

    public void setIpVpn(String ipVpn) {
        this.ipVpn = ipVpn;
    }

    public LocalDateTime getConectadoEn() {
        return conectadoEn;
    }

    public void setConectadoEn(LocalDateTime conectadoEn) {
        this.conectadoEn = conectadoEn;
    }

    public LocalDateTime getDesconectadoEn() {
        return desconectadoEn;
    }

    public void setDesconectadoEn(LocalDateTime desconectadoEn) {
        this.desconectadoEn = desconectadoEn;
    }

    public Long getBytesEnviados() {
        return bytesEnviados;
    }

    public void setBytesEnviados(Long bytesEnviados) {
        this.bytesEnviados = bytesEnviados;
    }

    public Long getBytesRecibidos() {
        return bytesRecibidos;
    }

    public void setBytesRecibidos(Long bytesRecibidos) {
        this.bytesRecibidos = bytesRecibidos;
    }

    public String getMotivoDesconexion() {
        return motivoDesconexion;
    }

    public void setMotivoDesconexion(String motivoDesconexion) {
        this.motivoDesconexion = motivoDesconexion;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public LocalDateTime getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(LocalDateTime actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }
}