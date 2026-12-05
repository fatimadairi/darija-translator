import getpass
import os
import sys

import requests

API_URL = os.environ.get("API_URL", "http://localhost:8080/api/translate")
API_USER = os.environ.get("API_USER", "admin")


def translate(text, source_lang=None, password=None):
    payload = {"text": text}
    if source_lang:
        payload["sourceLang"] = source_lang

    response = requests.post(
        API_URL,
        json=payload,
        auth=(API_USER, password),
        timeout=90,
    )

    if response.status_code == 401:
        raise SystemExit("Erreur 401 : identifiants incorrects.")
    if response.status_code == 400:
        raise SystemExit("Erreur 400 : texte vide ou invalide.")
    response.raise_for_status()

    return response.json()["translation"]


def main():
    password = os.environ.get("API_PASSWORD") or getpass.getpass("Mot de passe : ")

    if len(sys.argv) > 1:
        text = " ".join(sys.argv[1:])
    else:
        text = input("Texte à traduire : ").strip()

    if not text:
        raise SystemExit("Aucun texte.")

    try:
        print(translate(text, password=password))
    except requests.ConnectionError:
        raise SystemExit("Impossible de joindre le serveur. Est-il lancé ?")


if __name__ == "__main__":
    main()
