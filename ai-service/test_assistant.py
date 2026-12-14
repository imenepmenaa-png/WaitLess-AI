from assistant import trouver

PROCEDURES = [
    {"id": 1, "nom": "Duplicata de carte grise",
     "description": "Remplacer une carte grise perdue.", "motsCles": "renouveler refaire vol"},
    {"id": 2, "nom": "Renouvellement du permis de conduire",
     "description": "Renouveler un permis expiré.", "motsCles": "permis périmé"},
    {"id": 3, "nom": "Visite technique",
     "description": "Contrôle obligatoire du véhicule.", "motsCles": None},
]


def test_phrase_reconnue():
    procedure_id, score = trouver("Je veux renouveler ma carte grise", PROCEDURES)
    assert procedure_id == 1
    assert score >= 0.24


def test_accents_et_majuscules_ignores():
    assert trouver("PERMIS PERIME", PROCEDURES)[0] == 2
    assert trouver("controle technique du vehicule", PROCEDURES)[0] == 3


def test_demande_hors_sujet():
    assert trouver("je veux un passeport", PROCEDURES)[0] is None
    assert trouver("carte d'identité nationale", PROCEDURES)[0] is None
