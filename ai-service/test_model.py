"""Lancer avec : python -m unittest"""

import unittest
from datetime import datetime, timedelta

from model import DonneesInsuffisantes, Modele, construire_exemples


def etape(service, arrivee, attente):
    return {"service_id": service, "guichet_id": 1, "heure_entree": arrivee,
            "heure_appel": arrivee + timedelta(minutes=attente),
            "heure_fin": arrivee + timedelta(minutes=attente + 10), "duree_moyenne": 10}


DEBUT = datetime(2026, 1, 5, 8, 0)
# 8 h UTC, donc l'heure locale de cette date sur cette machine
HEURE = construire_exemples([etape("A", datetime(2026, 1, 5, 8, 0), 1)])[0]["heure"]
DEMANDE = {"serviceId": "A", "position": 1, "guichetsActifs": 1, "heure": HEURE,
           "jour": 1, "dureeMoyenne": 10}


class ModeleTest(unittest.TestCase):

    def test_position_reconstruite(self):
        exemples = construire_exemples([
            etape("A", DEBUT, 30),
            etape("A", DEBUT + timedelta(minutes=5), 40),
            etape("B", DEBUT + timedelta(minutes=6), 1),
        ])
        self.assertEqual([1, 2, 1], [e["position"] for e in exemples])
        self.assertEqual(30, exemples[0]["attente"])

    def test_pas_assez_de_donnees(self):
        exemples = construire_exemples([etape("A", DEBUT + timedelta(days=i), 5) for i in range(10)])
        with self.assertRaises(DonneesInsuffisantes):
            Modele(exemples)

    def test_prediction_et_service_inconnu(self):
        modele = Modele(construire_exemples(
            [etape("A", DEBUT + timedelta(days=i), 12) for i in range(40)]))
        self.assertEqual(12, modele.predire(DEMANDE))
        for inconnu in ({"serviceId": "Z"}, {"heure": 23}):
            with self.assertRaises(DonneesInsuffisantes):
                modele.predire({**DEMANDE, **inconnu})


if __name__ == "__main__":
    unittest.main()
