package com.homevpn.familia.dispositivo;

import com.homevpn.familia.usuario.Usuario;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/*
 Entidad que representa un celular, tablet o equipo autorizado para usar HomeVPN Family.

 Importante:
 - No usamos IMEI.
 - No usamos MAC.
 - No usamos número de serie.
 - No usamos IP pública como identidad.

 Usamos appDeviceId, generado por la app Android.
 Más adelante también usaremos clave pública VPN.
*/
@Entity
@Table(name = "dispositivos")
public class Dispositivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     ID generado por la app Android.
     Ejemplo futuro: UUID aleatorio guardado en DataStore.
    */
    @Column(name = "app_device_id", nullable = false, unique = true, length = 150)
    private String appDeviceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "nombre_dispositivo", length = 120)
    private String nombreDispositivo;

    @Column(name = "modelo_dispositivo", length = 120)
    private String modeloDispositivo;

    @Column(name = "version_android", length = 50)
    private String versionAndroid;

    /*
     Más adelante aquí guardaremos la clave pública WireGuard del dispositivo.
     La clave privada nunca debe enviarse al backend.
    */
    @Column(name = "clave_publica_vpn", columnDefinition = "TEXT")
    private String clavePublicaVpn;

    /*
     IP interna VPN asignada al dispositivo.
     Ejemplo futuro: 10.8.0.2
    */
    @Column(name = "ip_vpn", length = 50)
    private String ipVpn;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoDispositivo estado;

    @Column(name = "registrado_en", nullable = false)
    private LocalDateTime registradoEn;

    @Column(name = "aprobado_en")
    private LocalDateTime aprobadoEn;

    @Column(name = "rechazado_en")
    private LocalDateTime rechazadoEn;

    @Column(name = "revocado_en")
    private LocalDateTime revocadoEn;

    @Column(name = "ultimo_contacto_en")
    private LocalDateTime ultimoContactoEn;

    public Dispositivo() {
    }

    public Dispositivo(
            String appDeviceId,
            Usuario usuario,
            String nombreDispositivo,
            String modeloDispositivo,
            String versionAndroid,
            String clavePublicaVpn
    ) {
        this.appDeviceId = appDeviceId;
        this.usuario = usuario;
        this.nombreDispositivo = nombreDispositivo;
        this.modeloDispositivo = modeloDispositivo;
        this.versionAndroid = versionAndroid;
        this.clavePublicaVpn = clavePublicaVpn;
        this.estado = EstadoDispositivo.PENDIENTE;
    }

    @PrePersist
    public void antesDeGuardar() {
        this.registradoEn = LocalDateTime.now();

        if (this.estado == null) {
            this.estado = EstadoDispositivo.PENDIENTE;
        }
    }

    public Long getId() {
        return id;
    }

    public String getAppDeviceId() {
        return appDeviceId;
    }

    public void setAppDeviceId(String appDeviceId) {
        this.appDeviceId = appDeviceId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNombreDispositivo() {
        return nombreDispositivo;
    }

    public void setNombreDispositivo(String nombreDispositivo) {
        this.nombreDispositivo = nombreDispositivo;
    }

    public String getModeloDispositivo() {
        return modeloDispositivo;
    }

    public void setModeloDispositivo(String modeloDispositivo) {
        this.modeloDispositivo = modeloDispositivo;
    }

    public String getVersionAndroid() {
        return versionAndroid;
    }

    public void setVersionAndroid(String versionAndroid) {
        this.versionAndroid = versionAndroid;
    }

    public String getClavePublicaVpn() {
        return clavePublicaVpn;
    }

    public void setClavePublicaVpn(String clavePublicaVpn) {
        this.clavePublicaVpn = clavePublicaVpn;
    }

    public String getIpVpn() {
        return ipVpn;
    }

    public void setIpVpn(String ipVpn) {
        this.ipVpn = ipVpn;
    }

    public EstadoDispositivo getEstado() {
        return estado;
    }

    public void setEstado(EstadoDispositivo estado) {
        this.estado = estado;
    }

    public LocalDateTime getRegistradoEn() {
        return registradoEn;
    }

    public void setRegistradoEn(LocalDateTime registradoEn) {
        this.registradoEn = registradoEn;
    }

    public LocalDateTime getAprobadoEn() {
        return aprobadoEn;
    }

    public void setAprobadoEn(LocalDateTime aprobadoEn) {
        this.aprobadoEn = aprobadoEn;
    }

    public LocalDateTime getRechazadoEn() {
        return rechazadoEn;
    }

    public void setRechazadoEn(LocalDateTime rechazadoEn) {
        this.rechazadoEn = rechazadoEn;
    }

    public LocalDateTime getRevocadoEn() {
        return revocadoEn;
    }

    public void setRevocadoEn(LocalDateTime revocadoEn) {
        this.revocadoEn = revocadoEn;
    }

    public LocalDateTime getUltimoContactoEn() {
        return ultimoContactoEn;
    }

    public void setUltimoContactoEn(LocalDateTime ultimoContactoEn) {
        this.ultimoContactoEn = ultimoContactoEn;
    }
}