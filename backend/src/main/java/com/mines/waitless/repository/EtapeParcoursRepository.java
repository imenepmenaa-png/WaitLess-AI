package com.mines.waitless.repository;

import com.mines.waitless.entity.EtapeParcours;
import com.mines.waitless.entity.EtapeStatus;
import com.mines.waitless.entity.Guichet;
import com.mines.waitless.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EtapeParcoursRepository extends JpaRepository<EtapeParcours, Long> {

    // File d'un guichet : les clients qui lui sont transférés d'abord, puis ceux
    // qui attendent un des services traités par ce guichet, par ordre d'arrivée
    @Query("select e from EtapeParcours e where e.statut = ?2 and (e.guichet = ?1 "
            + "or (e.guichet is null and e.ticket.service in "
            + "(select s from Guichet g join g.services s where g = ?1))) "
            + "order by e.prioritaire desc, e.heureEntree, e.id")
    List<EtapeParcours> fileDuGuichet(Guichet guichet, EtapeStatus statut);

    List<EtapeParcours> findByTicketOrderByOrdre(Ticket ticket);

    long countByStatutAndGuichetIsNullAndTicket_Service_IdService(EtapeStatus statut, String serviceId);

    // Historique des attentes observées d'un service
    List<EtapeParcours> findByOrdreAndHeureAppelNotNullAndTicket_Service_IdService(
            Integer ordre, String serviceId);

    long countByStatutAndGuichetAndIdLessThan(
            EtapeStatus statut, Guichet guichet, Long id);

    // Les identifiants suivent l'ordre d'arrivée et restent exacts, contrairement aux heures
    // comparées à la seconde près avec MariaDB
    long countByStatutAndGuichetIsNullAndTicket_Service_IdServiceAndIdLessThan(
            EtapeStatus statut, String serviceId, Long id);

    List<EtapeParcours> findByHeureEntreeGreaterThanEqualAndHeureEntreeBefore(
            java.time.LocalDateTime debut, java.time.LocalDateTime fin);

    // Les 4 premiers d'une file de service : ils ont au plus 3 personnes devant eux
    List<EtapeParcours> findTop4ByStatutAndGuichetIsNullAndTicket_Service_IdServiceOrderById(
            EtapeStatus statut, String serviceId);
}
