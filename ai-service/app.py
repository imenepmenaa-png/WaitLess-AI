"""API du service IA : POST /predict et /assistant, appelée uniquement par Spring Boot."""

import logging
import os
import time
from pathlib import Path

import pymysql
from fastapi import FastAPI
from pydantic import BaseModel, Field

from assistant import trouver
from model import DonneesInsuffisantes, Modele, construire_exemples

# Le modèle est réentraîné au plus toutes les 5 minutes, pour suivre les nouveaux tickets
DUREE_CACHE = 300

REQUETE = """
    select t.service_id, e.guichet_id, e.heure_entree, e.heure_appel, e.heure_fin,
           s.duree_moyenne_minutes as duree_moyenne
    from etapes_parcours e
    join tickets t on t.id = e.ticket_id
    join services s on s.id_service = t.service_id
    where e.ordre = 1
"""

app = FastAPI(title="WaitLess AI - service IA")
cache = {"modele": None, "date": 0.0}


def configuration():
    """Variables d'environnement, sinon le fichier .env du backend (même base)."""
    valeurs = {}
    fichier = Path(__file__).parent.parent / "backend" / ".env"
    if fichier.exists():
        for ligne in fichier.read_text(encoding="utf-8").splitlines():
            if "=" in ligne and not ligne.startswith("#"):
                cle, valeur = ligne.split("=", 1)
                valeurs[cle.strip()] = valeur.strip()
    valeurs.update(os.environ)
    return valeurs


def lire_historique():
    config = configuration()
    connexion = pymysql.connect(
        host=config.get("DB_HOST", "localhost"),
        port=int(config.get("DB_PORT", "3307")),
        user=config.get("DB_USERNAME", "root"),
        password=config.get("DB_PASSWORD", ""),
        database=config.get("DB_NAME", "waitless_ai"),
        cursorclass=pymysql.cursors.DictCursor,
        connect_timeout=2,
    )
    with connexion, connexion.cursor() as curseur:
        curseur.execute(REQUETE)
        return curseur.fetchall()


def modele_courant():
    if cache["modele"] is None or time.time() - cache["date"] > DUREE_CACHE:
        cache["modele"] = Modele(construire_exemples(lire_historique()))
        cache["date"] = time.time()
    return cache["modele"]


class Demande(BaseModel):
    serviceId: str
    position: int = Field(ge=1)
    guichetsActifs: int = Field(ge=0)
    heure: int = Field(ge=0, le=23)
    jour: int = Field(ge=1, le=7)  # 1 = lundi
    dureeMoyenne: int = Field(ge=0)


@app.post("/predict")
def predict(demande: Demande):
    try:
        modele = modele_courant()
        minutes = modele.predire(demande.model_dump())
        return {"disponible": True, "minutes": minutes, "exemples": modele.nombre}
    except DonneesInsuffisantes as e:
        return {"disponible": False, "raison": str(e)}
    except pymysql.MySQLError:
        # Pas de détail dans la réponse ni dans les logs (identifiants, données)
        logging.warning("Base de données injoignable")
        return {"disponible": False, "raison": "base de données injoignable"}


class Procedure(BaseModel):
    id: int
    nom: str
    description: str | None = None
    motsCles: str | None = None


class Question(BaseModel):
    texte: str = Field(min_length=1, max_length=300)
    procedures: list[Procedure]


@app.post("/assistant")
def assistant(question: Question):
    # La liste des démarches vient de Spring Boot : ce point d'accès ne lit pas la base
    procedure_id, score = trouver(question.texte, [p.model_dump() for p in question.procedures])
    return {"procedureId": procedure_id, "score": score}
