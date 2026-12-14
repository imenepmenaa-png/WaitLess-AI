"""Données d'entraînement et modèle de prédiction du temps d'attente."""

from datetime import timezone

from sklearn.ensemble import RandomForestRegressor

# En dessous de ces seuils, on ne prédit rien
MIN_EXEMPLES = 30
MIN_EXEMPLES_PAR_SERVICE = 5


class DonneesInsuffisantes(Exception):
    pass


def heure_locale(date_utc):
    """La base contient des dates UTC : conversion vers l'heure de la machine."""
    return date_utc.replace(tzinfo=timezone.utc).astimezone()


def construire_exemples(etapes):
    """Transforme l'historique en exemples d'apprentissage.

    etapes : une ligne par premier passage d'un ticket (dictionnaires avec
    service_id, guichet_id, heure_entree, heure_appel, heure_fin, duree_moyenne).
    """
    # Guichets qui ont réellement appelé des clients d'un service, jour par jour
    guichets_du_jour = {}
    for e in etapes:
        if e["heure_appel"] is not None:
            cle = (e["service_id"], heure_locale(e["heure_entree"]).date())
            guichets_du_jour.setdefault(cle, set()).add(e["guichet_id"])

    exemples = []
    for e in etapes:
        # Seuls les clients réellement appelés ont un temps d'attente connu
        if e["heure_appel"] is None:
            continue
        arrivee = e["heure_entree"]
        # Personnes du même service arrivées avant et encore dans la file
        devant = sum(
            1 for autre in etapes
            if autre["service_id"] == e["service_id"]
            and autre["heure_entree"] < arrivee
            and ((autre["heure_appel"] or autre["heure_fin"]) is None
                 or (autre["heure_appel"] or autre["heure_fin"]) > arrivee)
        )
        local = heure_locale(arrivee)
        exemples.append({
            "serviceId": e["service_id"],
            "position": devant + 1,
            "guichetsActifs": len(guichets_du_jour[(e["service_id"], local.date())]),
            "heure": local.hour,
            "jour": local.isoweekday(),
            "dureeMoyenne": e["duree_moyenne"] or 0,
            "attente": (e["heure_appel"] - arrivee).total_seconds() / 60,
        })
    return exemples


class Modele:
    """Random Forest : la moyenne de 100 arbres de décision."""

    def __init__(self, exemples):
        self.nombre = len(exemples)
        if self.nombre < MIN_EXEMPLES:
            raise DonneesInsuffisantes(
                f"{self.nombre} tickets exploitables, il en faut au moins {MIN_EXEMPLES}")
        self.services = sorted({e["serviceId"] for e in exemples})
        self.par_service = {s: sum(e["serviceId"] == s for e in exemples) for s in self.services}
        self.heures = (min(e["heure"] for e in exemples), max(e["heure"] for e in exemples))
        self.foret = RandomForestRegressor(n_estimators=100, min_samples_leaf=3, random_state=42)
        self.foret.fit([self._variables(e) for e in exemples], [e["attente"] for e in exemples])

    def _variables(self, demande):
        # Le service n'est pas un nombre : une colonne 0/1 par service
        return [demande["position"], demande["guichetsActifs"], demande["heure"],
                demande["jour"], demande["dureeMoyenne"]] \
            + [1 if demande["serviceId"] == s else 0 for s in self.services]

    def predire(self, demande):
        if self.par_service.get(demande["serviceId"], 0) < MIN_EXEMPLES_PAR_SERVICE:
            raise DonneesInsuffisantes("historique trop court pour ce service")
        # Un Random Forest ne sait rien des heures qu'il n'a jamais vues
        if not self.heures[0] <= demande["heure"] <= self.heures[1]:
            raise DonneesInsuffisantes("aucun historique à cette heure")
        return max(0, round(float(self.foret.predict([self._variables(demande)])[0])))
