"""VoiceDoc : trouve la démarche la plus proche d'une phrase (TF-IDF + similarité cosinus)."""

from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

# En dessous de ce score, on considère qu'aucune démarche ne correspond.
# Réglé sur les démarches de démonstration : « carte d'identité » (hors sujet) obtient 0,21.
SEUIL = 0.24

# Mots fréquents qui ne disent rien de la démarche (écrits sans accents)
MOTS_VIDES = """au aux avec bonjour ce ces dans de des du elle en est et il je la le les leur
ma mais me mes mon ne nous on ou par pas pour qu que qui sa se ses son sur ta te tes ton tu
un une vos votre vous ai as avons avez suis etre avoir faire fait veux veut voudrais
souhaite dois besoin comment quoi svp merci""".split()


def trouver(texte, procedures):
    """Renvoie (id de la démarche ou None, score entre 0 et 1)."""
    if not procedures:
        return None, 0.0
    documents = [f'{p["nom"]} {p.get("description") or ""} {p.get("motsCles") or ""}'
                 for p in procedures]
    # Minuscules et accents retirés par le vectoriseur.
    # La phrase est apprise avec les démarches : ses mots inconnus font baisser le score
    # (sans cela, « carte d'identité » ressemblerait à « carte grise »).
    vectoriseur = TfidfVectorizer(lowercase=True, strip_accents="unicode",
                                  stop_words=MOTS_VIDES)
    matrice = vectoriseur.fit_transform(documents + [texte])
    scores = cosine_similarity(matrice[-1], matrice[:-1])[0]
    meilleur = int(scores.argmax())
    score = round(float(scores[meilleur]), 3)
    if score < SEUIL:
        return None, score
    return procedures[meilleur]["id"], score
