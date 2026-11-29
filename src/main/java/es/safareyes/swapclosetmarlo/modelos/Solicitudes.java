package es.safareyes.swapclosetmarlo.modelos;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.Date;

@Entity
@Getter
@Setter
@Table(name = "solicitudes" ,schema = ("swapcloset"))


public class Solicitudes {
    @Id
    @Getter
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;
    @Column(name = "fechainicio")
    private Date fechainicio;
    @Column(name = "fechafin")
    private Date fechafin;
    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private estadoSolicitud estadoSolicitud;
    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private Date fechaCreacion;

    @OneToMany(mappedBy = "solicitud")
    private List<Mensajes> mensajes;

    @OneToMany(mappedBy = "solicitud")
    private List<Valoraciones> valoraciones; // Esto permite que pueda tener en una solicitud varias valoraciones de distintos emisores

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_perfil_emisor")
    private Perfil emisor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_perfil_receptor")
    private Perfil receptor;











    @Override
    public String toString() {
        return "Solicitudes{" +
                "id=" + id +
                ", estadoSolicitud=" + estadoSolicitud +
                ", fechainicio=" + fechainicio +
                ", fechafin=" + fechafin +
                '}';
    }

}
